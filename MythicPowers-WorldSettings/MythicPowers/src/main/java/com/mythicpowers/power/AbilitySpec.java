package com.mythicpowers.power;

/**
 * @param cooldown     seconds
 * @param damage       raw HP (2 = one heart) of every hit. Dealt as armor-piercing damage.
 * @param radius       blocks (meaning depends on archetype; 0 = single target for PRISON)
 * @param range        blocks
 * @param duration     ticks for timed archetypes, or a count (missiles, waves, lines, targets)
 * @param finaleDamage raw HP of the big final blast, for types that have one (Archetype.hasFinale), else 0.
 *                     In Power.java it is always 0: the real number comes from config.yml (PowerManager.spec).
 */
public record AbilitySpec(String name, String description, Archetype type, double cooldown,
                          double damage, double radius, double range, int duration, Status status,
                          double finaleDamage) {

    public static AbilitySpec ab(String name, String description, Archetype type, double cooldown,
                                 double damage, double radius, double range, int duration, Status status) {
        return new AbilitySpec(name, description, type, cooldown, damage, radius, range, duration, status, 0);
    }
}
