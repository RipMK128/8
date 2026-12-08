package com.mythicpowers.gui;

import com.mythicpowers.MythicPowers;
import com.mythicpowers.power.Power;
import com.mythicpowers.util.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Starts and tracks the in-world power rolls: the Awakening (roll.style: awakening, the default) or the classic wheel
 * (roll.style: wheel).
 */
public final class RollManager {

    private final MythicPowers plugin;
    private final Map<UUID, RollAnimation> sessions = new HashMap<>();

    public RollManager(MythicPowers plugin) {
        this.plugin = plugin;
    }

    public boolean isRolling(Player p) {
        return sessions.containsKey(p.getUniqueId());
    }

    /** Starts a normal spin that lands on a random power. */
    public boolean start(Player p) {
        return start(p, null);
    }

    /**
     * Starts the roll. The result is decided (and saved) up front so quitting or skipping mid-roll can't be abused.
     * @param forced the power the roll ends on (/power reroll set), or null for a random one
     * @return false if the roll could not start (already rolling, or powers are off in this world)
     */
    public boolean start(Player p, Power forced) {
        if (sessions.containsKey(p.getUniqueId())) return false;
        if (!plugin.powers().worldEnabled(p.getWorld())) {
            p.sendMessage(Text.msg("Powers are disabled in this world, so you can't roll here.", NamedTextColor.RED));
            return false;
        }
        if (p.getOpenInventory().getTopInventory().getHolder(false) instanceof PowersGui.Holder) p.closeInventory();
        Power current = plugin.powers().get(p);
        // their very first power (not a reroll, and not a power that was taken out of the plugin)
        boolean first = current == null && plugin.powers().removedPower(p) == null;
        Power result = forced != null ? forced : plugin.powers().randomPower(current);
        plugin.powers().setRolling(p, true);
        plugin.powers().set(p, result);
        RollAnimation session = "wheel".equalsIgnoreCase(plugin.getConfig().getString("roll.style", "awakening").trim())
                ? new RollSession(plugin, this, p, result)
                : new AwakeningSession(plugin, this, p, result, first);
        sessions.put(p.getUniqueId(), session);
        session.begin();
        return true;
    }

    /** The player sneaked while rolling: skip to the end, if roll.skippable allows it. They still get the same power. */
    public void skip(Player p) {
        RollAnimation s = sessions.get(p.getUniqueId());
        if (s != null && plugin.getConfig().getBoolean("roll.skippable", true)) s.skip();
    }

    /**
     * Spins a player who has no power yet (roll.on-first-join), after a delay, but only once they
     * are standing in a world where powers are enabled. Called on join and when changing worlds.
     * A player whose power was taken out of the plugin always gets a new spin, even with roll.on-first-join off.
     */
    public void autoRollIfNeeded(Player p, long delayTicks) {
        boolean lostPower = plugin.powers().removedPower(p) != null;
        if (!lostPower && !plugin.getConfig().getBoolean("roll.on-first-join", true)) return;
        if (plugin.powers().has(p) || isRolling(p) || !plugin.powers().canUse(p)) return;
        if (!plugin.powers().worldEnabled(p.getWorld())) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline() || plugin.powers().has(p) || isRolling(p)) return;
            if (!plugin.powers().worldEnabled(p.getWorld())) return;
            String removed = plugin.powers().removedPower(p);
            if (removed != null) {
                p.sendMessage(Text.msg("Your power, " + removed + ", was taken out of MythicPowers, so you get a new spin!",
                        NamedTextColor.GOLD));
            }
            start(p);
        }, Math.max(1, delayTicks));
    }

    void finished(Player p) {
        sessions.remove(p.getUniqueId());
    }

    public void onQuit(Player p) {
        RollAnimation s = sessions.remove(p.getUniqueId());
        if (s != null) {
            s.stop();
            s.cleanup();
        }
        plugin.powers().setRolling(p, false);
    }

    public void shutdown() {
        for (RollAnimation s : new ArrayList<>(sessions.values())) {
            s.stop();
            s.cleanup();
            plugin.powers().setRolling(s.player(), false);
        }
        sessions.clear();
    }
}
