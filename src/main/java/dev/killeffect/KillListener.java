package dev.killeffect;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class KillListener implements Listener {

    private final KillEffectPlugin plugin;
    private final SacrificeEffect effect;
    private final Map<UUID, Integer> misses = new HashMap<>();

    public KillListener(KillEffectPlugin plugin, SacrificeEffect effect) {
        this.plugin = plugin;
        this.effect = effect;
    }

    // PlayerDeathEvent only fires for players dying, and getKiller() is only ever a Player,
    // so mob deaths and mob-on-player kills never reach the roll.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) {
            return;
        }

        var cfg = plugin.getConfig();
        double base = cfg.getDouble("luck.base-chance", 0.25);
        double pity = cfg.getDouble("luck.pity-bonus", 0.05);
        double max = cfg.getDouble("luck.max-chance", 0.60);

        UUID id = killer.getUniqueId();
        int missed = misses.getOrDefault(id, 0);
        double chance = Math.min(max, base + pity * missed);

        if (ThreadLocalRandom.current().nextDouble() >= chance) {
            misses.put(id, missed + 1);
            return;
        }

        misses.remove(id);
        effect.play(victim, killer);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        misses.remove(event.getPlayer().getUniqueId());
    }
}
