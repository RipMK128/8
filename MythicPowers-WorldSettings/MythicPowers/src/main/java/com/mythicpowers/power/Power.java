package com.mythicpowers.power;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;

import static com.mythicpowers.power.AbilitySpec.ab;
import static com.mythicpowers.power.Archetype.*;
import static com.mythicpowers.power.Rarity.*;
import static com.mythicpowers.power.Status.*;

/**
 * All 20 powers (1.21.0 took twenty out: Astral, Tempest, Verdant, Tidal, Fate, Gorgon, Soul, Venom, Nebula, Abyss,
 * Quantum, Nightmare, Prism, Anansi, Hydra, Quetzalcoatl, Anubis, Ouroboros, Banshee and Kitsune). Every rarity is still
 * there and every ability type is still used by at least one power.
 * Most have 2 abilities + 1 ultimate + 1 passive. Erebus has 4 abilities + 1 ultimate + 1 passive (Umbra and Starfall
 * had five too, until 1.28.0).
 *
 * 1.26.0 gave every power a new name (the second name below is the old one, so saved players, old commands and old
 * config.yml folders still find it), made Erebus (Void) the only power of the ??? rarity and moved Umbra (Eclipse) and
 * Starfall (StrikeDown) down to Mythic. Starfall's first three abilities got new types there, so no two Mythic powers
 * share an ability type. 1.27.0 gave every ability and passive a new name too (the 1.26 ability names are in
 * MythicPowers.abilityNames126, so config.yml can be updated).
 * ab(name, description, archetype, cooldownSec, damageHP, radius, range, duration/count, status)
 */
public enum Power {

    // ======================== THE ORIGINAL EIGHT ========================

    EREBUS("Erebus", "Void", SECRET, Material.ECHO_SHARD, "◈", "erased from existence",
            "The primordial dark, the hungry nothing that was here before the stars. The only power of the ??? rarity and the strongest power there is: five abilities that hit harder than any other, ten times the effects of a normal power, and an ultimate that tears a black hole open over the battlefield.",
            Theme.of(0x7A2CFF, 0x14002B, 0xD6A8FF, Material.BLACK_CONCRETE, Material.PURPLE_STAINED_GLASS, "◈⟡✧◇⊘◬",
                    Sound.BLOCK_END_PORTAL_FRAME_FILL, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE),
            // 1.20: Strength I (was III, which made a sword crit close to a one-shot) and Resistance I instead
            Passive.effects("Primordial", "The void walks with you: permanent Speed II, Strength I, Resistance I and Fire Resistance, and you never take fall damage.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 1),
                    new Passive.Buff(PotionEffectType.STRENGTH, 0),
                    new Passive.Buff(PotionEffectType.RESISTANCE, 0),
                    new Passive.Buff(PotionEffectType.FIRE_RESISTANCE, 0)),
            ab("Spear of Nothing", "Tear a triple lance of pure nothingness through space, piercing every foe in its path and leaving a wound in reality behind.", BEAM, 4, 9, 2.0, 40, 0, SLOW),
            ab("Starless Step", "Step through a rift in reality. A black hole swallows the spot you leave and another one detonates where you arrive.", BLINK, 5, 9, 5.5, 28, 0, BLIND),
            ab("Hungering Shards", "Release eight hunting fragments of the void that seek out enemies and burst into tiny black holes.", ORB, 7, 5, 4, 40, 8, DARKNESS),
            ab("Unbeing", "Brand up to eight enemies. A moment later the void tears them out of existence and silences their powers.", MARK, 10, 12, 0, 32, 30, SILENCE),
            ab("Devourer of Stars", "Rise above the battlefield and open a black hole in the sky, circled by three smaller ones. It drags everything in, void lightning tears the ground apart, then it collapses in a cataclysmic explosion.", OBLIVION, 70, 2.5, 15, 0, 140, SLOW)),

    // 1.26.0: Mythic now (it was in the top rarity). Its first three abilities were a chain bolt, a leap and a thrown
    // mace, the same types as Pandora's Jinx Chain and Odinson's Bifrost Leap and Thunder Throw, so they got new types.
    // 1.28.0: two abilities and the ultimate, like every Mythic power (Bolt Rush and Cloudburst are gone).
    STARFALL("Starfall", "StrikeDown", MYTHIC, Material.MACE, "⚡", "struck down from the heavens",
            "When the heavens fall, they fall on your enemies. The abyss and the black sun, bound together by the storm: a black hole and a black sun in one ultimate, and meteors that fall on every enemy within 100 blocks.",
            Theme.of(0xFFD21F, 0x7A2CFF, 0xFF8A1F, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, "⚡◈◉ϟ✦",
                    Sound.ITEM_TRIDENT_THUNDER, Sound.ENTITY_LIGHTNING_BOLT_THUNDER),
            // 1.20: Strength I (was II)
            Passive.effects("Skyborn", "Permanent Speed II, Fire Resistance and Strength I, and you never take fall damage.",
                    Passive.Special.NO_FALL,
                    new Passive.Buff(PotionEffectType.SPEED, 1),
                    new Passive.Buff(PotionEffectType.FIRE_RESISTANCE, 0),
                    new Passive.Buff(PotionEffectType.STRENGTH, 0)),
            ab("Skybrand", "Brand up to five enemies in front of you with lightning. A moment later the storm strikes each of them down and slows them.", MARK, 6, 7, 0, 30, 30, SLOW),
            ab("Meteor Mace", "Swing the mace of heaven in a wide arc. A cone of lightning smashes everyone in front of you and silences their powers.", CONE, 7, 6.5, 4.5, 9, 0, SILENCE),
            ab("Heavenfall", "Rise into the storm as a black hole and a black sun circle each other in the sky. Lightning strikes down everything around you, meteors fall on every enemy within 100 blocks, then the two collide in one colossal blast.", JUDGEMENT, 80, 3.5, 13, 100, 120, SLOW)),

    CIPHER("Cipher", "Null", LEGENDARY, Material.STRUCTURE_VOID, "∅", "nullified",
            "Not darkness, not light: the zero at the end of everything. Cipher deletes power and leaves only silence behind.",
            Theme.of(0xF2F2F2, 0x2A2A2A, 0x3DFFD8, Material.WHITE_CONCRETE, Material.LIGHT_GRAY_STAINED_GLASS, "∅⌀Ø⊘",
                    Sound.BLOCK_BEACON_DEACTIVATE, Sound.BLOCK_CONDUIT_DEACTIVATE),
            Passive.effect("Encrypted", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Redact", "Brand up to five enemies in front of you. A moment later their existence is set to zero, silencing their powers.", MARK, 13, 7, 0, 20, 30, SILENCE),
            ab("White Noise", "Release a crescent of static that erases everything it passes through.", WAVE, 9, 5, 3, 16, 1, WEAKNESS),
            ab("Zero Field", "Collapse an area into a null field. Enemies inside are trapped, silenced and slowly deleted.", PRISON, 75, 1.8, 6, 22, 80, SILENCE)),

    SERAPH("Seraph", "Light", EPIC, Material.GLOWSTONE_DUST, "✦", "purified",
            "Blinding radiance with six burning wings. Seraph strikes from afar and passes judgement on all beneath it.",
            Theme.of(0xFFF3B0, 0xFFC93C, 0xFFFFFF, Material.PEARLESCENT_FROGLIGHT, Material.YELLOW_STAINED_GLASS, "✦✧☀✶",
                    Sound.BLOCK_BEACON_ACTIVATE, Sound.BLOCK_AMETHYST_BLOCK_CHIME),
            Passive.effect("Halo", "Permanent night vision.", PotionEffectType.NIGHT_VISION, 0),
            ab("Dawnbreak", "Fire a searing lance of light that reveals everything it pierces.", BEAM, 7, 5, 1.2, 28, 0, GLOW),
            ab("Sanctuary", "Raise a wall of holy light in front of you for 5 seconds. Enemies who touch it are blinded and thrown back, and arrows bounce off it.", WALL, 13, 5, 4.5, 4, 100, BLIND),
            ab("Choir of Spears", "Call down a storm of radiant spears from the heavens upon the target area.", RAIN, 75, 3, 7, 28, 70, GLOW)),

    NIGHTFALL("Nightfall", "Dark", EPIC, Material.WITHER_ROSE, "☽", "consumed",
            "The crimson dark that hunts. Nightfall withers its prey and smothers the light around them.",
            Theme.of(0xC41E3A, 0x1A0008, 0x5C0A1E, Material.POLISHED_BLACKSTONE, Material.RED_STAINED_GLASS, "☽✠✟☾",
                    Sound.ENTITY_WITHER_SHOOT, Sound.ENTITY_WITHER_BREAK_BLOCK),
            Passive.effect("Dusk Stalker", "Permanent Haste I.", PotionEffectType.HASTE, 0),
            ab("Crimson Sickle", "Hurl a blood-red crescent that cuts through every enemy on its way out, then curves back to your hand and cuts them again, smothering them in darkness.", BOOMERANG, 9, 4.5, 2.2, 20, 0, DARKNESS),
            ab("Night Leash", "Chain the enemy you look at to yourself for 3 seconds. The chain withers them, and if they try to run it drags them back.", TETHER, 14, 1.6, 3, 20, 60, WITHER),
            ab("Scarlet Moon", "Raise a blood moon over the battlefield. For 6 seconds it strikes the three closest enemies beneath it with crimson lightning every half second.", TOTEM, 80, 3.2, 10, 22, 120, WITHER)),

    WRAITH("Wraith", "Shadow", RARE, Material.PHANTOM_MEMBRANE, "◐", "swallowed by shadow",
            "Swift and unseen. Wraith strikes from angles no one is watching.",
            Theme.of(0x6E6E8C, 0x0E0E14, 0xB9B9D6, Material.GRAY_CONCRETE, Material.TINTED_GLASS, "◐◑◒◓",
                    Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, Sound.ENTITY_PLAYER_ATTACK_SWEEP),
            Passive.effect("Unseen", "Permanent Speed I.", PotionEffectType.SPEED, 0),
            ab("Hollow Twin", "Melt into the shadows and turn invisible. A shadow double of you runs on ahead and bursts when an enemy reaches it or after 2 seconds, blinding everyone nearby.", DECOY, 9, 5.5, 3.5, 10, 40, BLIND),
            ab("Veil Strike", "Vanish and reappear where you are looking, tearing into nearby enemies.", BLINK, 10, 5, 3, 15, 0, WEAKNESS),
            ab("Ghost Waltz", "Summon orbiting shadow blades that shred everything around you.", AURA, 60, 2, 4.5, 0, 120, BLIND)),

    // 1.26.0: Mythic now (it was in the top rarity); none of its ability types clash with another Mythic power's.
    // 1.28.0: two abilities and the ultimate, like every Mythic power (Penumbra and Ring of Fire are gone).
    UMBRA("Umbra", "Eclipse", MYTHIC, Material.SUNFLOWER, "◉", "eclipsed",
            "When the moon devours the sun, the shadow it casts is the umbra. Born where the light dies: the corona's fire in every blow, and an ultimate that hangs a burning black sun over the battlefield.",
            Theme.of(0xFF8A1F, 0x0B0B0B, 0xFFE3A3, Material.BLACK_CONCRETE, Material.ORANGE_STAINED_GLASS, "◉☉◯●",
                    Sound.BLOCK_BEACON_POWER_SELECT, Sound.ENTITY_GENERIC_EXPLODE),
            Passive.effect("Solar Fury", "The corona burns in your blows: permanent Strength I.", PotionEffectType.STRENGTH, 0),
            ab("Burning Gaze", "Pour a ray of corona fire out of your hands for 1.5 seconds. It follows your aim, pierces every foe in its path and sets them ablaze.", RAY, 7, 1.6, 1.8, 36, 30, BURN),
            ab("Moon's Maw", "Hang a miniature eclipse where you look. It drags enemies in, blinds them and scorches them with every pulse before it collapses.", SINGULARITY, 13, 2, 5.5, 24, 60, BLIND),
            ab("Dying Star", "Rise into the sky and become the eclipse. A burning black sun sweeps the ground with corona flares, its pulses throw everyone back, then it explodes like a dying star.", CORONA, 90, 2, 12, 0, 140, BURN)),

    PANDORA("Pandora", "Chaos", MYTHIC, Material.END_CRYSTAL, "✺", "torn apart by chaos",
            "The box that should never have been opened. Pandora never looks the same twice and curses everything it touches.",
            new Theme(0xFF1F5A, 0x00F0FF, 0xFFD000, Material.MAGENTA_GLAZED_TERRACOTTA, Material.MAGENTA_STAINED_GLASS, "✺✹☄✷",
                    Sound.ENTITY_EVOKER_CAST_SPELL, Sound.ENTITY_FIREWORK_ROCKET_BLAST, Theme.Mode.CHAOTIC),
            Passive.effect("Mischief", "Permanent Haste II.", PotionEffectType.HASTE, 1),
            ab("Jinx Chain", "A crackling bolt of chaos that jumps between four enemies, scrambling their senses.", CHAIN, 9, 5, 7, 22, 4, NAUSEA),
            ab("Wild Tide", "Release a wave of broken physics that flings enemies into the air.", WAVE, 11, 6, 3.5, 18, 1, LEVITATE),
            ab("The Box Opens", "Reality shatters. Chaotic strikes rain across a huge area, each carrying a random curse.", CATACLYSM, 90, 4, 10, 0, 90, RANDOM)),

    // ======================== THE REST ========================

    EMBER("Ember", "Inferno", COMMON, Material.BLAZE_POWDER, "♨", "incinerated",
            "Living wildfire. Ember sets the world ablaze and leaves nothing but ash.",
            Theme.of(0xFF5A00, 0xFFB000, 0x8B0000, Material.MAGMA_BLOCK, Material.ORANGE_STAINED_GLASS, "♨✹✦",
                    Sound.ITEM_FIRECHARGE_USE, Sound.ENTITY_BLAZE_SHOOT),
            Passive.effect("Kindled", "Permanent fire resistance.", PotionEffectType.FIRE_RESISTANCE, 0),
            ab("Scorch Beam", "Fire a lance of white-hot flame that ignites everything it pierces.", BEAM, 7, 5, 1.2, 24, 0, BURN),
            ab("Firebreath", "Breathe a roaring stream of fire for 2.5 seconds. It follows your aim and burns everything in front of you.", RAY, 12, 1.1, 1.4, 10, 50, BURN),
            ab("Magma Rain", "Rain molten meteors upon the target area.", RAIN, 75, 3, 7, 26, 70, BURN)),

    GLACIER("Glacier", "Frost", COMMON, Material.BLUE_ICE, "❄", "shattered",
            "The bite of eternal winter. Glacier slows, freezes and shatters.",
            Theme.of(0xA8E6FF, 0xFFFFFF, 0x3FA9F5, Material.BLUE_ICE, Material.LIGHT_BLUE_STAINED_GLASS, "❄❅❆✻",
                    Sound.ENTITY_PLAYER_HURT_FREEZE, Sound.BLOCK_GLASS_BREAK),
            Passive.effect("Frozen Hide", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Hailstone", "Hurl a spinning shard of ice that shatters into a freezing burst.", ORB, 8, 6, 3, 28, 1, FREEZE),
            ab("Cold Snap", "Blast freezing air outward, frostbiting all nearby enemies.", NOVA, 12, 5, 5, 0, 0, FREEZE),
            ab("Deep Freeze", "Freeze an entire area solid. Enemies inside are locked in place and slowly shattered.", PRISON, 70, 1.6, 6, 20, 80, FREEZE)),

    VAMPIRE("Vampire", "Blood", RARE, Material.REDSTONE, "✚", "drained dry",
            "Every heartbeat is a weapon. Vampire steals life from its enemies to fuel its own.",
            Theme.of(0xD0002A, 0x4A000E, 0xFF5C7A, Material.REDSTONE_BLOCK, Material.RED_STAINED_GLASS, "✚♱☩✟",
                    Sound.ENTITY_WARDEN_HEARTBEAT, Sound.ENTITY_PLAYER_HURT_SWEET_BERRY_BUSH),
            Passive.special("Lifedrinker", "Killing an enemy heals you for 2❤.", Passive.Special.HEAL_ON_KILL),
            ab("Bloodletting", "Slash a crescent of blood forward, stealing life from everyone it cuts.", WAVE, 9, 5, 3, 15, 1, LIFESTEAL),
            ab("Bite Mark", "Brand enemies in front of you; their blood bursts out and flows back to you.", MARK, 13, 6, 0, 18, 30, LIFESTEAL),
            ab("Bloodfeast", "Create a whirlpool of blood that drags enemies in and drains them.", SINGULARITY, 75, 1.6, 6.5, 22, 90, LIFESTEAL)),

    TREMOR("Tremor", "Terra", COMMON, Material.DRIPSTONE_BLOCK, "▲", "crushed",
            "The strength of the mountains. Tremor shakes the earth and buries its foes in stone.",
            Theme.of(0xC2A27A, 0x5C4033, 0xE8D5B0, Material.DRIPSTONE_BLOCK, Material.COBBLED_DEEPSLATE, "▲◆■",
                    Sound.ENTITY_IRON_GOLEM_ATTACK, Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR),
            Passive.effect("Stoneskin", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Stone Bulwark", "Raise a wall of stone light in front of you for 5 seconds. Enemies who touch it are slowed and thrown back, and arrows bounce off it.", WALL, 14, 4, 4, 4, 100, SLOW),
            ab("Groundbreaker", "Leap high into the air and slam into the ground where you look, launching everyone around you skyward.", LEAP, 12, 6, 5, 14, 0, KNOCKUP),
            ab("Titan Pillar", "Raise a towering monolith where you look. For 6 seconds it hurls stone at the three closest enemies every half second.", TOTEM, 65, 3, 9, 20, 120, SLOW)),

    ZEPHYR("Zephyr", "Gale", COMMON, Material.FEATHER, "༄", "blown away",
            "The untamed sky. Zephyr is the fastest power alive and scatters enemies like leaves.",
            Theme.of(0xE8FFF7, 0x8FE3C8, 0xFFFFFF, Material.WHITE_STAINED_GLASS, Material.GLASS, "༄≈∿",
                    Sound.ENTITY_PHANTOM_FLAP, Sound.ENTITY_ENDER_DRAGON_FLAP),
            Passive.effect("Windrunner", "Permanent Speed II.", PotionEffectType.SPEED, 1),
            ab("Slipstream", "Ride a cyclone forward, flinging enemies into the air.", DASH, 6, 4, 2.5, 10, 0, KNOCKUP),
            ab("Air Razor", "Throw a spinning blade of wind. It slices every enemy on its way out, then whirls back to you and slices them again, flinging them into the air.", BOOMERANG, 8, 4, 2.2, 16, 0, KNOCKUP),
            ab("Hurricane", "Wrap yourself in a raging cyclone of wind blades.", AURA, 60, 2, 5, 0, 120, LEVITATE)),

    AEON("Aeon", "Chrono", MYTHIC, Material.CLOCK, "⌛", "erased from the timeline",
            "Master of the second hand. Aeon freezes time, rewinds mistakes and strikes before you can blink.",
            Theme.of(0xFFC857, 0x2EC4B6, 0xFFF4D6, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, "⌛ⅫⅢⅥⅨ",
                    Sound.BLOCK_BELL_RESONATE, Sound.BLOCK_NOTE_BLOCK_BELL),
            Passive.effect("Borrowed Time", "Permanent Haste II.", PotionEffectType.HASTE, 1),
            ab("Time Needle", "Fire a needle of frozen time that pierces and slows everything in its path.", BEAM, 7, 5, 1.2, 26, 0, SLOW),
            ab("Backtrack", "Snap back to where you were 3 seconds ago, restoring the health you had then and damaging enemies you leave behind.", REWIND, 18, 5, 3.5, 0, 60, SLOW),
            ab("Frozen Hour", "Stop time in a large area. Enemies inside are frozen in place and torn apart by the stillness.", PRISON, 85, 1.6, 8, 20, 80, ROOT)),

    GRAVITON("Graviton", "Gravity", EPIC, Material.ANVIL, "⊗", "crushed under their own weight",
            "The one force nothing escapes. Graviton pulls, crushes and devours.",
            Theme.of(0xA45CFF, 0x1C1C3C, 0xE0C3FF, Material.CRYING_OBSIDIAN, Material.PURPLE_STAINED_GLASS, "⊗⊕⊙",
                    Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, Sound.BLOCK_ANVIL_LAND),
            Passive.special("Weightless", "You never take fall damage.", Passive.Special.NO_FALL),
            ab("Crater Drop", "Leap into the air and come down with your weight multiplied, crushing the ground where you look and dragging everyone around into the crater.", LEAP, 11, 6, 5.5, 16, 0, PULL),
            ab("Gravity Snare", "Plant a well of gravity where you look. It waits for 15 seconds, and when an enemy steps close it collapses, crushing and slowing everyone nearby and pulling them into the middle.", TRAP, 13, 7, 4, 22, 300, SLOW),
            ab("Collapsar", "Create a black hole that devours everything around it before exploding.", SINGULARITY, 80, 1.8, 7.5, 22, 100, SLOW)),

    GEODE("Geode", "Crystal", RARE, Material.AMETHYST_CLUSTER, "❖", "crystallized",
            "Beauty sharp enough to kill. Geode grows spikes, cages and razor shards.",
            Theme.of(0xE58CFF, 0x7B3FD1, 0xFFE6FF, Material.AMETHYST_BLOCK, Material.PINK_STAINED_GLASS, "❖◆◇",
                    Sound.BLOCK_AMETHYST_CLUSTER_PLACE, Sound.BLOCK_AMETHYST_CLUSTER_BREAK),
            Passive.effect("Crystalline", "Permanent Resistance I.", PotionEffectType.RESISTANCE, 0),
            ab("Shard Trail", "Crystal spikes burst from the ground in a line.", ERUPTION, 11, 6, 1.8, 15, 1, SLOW),
            ab("Prism Wall", "Grow a wall of living crystal in front of you for 6 seconds. Enemies who touch it are cut, weakened and thrown back, and arrows bounce off it.", WALL, 13, 4.5, 4, 4, 120, WEAKNESS),
            ab("Amethyst Tomb", "Encase an area in living crystal, trapping and grinding down enemies inside.", PRISON, 70, 1.7, 6, 20, 80, ROOT)),

    GRIMOIRE("Grimoire", "Arcane", EPIC, Material.ENCHANTED_BOOK, "ᚨ", "unwritten",
            "The raw language of magic, bound in one book. Grimoire writes runes into reality and detonates them.",
            Theme.of(0x8F5CFF, 0x00BFFF, 0xFF8CFF, Material.LAPIS_BLOCK, Material.BLUE_STAINED_GLASS, "ᚠᚢᚦᚨᚱᚲᚷᚹ",
                    Sound.ENTITY_ILLUSIONER_CAST_SPELL, Sound.BLOCK_ENCHANTMENT_TABLE_USE),
            Passive.special("Quickcast", "All your cooldowns are 15% shorter.", Passive.Special.COOLDOWN_REDUCTION),
            ab("Rune Darts", "Fire three homing arcane missiles in quick succession.", ORB, 8, 3, 2.5, 28, 3, GLOW),
            ab("Binding Glyph", "Seal enemies with a rune that detonates and silences them.", MARK, 13, 7, 0, 20, 30, SILENCE),
            ab("Final Chapter", "Inscribe a vast ritual circle that bombards everything inside it.", CATACLYSM, 85, 3.5, 9, 0, 80, WEAKNESS)),

    ASHBORN("Ashborn", "Phoenix", LEGENDARY, Material.FIRE_CHARGE, "❂", "reduced to ashes",
            "The firebird that cannot die. Ashborn dives from the sky and rises again from its own ashes.",
            Theme.of(0xFF7B00, 0xFFD000, 0xFF2E00, Material.SHROOMLIGHT, Material.ORANGE_STAINED_GLASS, "❂✹✦",
                    Sound.ENTITY_ENDER_DRAGON_FLAP, Sound.ITEM_FIRECHARGE_USE),
            Passive.special("From the Ashes", "Once every 5 minutes, survive a killing blow and rise from the ashes.", Passive.Special.REBIRTH),
            ab("Cinder Flight", "Dash forward on wings of flame, burning everything you pass.", DASH, 7, 5, 2.5, 10, 0, BURN),
            ab("Pyre Dive", "Spread your wings, soar into the sky and dive onto the spot you are looking at in a blast of fire.", LEAP, 11, 6, 4, 18, 0, BURN),
            ab("Ashen Sky", "Soar above a burning sigil and rain phoenix fire across the area.", CATACLYSM, 85, 3.5, 9, 0, 80, BURN)),

    // ======================== 1.16.0 ========================
    // Odinson (Mythic, a force out of myth like Pandora and Aeon) and Tengu (Legendary). Tengu brought the Cone and
    // Tornado ability types; like every power, neither shares an ability type with another power of its rarity.

    ODINSON("Odinson", "Thor", MYTHIC, Material.HEAVY_CORE, "ᚦ", "hammered into the ground",
            "The son of Odin, thunderer of Asgard. His hammer flies out and always comes back, his leaps split the earth, and his storms rain hammers from the sky.",
            Theme.of(0x7EC8FF, 0x1D2A4D, 0xFFF07A, Material.IRON_BLOCK, Material.LIGHT_BLUE_STAINED_GLASS, "ᚦᚢᚱᛏ",
                    Sound.ITEM_TRIDENT_THUNDER, Sound.ENTITY_LIGHTNING_BOLT_IMPACT),
            Passive.effects("Odin's Blood", "Thunder runs in your blood: permanent Strength I and Speed I.", Passive.Special.NONE,
                    new Passive.Buff(PotionEffectType.STRENGTH, 0),
                    new Passive.Buff(PotionEffectType.SPEED, 0)),
            ab("Thunder Throw", "Hurl Mjölnir where you look. It smashes through every enemy on its way out, then flies back to your hand and smashes them again, throwing them into the air.", BOOMERANG, 8, 4.5, 2.5, 26, 0, KNOCKUP),
            ab("Bifrost Leap", "Leap high into the storm and come down where you look with the force of a thunderclap, blinding everyone around you.", LEAP, 11, 6, 5.5, 20, 0, BLIND),
            ab("Ragnarök", "Call a storm of lightning-forged hammers down on the area you look at. For 4 seconds they slam into the ground, and every hammer hits everything near where it lands.", RAIN, 80, 3.5, 7, 30, 80, SLOW)),

    TENGU("Tengu", "Susanoo", LEGENDARY, Material.DIAMOND_SWORD, "⚔", "cut down by the storm",
            "The winged mountain spirit and master of the blade, who taught swordsmen in the heart of the storm. Tengu cuts with the wind and calls thunder down from its shrine.",
            Theme.of(0xA9B8FF, 0x1A1F3D, 0xE6F3FF, Material.CALCITE, Material.BLUE_STAINED_GLASS, "嵐雷風刀",
                    Sound.ENTITY_PLAYER_ATTACK_SWEEP, Sound.ITEM_TRIDENT_HIT),
            Passive.effect("Mountain Spirit", "Permanent Strength I.", PotionEffectType.STRENGTH, 0),
            ab("Wing Slash", "Swing the storm sword in a wide arc: a cone of cutting wind slashes everyone in front of you and leaves them weakened.", CONE, 8, 5, 4, 8, 0, WEAKNESS),
            ab("Feather Fan", "Raise a cyclone that rolls forward along the ground for 4 seconds. It drags enemies in and batters them every half second, slowing them.", TORNADO, 12, 1.5, 3.5, 18, 80, SLOW),
            ab("Storm Torii", "Raise a storm shrine where you look. For 6 seconds it calls lightning down on the three closest enemies every half second.", TOTEM, 75, 3, 11, 26, 120, SLOW));

    private final String displayName;
    /** The name the power had before 1.26.0, like "Void". */
    private final String oldName;
    private final Rarity rarity;
    private final Material icon;
    private final String glyph;
    private final String verb;
    private final String lore;
    private final Theme theme;
    private final Passive passive;
    private final AbilitySpec[] abilities;

    Power(String displayName, String oldName, Rarity rarity, Material icon, String glyph, String verb, String lore,
          Theme theme, Passive passive, AbilitySpec... abilities) {
        this.displayName = displayName;
        this.oldName = oldName;
        this.rarity = rarity;
        this.icon = icon;
        this.glyph = glyph;
        this.verb = verb;
        this.lore = lore;
        this.theme = theme;
        this.passive = passive;
        this.abilities = abilities.clone();
    }

    public String displayName() { return displayName; }
    public Rarity rarity() { return rarity; }
    public Material icon() { return icon; }
    public String glyph() { return glyph; }
    public String verb() { return verb; }
    public String lore() { return lore; }
    public Theme theme() { return theme; }
    public Passive passive() { return passive; }

    /** The name this power had before 1.26.0, like "Void" for Erebus. */
    public String oldName() { return oldName; }

    /** Its folder in config.yml before 1.26.0, like "void" (powers.void). */
    public String oldId() { return oldName.toLowerCase(Locale.ROOT); }

    /**
     * The rarity this power had before 1.26.0: Umbra and Starfall were in the top rarity with Erebus. Only used to work
     * out the default numbers of old versions, so an old config.yml is still updated correctly.
     */
    public Rarity rarityBefore126() {
        return this == UMBRA || this == STARFALL ? SECRET : rarity;
    }

    /** The ability as written in the code. Use PowerManager.spec(...) for the version with config changes. */
    public AbilitySpec ability(int slot) {
        return abilities[Math.max(1, Math.min(abilities.length, slot)) - 1];
    }

    /** 3 for most powers, 5 for Erebus. The last one is always the ultimate. */
    public int abilityCount() {
        return abilities.length;
    }

    public boolean isUltimate(int slot) {
        return slot == abilities.length;
    }

    /**
     * The keys everybody starts with (each player can pick their own in /power -> Controls, see PowerManager.combos).
     * controls.layout: shift (the default since 1.17.1). F on its own swaps items between your hands like normal. Hold
     * Shift and tap F once, twice or three times for abilities 1 to 3. Powers with 5 abilities: triple-tap F (without
     * Shift) for ability 4 and double-tap F for the ultimate; a single tap still swaps hands, the second tap swaps them back.
     */
    private static final Combo[] SHIFT_3 = {Combo.SHIFT_F, Combo.SHIFT_F2, Combo.SHIFT_F3};
    private static final Combo[] SHIFT_5 = {Combo.SHIFT_F, Combo.SHIFT_F2, Combo.SHIFT_F3, Combo.F3, Combo.F2};
    /** controls.layout: classic. F alone casts too, so it never swaps hands: F, Shift+F, Shift+F F. */
    private static final Combo[] CLASSIC_3 = {Combo.F, Combo.SHIFT_F, Combo.SHIFT_F2};
    /** Classic, powers with 5 abilities: F, Shift+F, Shift+F F F, Shift+F F, and F F for the ultimate. */
    private static final Combo[] CLASSIC_5 = {Combo.F, Combo.SHIFT_F, Combo.SHIFT_F3, Combo.SHIFT_F2, Combo.F2};

    /** True = the shift controls, false = the classic ones. Set from controls.layout whenever config.yml is loaded. */
    private static volatile boolean shiftLayout = true;

    public static void useShiftLayout(boolean shift) {
        shiftLayout = shift;
    }

    /** True if the server's keys are the shift controls (F on its own swaps hands like normal). */
    public static boolean shiftLayout() {
        return shiftLayout;
    }

    /** The keys a player starts with for a power with this many abilities (3 or 5), from controls.layout. */
    public static Combo[] defaultCombos(int abilityCount) {
        if (abilityCount >= 5) return (shiftLayout ? SHIFT_5 : CLASSIC_5).clone();
        return (shiftLayout ? SHIFT_3 : CLASSIC_3).clone();
    }

    public boolean hasArchetype(Archetype type) {
        for (AbilitySpec a : abilities) if (a.type() == type) return true;
        return false;
    }

    public String id() { return name().toLowerCase(); }

    public Component title() {
        return Component.text(glyph + " " + displayName, theme.text())
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false);
    }

    /** A power from its id or name, new or old: "erebus", "Erebus" and the old "void" all give Erebus. */
    public static Power fromId(String id) {
        if (id == null) return null;
        String s = id.trim();
        for (Power p : values()) {
            if (p.name().equalsIgnoreCase(s) || p.displayName.equalsIgnoreCase(s) || p.oldName.equalsIgnoreCase(s)) return p;
        }
        return null;
    }
}
