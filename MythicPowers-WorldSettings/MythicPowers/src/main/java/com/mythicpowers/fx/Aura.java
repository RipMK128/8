package com.mythicpowers.fx;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.power.Power;
import com.mythicpowers.power.Theme;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Glowing orbs of your power (its custom icon) that constantly circle you, leaving light behind.
 * How many there are is set by vfx.aura-orbs (6 by default).
 *
 * The orbs stand at your feet and fly their circle inside their own shape: every few ticks each orb gets the next step
 * of its flight and the client glides it there smoothly. So they are only moved when you move. (Before, every orb was
 * moved and turned every 2 ticks and sent to every player nearby, which added up fast with many players together.)
 */
public final class Aura {

    /** One player's orbs. halo = Void's small black hole over the player's head (empty for every other power). */
    private static final class Orbs {
        final Power power;
        final List<ItemDisplay> displays;
        final List<TextDisplay> halo;
        /** Where the orbs were last moved to (the player's feet): they are only moved again once the player moves. */
        Location anchor;

        Orbs(Power power, List<ItemDisplay> displays, List<TextDisplay> halo, Location anchor) {
            this.power = power;
            this.displays = displays;
            this.halo = halo;
            this.anchor = anchor;
        }
    }

    /** Sizes of the black hole's disc, violet rim and outer glow. */
    private static final float[] HALO_SIZE = {4.2f, 3.3f, 4.0f};

    /** Runs (of 2 ticks each) between two steps of an orb's flight. The client glides it from one step to the next. */
    private static final int STEP = 4;

    /** Ticks the client takes to glide the orbs after the player (they follow every 4 ticks). */
    private static final int FOLLOW_TICKS = 4;

    private final MythicPowers plugin;
    private final Map<UUID, Orbs> orbs = new HashMap<>();

    public Aura(MythicPowers plugin) {
        this.plugin = plugin;
    }

    /** How many orbs circle each player (1-12). Void, the strongest power, gets twice as many, on two rings. */
    private int count(Power power) {
        int n = Math.max(1, Math.min(12, plugin.getConfig().getInt("vfx.aura-orbs", 3)));
        return power == Power.EREBUS ? n * 2 : n;
    }

    /** How big each orb is (vfx.aura-orb-size). */
    private float size() {
        return (float) Math.max(0.05, Math.min(2.0, plugin.getConfig().getDouble("vfx.aura-orb-size", 0.28)));
    }

    /** How far from the player the orbs fly, in blocks (vfx.aura-orb-distance). */
    private double distance() {
        return Math.max(0.3, Math.min(5.0, plugin.getConfig().getDouble("vfx.aura-orb-distance", 0.85)));
    }

    /**
     * Called every 2 ticks for each player that has a power, in a world where powers are on.
     * @param vanished true if the player is hidden by a vanish plugin (see vanished)
     */
    public void tick(Player p, Power power, long tick, boolean vanished) {
        boolean hidden = vanished
                || !plugin.getConfig().getBoolean("vfx.aura-shards", true)
                || p.isDead()
                || p.getGameMode() == GameMode.SPECTATOR
                || p.hasPotionEffect(PotionEffectType.INVISIBILITY);
        if (hidden) {
            remove(p);
            return;
        }
        Location base = p.getLocation();
        base.setYaw(0f);
        base.setPitch(0f);
        int count = count(power);
        float size = size();
        double dist = distance();
        boolean isVoid = power == Power.EREBUS;
        Orbs o = orbs.get(p.getUniqueId());
        if (o == null || o.power != power || o.displays.size() != count || broken(o, base)) {
            remove(p);
            o = spawn(p, power, count, base, tick, size, dist);
        }
        // The orbs follow the player every 4 ticks (every other run), and the client glides them over those 4 ticks
        // (FOLLOW_TICKS). Every move is sent to every player nearby, so with many players together moving them every
        // 2 ticks was a big part of the lag; now it is half as much.
        boolean moved = tick % 2 == 0 && o.anchor.distanceSquared(base) > 1.0E-4;
        if (moved) o.anchor = base;
        // while the server is overloaded (Displays.load), the orbs leave no light behind
        boolean trails = plugin.displays().load() < 2;
        Theme t = power.theme();
        List<ItemDisplay> list = o.displays;
        int n = list.size();
        for (int i = 0; i < n; i++) {
            ItemDisplay d = list.get(i);
            if (moved) d.teleport(base);
            if ((tick + i) % STEP == 0) {
                // the next step of its flight and its spin: the client glides it there until the step after
                d.setInterpolationDelay(0);
                d.setInterpolationDuration(STEP * 2);
                d.setTransformation(orbitTf(isVoid, i, n, tick + STEP, size, dist));
            }
            // the orbs leave a little light behind them (Void's twice as often)
            if (trails && (tick + i) % (isVoid ? 8 : 16) == 0) {
                Vector3f at = offset(isVoid, i, n, tick, dist);
                plugin.displays().sprite(base.clone().add(at.x, at.y, at.z), i % 2 == 0 ? t.primary() : t.accent(), 170, 0.12f, 6);
            }
        }
        // Void: a small black hole hovers over your head and slowly pulses
        List<TextDisplay> halo = o.halo;
        for (int i = 0; i < halo.size(); i++) {
            TextDisplay h = halo.get(i);
            if (moved) h.teleport(base.clone().add(0, 2.75, 0));
            if (tick % 10 == 0) {
                h.setInterpolationDelay(0);
                h.setInterpolationDuration(10);
                h.setTransformation(Displays.roundTf(HALO_SIZE[i] * (tick % 20 == 0 ? 1.2f : 0.85f)));
            }
        }
    }

    /** Where orb i of n is, seen from the player's feet, at a given run of the HUD task. */
    private static Vector3f offset(boolean isVoid, int i, int n, long tick, double dist) {
        if (isVoid && i % 2 == 1) {
            // Void's second ring: wider, tilted and turning the other way
            double a = -tick * 0.09 + i * Math.PI * 2 / n;
            double rr = dist * 1.6;
            return new Vector3f((float) (Math.cos(a) * rr), (float) (1.1 + Math.sin(a) * rr * 0.45), (float) (Math.sin(a) * rr));
        }
        double a = tick * 0.12 + i * Math.PI * 2 / n;
        return new Vector3f((float) (Math.cos(a) * dist), (float) (1.0 + Math.sin(tick * 0.07 + i * 1.7) * 0.35),
                (float) (Math.sin(a) * dist));
    }

    /** Orb i's shape at a given run: moved out to its place on the circle and turned by its spin. */
    private static Transformation orbitTf(boolean isVoid, int i, int n, long tick, float size, double dist) {
        return new Transformation(offset(isVoid, i, n, tick, dist), new Quaternionf().rotateY(tick * 0.3f + i),
                new Vector3f(size, size, size), new Quaternionf());
    }

    /**
     * True if the player is hidden by a vanish plugin (SuperVanish, PremiumVanish, EssentialsX... mark them "vanished")
     * or some other player can't see them. Their orbs and sparks would give them away, so those are not shown.
     */
    public static boolean vanished(Player p) {
        for (MetadataValue v : p.getMetadata("vanished")) {
            if (v.asBoolean()) return true;
        }
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other != p && !other.canSee(p)) return true;
        }
        return false;
    }

    private boolean broken(Orbs o, Location base) {
        if (!Objects.equals(o.anchor.getWorld(), base.getWorld())) return true;
        for (ItemDisplay d : o.displays) {
            if (!d.isValid() || !d.getWorld().equals(base.getWorld()) || d.getLocation().distanceSquared(base) > 64) return true;
        }
        for (TextDisplay d : o.halo) {
            if (!d.isValid() || !d.getWorld().equals(base.getWorld()) || d.getLocation().distanceSquared(base) > 64) return true;
        }
        return false;
    }

    private Orbs spawn(Player p, Power power, int count, Location base, long tick, float size, double dist) {
        boolean isVoid = power == Power.EREBUS;
        List<ItemDisplay> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ItemDisplay d = plugin.displays().orb(base, power, size, 0);
            d.setTeleportDuration(FOLLOW_TICKS);
            d.setTransformation(orbitTf(isVoid, i, count, tick, size, dist));
            list.add(d);
        }
        List<TextDisplay> halo = new ArrayList<>();
        if (isVoid) {
            Location head = base.clone().add(0, 2.75, 0);
            Theme t = power.theme();
            halo.add(plugin.displays().roundOrb(head, Displays.VOID_BLACK, HALO_SIZE[0], 255, 0));
            halo.add(plugin.displays().roundRing(head, t.primary(), HALO_SIZE[1], 255, 0));
            halo.add(plugin.displays().roundRing(head, t.accent(), HALO_SIZE[2], 150, 0));
            for (TextDisplay h : halo) h.setTeleportDuration(FOLLOW_TICKS);
        }
        Orbs o = new Orbs(power, list, halo, base);
        orbs.put(p.getUniqueId(), o);
        return o;
    }

    public void remove(Player p) {
        Orbs o = orbs.remove(p.getUniqueId());
        if (o == null) return;
        for (ItemDisplay d : o.displays) plugin.displays().remove(d);
        for (TextDisplay d : o.halo) plugin.displays().remove(d);
    }

    public void removeAll() {
        for (Orbs o : orbs.values()) {
            for (ItemDisplay d : o.displays) plugin.displays().remove(d);
            for (TextDisplay d : o.halo) plugin.displays().remove(d);
        }
        orbs.clear();
    }
}
