package com.mythicpowers.power;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;

/** Stores powers (in the player's own data, so it survives restarts), cooldowns, unlocks and casting. */
public final class PowerManager {

    public static final int MAX_SLOTS = 5;

    /** Needed to cast abilities, roll, open the power menu and use Reverse Cards. Everyone has it by default. */
    public static final String USE_PERMISSION = "mythicpowers.use";

    public record Snapshot(Location loc, double health, long time) {}

    private record Flash(Component message, long until) {}

    private final MythicPowers plugin;
    private final NamespacedKey powerKey;
    private final NamespacedKey hudKey;
    private final NamespacedKey killsKey;
    /** The keys a player picked for themselves in /power -> Controls: one set for 3-ability powers, one for 5. */
    private final NamespacedKey keys3Key;
    private final NamespacedKey keys5Key;
    private final Map<String, Combo[]> comboCache = new HashMap<>();

    /**
     * When each player last cast each slot (ms, 0 = never). The cooldown is worked out from this and the cooldown in
     * config.yml every time, so changing a cooldown also changes one that is already running.
     */
    private final Map<UUID, long[]> castTimes = new HashMap<>();
    private final Map<String, Long> lastKillPair = new HashMap<>();
    private final Map<UUID, Long> silencedUntil = new HashMap<>();
    private final Map<UUID, Long> rebirthReadyAt = new HashMap<>();
    private final Set<UUID> rolling = new HashSet<>();
    private final Map<UUID, Deque<Snapshot>> history = new HashMap<>();
    private final Map<UUID, Flash> flashes = new HashMap<>();
    private final Map<String, AbilitySpec> specCache = new HashMap<>();
    private final Map<Power, List<Passive.Buff>> buffCache = new EnumMap<>(Power.class);

    public PowerManager(MythicPowers plugin) {
        this.plugin = plugin;
        this.powerKey = new NamespacedKey(plugin, "power");
        this.hudKey = new NamespacedKey(plugin, "hud");
        this.killsKey = new NamespacedKey(plugin, "kills");
        this.keys3Key = new NamespacedKey(plugin, "keys3");
        this.keys5Key = new NamespacedKey(plugin, "keys5");
    }

    private FileConfiguration cfg() {
        return plugin.getConfig();
    }

    /** Call after the config is (re)loaded. */
    public void reloadSettings() {
        specCache.clear();
        buffCache.clear();
    }

    // ------------------------------------------------------------------ per-world on/off (/power settings)

    /**
     * True if powers work in this world. Worlds are matched by name (case-insensitive), so this works
     * with Multiverse-Core worlds too, including ones that are not loaded right now.
     */
    public boolean worldEnabled(World world) {
        return world == null || worldEnabled(world.getName());
    }

    public boolean worldEnabled(String worldName) {
        for (String s : cfg().getStringList("disabled-worlds")) {
            if (s.equalsIgnoreCase(worldName)) return false;
        }
        return true;
    }

    /** Turns powers on or off in a world and saves it to config.yml (disabled-worlds). */
    public void setWorldEnabled(String worldName, boolean enabled) {
        List<String> list = new ArrayList<>(cfg().getStringList("disabled-worlds"));
        list.removeIf(s -> s.equalsIgnoreCase(worldName));
        if (!enabled) list.add(worldName);
        cfg().set("disabled-worlds", list);
        plugin.saveConfig();
    }

    /**
     * Turns powers on or off in a world (the Worlds menu and /power settings) and applies it right away
     * to everyone standing there.
     */
    public void changeWorld(String worldName, boolean enabled) {
        setWorldEnabled(worldName, enabled);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!p.getWorld().getName().equalsIgnoreCase(worldName)) continue;
            applyWorld(p);
            if (enabled) {
                if (has(p)) p.sendActionBar(Component.text("✦ Powers are now enabled in this world", NamedTextColor.GREEN));
                plugin.rolls().autoRollIfNeeded(p, 20L);
            } else if (has(p)) {
                p.sendActionBar(Component.text("✖ Powers are now disabled in this world", NamedTextColor.GRAY));
            }
        }
    }

    /** Every world name in disabled-worlds (as written in the config). */
    public List<String> disabledWorlds() {
        return new ArrayList<>(cfg().getStringList("disabled-worlds"));
    }

    /**
     * Brings a player in line with the world they are standing in: in a disabled world their orbs and
     * passive effects are removed; in an enabled world their passive comes back.
     */
    public void applyWorld(Player p) {
        Power power = get(p);
        if (worldEnabled(p.getWorld())) {
            refreshPassive(p);
        } else {
            plugin.aura().remove(p);
            clearPassive(p, power);
        }
    }

    // ------------------------------------------------------------------ config-driven values

    /** False if the server turned this ability off (powers.<id>.abilities.<slot>.enabled). */
    public boolean abilityEnabled(Power power, int slot) {
        return cfg().getBoolean("powers." + power.id() + ".abilities." + slot + ".enabled", true);
    }

    /** A status from its name in config.yml (NONE, SLOW, BURN...), or the fallback if the name is unknown. */
    public static Status status(String name, Status fallback) {
        if (name == null) return fallback;
        for (Status s : Status.values()) {
            if (s.name().equalsIgnoreCase(name.trim())) return s;
        }
        return fallback;
    }

    /** True if this power's passive works: passives.enabled and powers.<id>.passive.enabled. */
    public boolean passiveOn(Power power) {
        return power != null && cfg().getBoolean("passives.enabled", true)
                && cfg().getBoolean("powers." + power.id() + ".passive.enabled", true);
    }

    /** The permanent potion effects a power's passive gives: powers.<id>.passive.effects, like "SPEED 2". */
    public List<Passive.Buff> passiveBuffs(Power power) {
        List<Passive.Buff> cached = buffCache.get(power);
        if (cached != null) return cached;
        List<Passive.Buff> out = new ArrayList<>();
        String path = "powers." + power.id() + ".passive.effects";
        if (cfg().isList(path)) {
            for (String s : cfg().getStringList(path)) {
                Passive.Buff b = Passive.parse(s);
                if (b != null) out.add(b);
            }
        } else {
            out.addAll(power.passive().buffs());
        }
        buffCache.put(power, out);
        return out;
    }

    /** The ability with every config change applied (name, damage, cooldown, radius, range, duration, effect). */
    public AbilitySpec spec(Power power, int slot) {
        String key = power.name() + ":" + slot;
        AbilitySpec cached = specCache.get(key);
        if (cached != null) return cached;
        AbilitySpec b = power.ability(slot);
        String path = "powers." + power.id() + ".abilities." + slot + ".";
        double radius = Math.max(0, cfg().getDouble(path + "radius", b.radius()));
        double range = Math.max(0, cfg().getDouble(path + "range", b.range()));
        if (power.isUltimate(slot)) {
            // ultimates.radius-multiplier / range-multiplier change every power's ultimate at once
            radius *= Math.max(0, cfg().getDouble("ultimates.radius-multiplier", 1.0));
            range *= Math.max(0, cfg().getDouble("ultimates.range-multiplier", 1.0));
        }
        // config.yml has the hearts one hit does, nothing on top; the abilities themselves work in HP (2 = 1 heart)
        double finale = b.type().hasFinale()
                ? Math.max(0, cfg().getDouble(path + "finale-damage", defaultFinale(power, slot))) * 2 : 0;
        AbilitySpec s = new AbilitySpec(
                cfg().getString(path + "name", b.name()),
                b.description(),
                b.type(),
                Math.max(0, cfg().getDouble(path + "cooldown", defaultCooldown(power, slot))),
                Math.max(0, cfg().getDouble(path + "damage", defaultDamage(power, slot))) * 2,
                radius,
                range,
                Math.max(0, cfg().getInt(path + "duration", b.duration())),
                status(cfg().getString(path + "effect"), b.status()),
                finale);
        specCache.put(key, s);
        return s;
    }

    // ------------------------------------------------------------------ default numbers (the 1.20 balance)

    /**
     * What one ordinary hit does at first, in hearts: Common 3, Rare 3.3, Epic 3.6, Legendary 3.9, Mythic 4.2 and
     * ??? 4.5, with Erebus, the strongest power, half a heart more. An ultimate's hit is 1 heart more. Since 1.20 the
     * rarities are much closer together (Common used to do 2), so every power does real damage. A player has 10 hearts,
     * and damage.max-per-cast (7) stops one cast from taking more, so nothing one-shots a player, but two casts can kill.
     */
    public static double hitHearts(Power power, int slot) {
        return hitFor(power.rarity(), power, slot);
    }

    /** The 1.20 hit for a power as if it had this rarity. */
    private static double hitFor(Rarity rarity, Power power, int slot) {
        double h = switch (rarity) {
            case COMMON -> 3.0;
            case RARE -> 3.3;
            case EPIC -> 3.6;
            case LEGENDARY -> 3.9;
            case MYTHIC -> 4.2;
            case SECRET -> 4.5;
        };
        if (power == Power.EREBUS) h += 0.5;
        return power.isUltimate(slot) ? h + 1.0 : h;
    }

    /** The hit of 1.17 to 1.19 (Common 2, Rare 2.5 ... the top rarity 4.5). Only used to spot numbers nobody changed. */
    private static double hitHearts117(Power power, int slot) {
        double h = switch (power.rarityBefore126()) {
            case COMMON -> 2.0;
            case RARE -> 2.5;
            case EPIC -> 3.0;
            case LEGENDARY -> 3.5;
            case MYTHIC -> 4.0;
            case SECRET -> 4.5;
        };
        if (power == Power.EREBUS) h += 0.5;
        return power.isUltimate(slot) ? h + 1.0 : h;
    }

    /**
     * The default damage of 1.20 to 1.25, in hearts: the same as now, except that Umbra and Starfall were still in the
     * top rarity then. Only used to spot numbers nobody changed (1.26.0 moved them to Mythic).
     */
    public static double damage125(Power power, int slot) {
        return damageFor(power, slot, hitFor(power.rarityBefore126(), power, slot));
    }

    /** The default final blast of 1.20 to 1.25 (see damage125). */
    public static double finale125(Power power, int slot) {
        if (!power.ability(slot).type().hasFinale()) return 0;
        return hearts(0.5 * hitFor(power.rarityBefore126(), power, slot));
    }

    /** The most one cast may take from one player (damage.max-per-cast), in hearts. 0 = no limit. */
    public double maxPerCast() {
        return Math.max(0, cfg().getDouble("damage.max-per-cast", 7.0));
    }

    /**
     * About how many times one cast hits an enemy who stays in it the whole time: once for most types, and for the
     * types that keep hitting, the pulses, bolts or strikes that reach them over the ability's duration.
     */
    private static double hitsPerCast(AbilitySpec a) {
        double dur = Math.max(1, a.duration());
        double hits = switch (a.type()) {
            case SINGULARITY, PRISON, AURA, TETHER, TOTEM, TORNADO -> dur / 10.0; // every half second
            case RAY -> dur / 5.0;                                                // every quarter second
            case RAIN -> 0.42 * dur / 3.0;          // a meteor every 3 ticks, about 4 in 10 land on a target
            case CATACLYSM -> 0.55 * dur / 4.0;     // a strike every 4 ticks, every other one aimed at an enemy
            case OBLIVION -> 3.5 * dur / 20.0;      // pulses and void lightning
            case JUDGEMENT -> 4.3 * dur / 20.0;     // strikes, verdicts and meteors
            case CORONA -> 4.0 * dur / 20.0;        // flares, sweeping spokes and pulses
            default -> 1;
        };
        return Math.max(1, hits);
    }

    /**
     * How hard an ability hits at first, in hearts per hit. A one-hit ability does its rarity's hit. A boomerang hits
     * twice and a wall can be touched again, so 60% each. Several missiles or waves share 130% of a hit. An ability that
     * keeps hitting spreads 120% of a hit (an ultimate 160%) over every pulse of its duration, never under half a heart.
     */
    public static double defaultDamage(Power power, int slot) {
        return damageFor(power, slot, hitHearts(power, slot));
    }

    /** The default damage of 1.17 to 1.19. Only used to spot numbers nobody changed. */
    public static double damage117(Power power, int slot) {
        return damageFor(power, slot, hitHearts117(power, slot));
    }

    /** An ability's damage per hit for a rarity whose ordinary hit is r hearts (see defaultDamage). */
    private static double damageFor(Power power, int slot, double r) {
        AbilitySpec a = power.ability(slot);
        int count = Math.max(1, a.duration());
        double d = switch (a.type()) {
            case BOOMERANG, WALL -> 0.6 * r;
            case ORB, WAVE -> count <= 1 ? r : 1.3 * r / count;
            case SINGULARITY, PRISON, AURA, TETHER, TOTEM, TORNADO, RAY, RAIN, CATACLYSM, OBLIVION, JUDGEMENT, CORONA ->
                    (power.isUltimate(slot) ? 1.6 : 1.2) * r / hitsPerCast(a);
            default -> r;
        };
        return hearts(Math.max(0.5, d));
    }

    /** How hard an ability's big final blast hits at first, in hearts: half a hit of its rarity (0 for types without one). */
    public static double defaultFinale(Power power, int slot) {
        if (!power.ability(slot).type().hasFinale()) return 0;
        return hearts(0.5 * hitHearts(power, slot));
    }

    /** The default final blast of 1.17 to 1.19. Only used to spot numbers nobody changed. */
    public static double finale117(Power power, int slot) {
        if (!power.ability(slot).type().hasFinale()) return 0;
        return hearts(0.5 * hitHearts117(power, slot));
    }

    /** An ability's cooldown at first, in seconds: twice the base, at least 12 seconds, and 2 to 3 minutes for an ultimate. */
    public static double defaultCooldown(Power power, int slot) {
        double twice = Math.round(power.ability(slot).cooldown() * 2.0);
        return power.isUltimate(slot) ? Math.max(120, twice) : Math.max(12, twice);
    }

    // ------------------------------------------------------------------ the numbers before 1.17 (only to update old files)

    /**
     * The default damage of 1.13 to 1.16, in hearts per hit: Power.java's base number x1.5, x the power's rarity (as it
     * was then) and x1.25 for Erebus, never more than the power's old max per hit. Only used to spot numbers nobody changed.
     */
    public static double legacyDamage(Power power, int slot) {
        double hp = power.ability(slot).damage() * 1.5 * rarityScale(power.rarityBefore126()) * (power == Power.EREBUS ? 1.25 : 1.0);
        return hearts(Math.min(hp / 2.0, oldMaxHit(power)));
    }

    /** The default final blast of 1.15 and 1.16, in hearts (0 for types without one). */
    public static double legacyFinale(Power power, int slot) {
        Archetype type = power.ability(slot).type();
        if (!type.hasFinale()) return 0;
        return hearts(Math.min(legacyDamage(power, slot) * type.oldFinaleMultiplier(), oldMaxHit(power)));
    }

    /** The default cooldown before 1.17, in seconds. */
    public static double legacyCooldown(Power power, int slot) {
        return power.ability(slot).cooldown();
    }

    /**
     * The most one hit of a power could do to a player up to 1.14 (Common 4 hearts, up to the top rarity 8 and Erebus 10).
     * Nothing caps a hit anymore; this only works out the old default numbers.
     */
    public static double oldMaxHit(Power power) {
        return hearts(4.0 * rarityScale(power.rarityBefore126()) * (power == Power.EREBUS ? 1.25 : 1.0));
    }

    /** How much harder each rarity used to hit (now already part of every ability's damage number). */
    public static double rarityScale(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 1.0;
            case RARE -> 1.2;
            case EPIC -> 1.4;
            case LEGENDARY -> 1.6;
            case MYTHIC -> 1.8;
            case SECRET -> 2.0;
        };
    }

    /** Hearts rounded to one decimal (4.75 -> 4.8), never rounded down to 0 when there is damage. */
    public static double hearts(double h) {
        if (h <= 0) return 0;
        return Math.max(0.1, Math.round(h * 10) / 10.0);
    }

    /** The most effect intensity any power can have. Erebus, the strongest power, may go twice as high. */
    public static final double MAX_FX = 10.0;
    public static final double MAX_FX_VOID = 20.0;

    /** Visual-effect intensity for a power: vfx.intensity x powers.<id>.vfx-intensity. */
    public double fx(Power power) {
        double v = cfg().getDouble("vfx.intensity", 1.0) * cfg().getDouble("powers." + power.id() + ".vfx-intensity", 1.0);
        return Math.max(0.25, Math.min(power == Power.EREBUS ? MAX_FX_VOID : MAX_FX, v));
    }

    /** The real cooldown in seconds: the ability's cooldown from config.yml, only made shorter by Grimoire's passive. */
    public double cooldownSeconds(Power power, int slot) {
        double cd = spec(power, slot).cooldown();
        if (passiveOn(power) && power.passive().special() == Passive.Special.COOLDOWN_REDUCTION) {
            cd *= 1.0 - spellweaverReduction();
        }
        return cd;
    }

    // ------------------------------------------------------------------ passive numbers (passives: in config.yml)

    /** Vampire: hearts healed per kill. */
    public double healOnKillHearts() {
        return Math.max(0, cfg().getDouble("passives.heal-on-kill-hearts", 2));
    }

    /** Ashborn: seconds between rebirths. */
    public int rebirthSeconds() {
        return Math.max(0, cfg().getInt("passives.rebirth-cooldown-seconds", 300));
    }

    /** Grimoire's passive (Quickcast): how much shorter every cooldown is (0.15 = 15%). */
    public double spellweaverReduction() {
        return Math.max(0, Math.min(0.9, cfg().getDouble("passives.cooldown-reduction", 0.15)));
    }

    /**
     * What a power's passive does on this server. The text written in the code is used as long as nothing about the
     * passive was changed in config.yml; otherwise it is built from the real potion effects and numbers.
     */
    public String passiveDescription(Power power) {
        Passive pa = power.passive();
        if (!passiveOn(power)) return "Turned off on this server.";
        List<Passive.Buff> buffs = passiveBuffs(power);
        if (buffs.equals(pa.buffs()) && !specialChanged(pa.special())) return pa.description();
        List<String> parts = new ArrayList<>();
        if (!buffs.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (Passive.Buff b : buffs) names.add(Passive.pretty(b));
            parts.add("Permanent " + joinAnd(names));
        }
        String special = specialText(pa.special());
        if (special != null) parts.add(special);
        return parts.isEmpty() ? "Nothing on this server." : String.join(". ", parts) + ".";
    }

    /** True if the server changed the number a special passive uses. */
    private boolean specialChanged(Passive.Special special) {
        return switch (special) {
            case HEAL_ON_KILL -> healOnKillHearts() != 2;
            case REBIRTH -> rebirthSeconds() != 300;
            case COOLDOWN_REDUCTION -> spellweaverReduction() != 0.15;
            default -> false;
        };
    }

    private String specialText(Passive.Special special) {
        return switch (special) {
            case NONE -> null;
            case NO_FALL -> "You never take fall damage";
            case HEAL_ON_KILL -> "Killing an enemy heals you for " + Text.num(healOnKillHearts()) + "❤";
            case PHOTOSYNTHESIS -> "Regeneration I while standing in sunlight";
            case POISON_IMMUNE -> "You are immune to poison";
            case COOLDOWN_REDUCTION -> "All your cooldowns are " + Math.round(spellweaverReduction() * 100) + "% shorter";
            case REBIRTH -> rebirthSeconds() == 0 ? "Survive every killing blow and rise from the ashes"
                    : "Once every " + timeText(rebirthSeconds()) + ", survive a killing blow and rise from the ashes";
        };
    }

    /** 300 -> "5 minutes", 90 -> "90 seconds". */
    private static String timeText(int seconds) {
        if (seconds % 60 == 0) {
            int m = seconds / 60;
            return m + (m == 1 ? " minute" : " minutes");
        }
        return seconds + (seconds == 1 ? " second" : " seconds");
    }

    /** [a, b, c] -> "a, b and c". */
    private static String joinAnd(List<String> items) {
        if (items.size() <= 1) return String.join("", items);
        return String.join(", ", items.subList(0, items.size() - 1)) + " and " + items.get(items.size() - 1);
    }

    // ------------------------------------------------------------------ power storage

    public Power get(Player p) {
        String id = p.getPersistentDataContainer().get(powerKey, PersistentDataType.STRING);
        return Power.fromId(id);
    }

    public boolean has(Player p) {
        return get(p) != null;
    }

    /**
     * The saved power of a player whose power was taken out of the plugin (1.21.0 removed twenty), like "Kitsune",
     * or null if their power still exists or they have none. Such a player counts as having no power.
     */
    public String removedPower(Player p) {
        String id = p.getPersistentDataContainer().get(powerKey, PersistentDataType.STRING);
        if (id == null || id.isBlank() || Power.fromId(id) != null) return null;
        String lower = id.trim().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    /**
     * The old name of a player's power when it was saved before 1.26.0 gave every power a new name (like "Void" for
     * Erebus), or null. Their power still works under the old name; saveNewName stores the new one.
     */
    public String renamedFrom(Player p) {
        String id = p.getPersistentDataContainer().get(powerKey, PersistentDataType.STRING);
        Power power = Power.fromId(id);
        if (power == null || id.trim().equalsIgnoreCase(power.name())) return null;
        return power.oldName();
    }

    /** Saves a player's power again under its current name (see renamedFrom). Nothing else changes. */
    public void saveNewName(Player p) {
        Power power = get(p);
        if (power != null) p.getPersistentDataContainer().set(powerKey, PersistentDataType.STRING, power.name());
    }

    /** Sets (or clears with null) a player's power. */
    public void set(Player p, Power power) {
        Power old = get(p);
        clearPassive(p, old);
        PersistentDataContainer pdc = p.getPersistentDataContainer();
        if (power == null) pdc.remove(powerKey);
        else pdc.set(powerKey, PersistentDataType.STRING, power.name());
        castTimes.remove(p.getUniqueId());
        history.remove(p.getUniqueId());
        if (power != null && !isRolling(p)) refreshPassive(p);
    }

    /** True if the player may use powers (mythicpowers.use). */
    public boolean canUse(Player p) { return p.hasPermission(USE_PERMISSION); }

    public boolean isRolling(Player p) { return rolling.contains(p.getUniqueId()); }

    public void setRolling(Player p, boolean value) {
        if (value) rolling.add(p.getUniqueId());
        else rolling.remove(p.getUniqueId());
    }

    // ------------------------------------------------------------------ HUD toggle

    public boolean hudEnabled(Player p) {
        Byte b = p.getPersistentDataContainer().get(hudKey, PersistentDataType.BYTE);
        if (b == null) return cfg().getBoolean("hud.enabled-by-default", true);
        return b == 1;
    }

    public void setHud(Player p, boolean on) {
        p.getPersistentDataContainer().set(hudKey, PersistentDataType.BYTE, (byte) (on ? 1 : 0));
    }

    // ------------------------------------------------------------------ keybinds (/power -> Controls)

    /** True if players may pick their own keys in /power -> Controls (controls.custom-keybinds). */
    public boolean customKeys() {
        return cfg().getBoolean("controls.custom-keybinds", true);
    }

    /**
     * How this player casts each ability of a power with this many abilities: the keys they picked themselves, else the
     * server's (controls.layout). The array may be shared, so don't change it.
     */
    public Combo[] combos(Player p, int abilityCount) {
        if (p != null && customKeys()) {
            Combo[] own = ownCombos(p, abilityCount);
            if (own != null) return own;
        }
        return Power.defaultCombos(abilityCount);
    }

    public Combo[] combos(Player p, Power power) {
        return combos(p, power.abilityCount());
    }

    /** The key this player casts one ability with. */
    public Combo combo(Player p, Power power, int slot) {
        Combo[] c = combos(p, power);
        return c[Math.max(1, Math.min(c.length, slot)) - 1];
    }

    /** True if this player picked their own keys for powers with this many abilities. */
    public boolean hasOwnCombos(Player p, int abilityCount) {
        return customKeys() && ownCombos(p, abilityCount) != null;
    }

    /**
     * Gives one ability a new key. If another ability had that key, the two swap keys, so one key never casts two
     * abilities. Combo.NONE takes the key away (that ability is then only cast with /power cast).
     */
    public void setCombo(Player p, Power power, int slot, Combo combo) {
        int count = power.abilityCount();
        if (combo == null || slot < 1 || slot > count) return;
        Combo[] keys = combos(p, count).clone();
        Combo old = keys[slot - 1];
        if (combo != Combo.NONE) {
            for (int i = 0; i < keys.length; i++) {
                if (i != slot - 1 && keys[i] == combo) keys[i] = old;
            }
        }
        keys[slot - 1] = combo;
        p.getPersistentDataContainer().set(keysKey(count), PersistentDataType.STRING, Combo.format(keys));
    }

    /** Back to the server's keys (controls.layout) for powers with this many abilities. */
    public void resetCombos(Player p, int abilityCount) {
        p.getPersistentDataContainer().remove(keysKey(abilityCount));
    }

    private Combo[] ownCombos(Player p, int abilityCount) {
        String raw = p.getPersistentDataContainer().get(keysKey(abilityCount), PersistentDataType.STRING);
        if (raw == null) return null;
        Combo[] cached = comboCache.get(abilityCount + ":" + raw);
        if (cached != null) return cached;
        Combo[] parsed = Combo.parse(raw, abilityCount);
        if (parsed != null && comboCache.size() < 512) comboCache.put(abilityCount + ":" + raw, parsed);
        return parsed;
    }

    private NamespacedKey keysKey(int abilityCount) {
        return abilityCount >= 5 ? keys5Key : keys3Key;
    }

    // ------------------------------------------------------------------ kills & unlocks

    public int kills(Player p) {
        Integer k = p.getPersistentDataContainer().get(killsKey, PersistentDataType.INTEGER);
        return k == null ? 0 : k;
    }

    public void setKills(Player p, int kills) {
        p.getPersistentDataContainer().set(killsKey, PersistentDataType.INTEGER, Math.max(0, kills));
    }

    /**
     * Kills needed to use a slot. powers.<id>.unlock-kills (a list, one number per ability) wins;
     * otherwise unlock.ability-2-kills / unlock.ultimate-kills are used.
     */
    public int requiredKills(Power power, int slot) {
        if (power == null || slot <= 1) return 0;
        String path = "powers." + power.id() + ".unlock-kills";
        if (cfg().isList(path)) {
            List<Integer> list = cfg().getIntegerList(path);
            if (slot - 1 < list.size()) return Math.max(0, list.get(slot - 1));
        }
        int ab2 = Math.max(0, cfg().getInt("unlock.ability-2-kills", 5));
        int ult = Math.max(0, cfg().getInt("unlock.ultimate-kills", 20));
        if (power.isUltimate(slot)) return ult;
        if (slot == 2 || power.abilityCount() <= 3) return ab2;
        return ab2 + (ult - ab2) * (slot - 2) / (power.abilityCount() - 2);
    }

    public boolean unlocked(Player p, int slot) {
        Power power = get(p);
        return power != null && kills(p) >= requiredKills(power, slot);
    }

    /**
     * Counts a kill unless the same killer already got credit for this victim recently (anti kill-farming).
     * @return true if it counted
     */
    public boolean tryCountKill(Player killer, UUID victim) {
        int minutes = cfg().getInt("unlock.same-victim-cooldown-minutes", 5);
        String key = killer.getUniqueId() + ":" + victim;
        long now = System.currentTimeMillis();
        long window = Math.max(0, minutes) * 60_000L;
        // forget kills older than the cooldown, so the list doesn't keep growing
        lastKillPair.values().removeIf(t -> now - t >= window);
        Long last = lastKillPair.get(key);
        if (minutes > 0 && last != null && now - last < window) return false;
        if (minutes > 0) lastKillPair.put(key, now);
        setKills(killer, kills(killer) + 1);
        return true;
    }

    // ------------------------------------------------------------------ cooldowns & silence

    /**
     * Remaining cooldown in seconds for a slot: the ability's cooldown in config.yml (right now, so a change made while
     * it is recharging counts straight away) minus the time since it was cast.
     */
    public double remaining(Player p, int slot) {
        long[] at = castTimes.get(p.getUniqueId());
        if (at == null || slot < 1 || slot > at.length || at[slot - 1] == 0) return 0;
        Power power = get(p);
        if (power == null || slot > power.abilityCount()) return 0;
        long readyAt = at[slot - 1] + Math.round(cooldownSeconds(power, slot) * 1000);
        return Math.max(0, (readyAt - System.currentTimeMillis()) / 1000.0);
    }

    public void resetCooldowns(Player p) {
        castTimes.remove(p.getUniqueId());
    }

    public void silence(Player p, int ticks) {
        long until = System.currentTimeMillis() + ticks * 50L;
        silencedUntil.merge(p.getUniqueId(), until, Math::max);
    }

    public double silenceRemaining(Player p) {
        Long until = silencedUntil.get(p.getUniqueId());
        if (until == null) return 0;
        double rem = (until - System.currentTimeMillis()) / 1000.0;
        if (rem <= 0) {
            silencedUntil.remove(p.getUniqueId());
            return 0;
        }
        return rem;
    }

    // ------------------------------------------------------------------ casting

    public void cast(Player p, int slot) {
        if (!canUse(p)) {
            flash(p, Component.text("✖ You don't have permission to use powers.", NamedTextColor.RED), 30);
            return;
        }
        if (!worldEnabled(p.getWorld())) {
            flash(p, Component.text("✖ Powers are disabled in this world.", NamedTextColor.RED), 30);
            return;
        }
        Power power = get(p);
        if (power == null) {
            flash(p, Component.text("✖ You don't have a power yet! Use /power roll", NamedTextColor.RED), 40);
            return;
        }
        if (slot < 1 || slot > power.abilityCount()) return;
        if (isRolling(p) || p.isDead() || p.getGameMode() == GameMode.SPECTATOR) return;

        double sil = silenceRemaining(p);
        if (sil > 0) {
            flash(p, Component.text("⛔ Your powers are silenced! (" + Text.seconds(sil) + ")", NamedTextColor.RED), 20);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.7f, 0.5f);
            return;
        }

        AbilitySpec spec = spec(power, slot);
        if (!abilityEnabled(power, slot)) {
            flash(p, Component.text("⛔ ", NamedTextColor.RED)
                    .append(Component.text(spec.name(), power.theme().text()))
                    .append(Component.text(" is turned off on this server.", NamedTextColor.GRAY)), 40);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.7f, 0.5f);
            return;
        }
        if (kills(p) < requiredKills(power, slot)) {
            int need = requiredKills(power, slot);
            flash(p, Component.text("⛓ ", NamedTextColor.GRAY)
                    .append(Component.text(spec.name(), power.theme().text()))
                    .append(Component.text(" is locked: get " + need + " player kills (" + kills(p) + "/" + need + ")",
                            NamedTextColor.GRAY)), 40);
            p.playSound(p.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.7f, 1.0f);
            return;
        }
        double rem = remaining(p, slot);
        if (rem > 0) {
            flash(p, Component.text("⌛ ", NamedTextColor.GRAY)
                    .append(Component.text(spec.name(), power.theme().text()))
                    .append(Component.text(" is on cooldown: " + Text.seconds(rem), NamedTextColor.GRAY)), 20);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.6f);
            return;
        }

        double fx = fx(power);
        boolean ok;
        try {
            ok = plugin.engine().cast(p, power, spec, slot, fx);
        } catch (Exception ex) {
            plugin.getLogger().log(Level.WARNING, "Error while casting " + spec.name(), ex);
            ok = false;
        }
        if (!ok) return;
        if (cfg().getBoolean("vfx.cast-effects", true)) {
            plugin.displays().castFx(p, power, spec, power.isUltimate(slot), fx);
        }
        // the cooldown starts the moment it is cast and lasts exactly its cooldown in config.yml (see remaining)
        castTimes.computeIfAbsent(p.getUniqueId(), k -> new long[MAX_SLOTS])[slot - 1] = System.currentTimeMillis();
    }

    // ------------------------------------------------------------------ action bar flash messages

    public void flash(Player p, Component message, int ticks) {
        flashes.put(p.getUniqueId(), new Flash(message, System.currentTimeMillis() + ticks * 50L));
        p.sendActionBar(message);
    }

    /** Takes a flash message away now, so the HUD shows again. */
    public void clearFlash(Player p) {
        flashes.remove(p.getUniqueId());
    }

    public Component activeFlash(Player p) {
        Flash f = flashes.get(p.getUniqueId());
        if (f == null) return null;
        if (f.until() < System.currentTimeMillis()) {
            flashes.remove(p.getUniqueId());
            return null;
        }
        return f.message();
    }

    // ------------------------------------------------------------------ passives

    public void refreshPassive(Player p) {
        Power power = get(p);
        boolean active = power != null && !isRolling(p) && passiveOn(power) && worldEnabled(p.getWorld());
        List<Passive.Buff> buffs = active ? passiveBuffs(power) : List.of();
        // Take away passive effects the player shouldn't have (anymore): their power changed, its passive was edited
        // or turned off, or an older version gave it (like the Jump Boost Astral and Nebula had before 1.7.1).
        Set<PotionEffectType> keep = new HashSet<>();
        for (Passive.Buff b : buffs) keep.add(b.type());
        if (active && power.passive().special() == Passive.Special.PHOTOSYNTHESIS) keep.add(PotionEffectType.REGENERATION);
        clearPassiveEffects(p, keep);
        if (!active) return;
        Passive pa = power.passive();
        for (Passive.Buff b : buffs) {
            boolean nv = b.type().equals(PotionEffectType.NIGHT_VISION);
            int threshold = nv ? 240 : 60;
            int duration = nv ? 600 : 200;
            PotionEffect cur = p.getPotionEffect(b.type());
            if (cur == null || (cur.getDuration() < threshold && cur.getAmplifier() <= b.amplifier())) {
                p.addPotionEffect(new PotionEffect(b.type(), duration, b.amplifier(), true, false, false));
            }
        }
        switch (pa.special()) {
            case PHOTOSYNTHESIS -> {
                long time = p.getWorld().getTime();
                boolean day = time < 12300 || time > 23850;
                if (day && !p.getWorld().hasStorm() && p.getLocation().getBlock().getLightFromSky() >= 14) {
                    PotionEffect cur = p.getPotionEffect(PotionEffectType.REGENERATION);
                    if (cur == null) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 120, 0, true, false, false));
                    }
                }
            }
            case POISON_IMMUNE -> {
                if (p.hasPotionEffect(PotionEffectType.POISON)) p.removePotionEffect(PotionEffectType.POISON);
            }
            default -> { }
        }
    }

    /** Removes every potion effect a passive gave (used when the power changes or powers are off in a world). */
    public void clearPassive(Player p, Power old) {
        clearPassiveEffects(p, Set.of());
    }

    /**
     * Removes potion effects that came from a passive, except the ones in keep. Passive effects are hidden (ambient,
     * no particles, no icon), so potions, beacons and ability effects are never touched.
     */
    private void clearPassiveEffects(Player p, Set<PotionEffectType> keep) {
        for (PotionEffect e : p.getActivePotionEffects()) {
            if (!e.isAmbient() || e.hasParticles() || e.hasIcon()) continue;
            if (keep.contains(e.getType()) || !Passive.isPassiveEffect(e.getType())) continue;
            p.removePotionEffect(e.getType());
        }
    }

    public boolean rebirthReady(Player p) {
        Long at = rebirthReadyAt.get(p.getUniqueId());
        return at == null || at <= System.currentTimeMillis();
    }

    public void useRebirth(Player p, int seconds) {
        long now = System.currentTimeMillis();
        // cooldowns that are already over are forgotten (kept after logout, so relogging doesn't reset one)
        rebirthReadyAt.values().removeIf(t -> t <= now);
        rebirthReadyAt.put(p.getUniqueId(), now + seconds * 1000L);
    }

    // ------------------------------------------------------------------ Aeon's timeline (Rewind)

    public void recordHistory(Player p, Power power) {
        if (!power.hasArchetype(Archetype.REWIND)) return;
        Deque<Snapshot> d = history.computeIfAbsent(p.getUniqueId(), k -> new ArrayDeque<>());
        long now = System.currentTimeMillis();
        d.addLast(new Snapshot(p.getLocation(), p.getHealth(), now));
        // keep the timeline as far back as the rewind reaches (its duration in config.yml), at least 6 seconds
        long keep = 6000;
        for (int slot = 1; slot <= power.abilityCount(); slot++) {
            AbilitySpec a = spec(power, slot);
            if (a.type() == Archetype.REWIND) keep = Math.max(keep, a.duration() * 50L + 1000);
        }
        while (!d.isEmpty() && now - d.peekFirst().time() > keep) d.pollFirst();
    }

    /** Snapshots from ~ms ago up to now (oldest first). Empty if there is no usable history. */
    public List<Snapshot> history(Player p, long ms) {
        Deque<Snapshot> d = history.get(p.getUniqueId());
        if (d == null || d.isEmpty()) return List.of();
        long target = System.currentTimeMillis() - ms;
        List<Snapshot> out = new ArrayList<>();
        Snapshot start = null;
        for (Snapshot s : d) {
            if (s.time() <= target) start = s;
        }
        if (start == null) {
            start = d.peekFirst();
            if (System.currentTimeMillis() - start.time() < 700) return List.of();
        }
        boolean collecting = false;
        for (Snapshot s : d) {
            if (s == start) collecting = true;
            if (collecting) out.add(s);
        }
        return out;
    }

    // ------------------------------------------------------------------ rolling

    /**
     * How much a power counts when a power is rolled (0 = it can't be rolled). For the normal rarities that is its roll
     * weight: powers.<id>.roll-weight, else its rarity's weight in rarity-weights. A ??? power shares the ??? chance
     * with the other ??? powers by its roll-weight (or equally), and can't be rolled while that chance is 0.
     */
    public double weight(Power power) {
        return weight(cfg(), power);
    }

    /** The same, straight from a config (used for the comments in config.yml too). */
    public static double weight(Configuration cfg, Power power) {
        if (!cfg.getBoolean("powers." + power.id() + ".enabled", true)) return 0;
        double own = cfg.getDouble("powers." + power.id() + ".roll-weight", -1);
        if (power.rarity() == Rarity.SECRET) {
            if (secretChance(cfg) <= 0) return 0;
            return own < 0 ? 1.0 : own;
        }
        double w = own >= 0 ? own : cfg.getDouble("rarity-weights." + power.rarity().name(), power.rarity().defaultWeight());
        return Math.max(0, w);
    }

    /** The chance in percent that a roll lands on ??? (rarity-weights.SECRET), from 0 to 100. */
    public static double secretChance(Configuration cfg) {
        double c = cfg.getDouble("rarity-weights." + Rarity.SECRET.name(), Rarity.SECRET.defaultWeight());
        return Math.max(0, Math.min(100, c));
    }

    /**
     * The chance (0 to 1) that a new roll lands on this power: ??? gets its straight chance (rarity-weights.SECRET, in
     * percent) and every other power shares the rest by weight. A reroll never lands on the power you already have, so
     * for a reroll the other powers are a little more likely.
     */
    public double chance(Power power) {
        return chance(cfg(), power);
    }

    /** The same, straight from a config. */
    public static double chance(Configuration cfg, Power power) {
        double w = weight(cfg, power);
        if (w <= 0) return 0;
        double secret = 0;
        double normal = 0;
        for (Power p : Power.values()) {
            double x = weight(cfg, p);
            if (p.rarity() == Rarity.SECRET) secret += x;
            else normal += x;
        }
        double share = secretShare(cfg, secret > 0, normal > 0);
        return power.rarity() == Rarity.SECRET ? share * w / secret : (1 - share) * w / normal;
    }

    /** How much of every roll goes to ??? (0 to 1), given whether ??? and the other rarities have powers to roll. */
    private static double secretShare(Configuration cfg, boolean anySecret, boolean anyNormal) {
        if (!anySecret) return 0;
        if (!anyNormal) return 1;
        return secretChance(cfg) / 100.0;
    }

    /** A random power for a roll, never the one to exclude (the player's current power) unless it's the only one. */
    public Power randomPower(Power exclude) {
        List<Power> pool = new ArrayList<>();
        for (Power p : Power.values()) if (weight(p) > 0) pool.add(p);
        if (pool.isEmpty()) pool.addAll(List.of(Power.values()));
        if (exclude != null && pool.size() > 1) pool.remove(exclude);
        // ??? is decided first, with its own straight chance; the other rarities share the rest by weight
        List<Power> secret = new ArrayList<>();
        List<Power> normal = new ArrayList<>();
        for (Power p : pool) {
            if (p.rarity() == Rarity.SECRET) secret.add(p);
            else normal.add(p);
        }
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        double share = secretShare(cfg(), !secret.isEmpty(), !normal.isEmpty());
        return pick(share > 0 && rnd.nextDouble() < share ? secret : normal, rnd);
    }

    /** One power from the list, each as likely as its weight (all equally likely if none has a weight above 0). */
    private Power pick(List<Power> from, ThreadLocalRandom rnd) {
        double[] weights = new double[from.size()];
        double total = 0;
        for (int i = 0; i < from.size(); i++) {
            weights[i] = weight(from.get(i));
            total += weights[i];
        }
        if (total <= 0) return from.get(rnd.nextInt(from.size()));
        double roll = rnd.nextDouble(total);
        for (int i = 0; i < from.size(); i++) {
            roll -= weights[i];
            if (roll < 0) return from.get(i);
        }
        return from.get(from.size() - 1);
    }

    public void cleanup(Player p) {
        UUID id = p.getUniqueId();
        rolling.remove(id);
        flashes.remove(id);
        history.remove(id);
        silencedUntil.remove(id);
    }
}
