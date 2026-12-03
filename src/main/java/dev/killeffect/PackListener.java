package dev.killeffect;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

/** Sends the bundled sound pack to players on join. */
public final class PackListener implements Listener {

    private static final UUID PACK_ID =
            UUID.nameUUIDFromBytes("killeffect-pack".getBytes(StandardCharsets.UTF_8));

    private final KillEffectPlugin plugin;

    public PackListener(KillEffectPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var cfg = plugin.getConfig();
        if (!cfg.getBoolean("pack.enabled", true)) {
            return;
        }
        String url = cfg.getString("pack.url", "");
        String sha1 = cfg.getString("pack.sha1", "");
        if (url == null || url.isBlank() || url.contains("YOUR_USER")) {
            return; // not configured yet; onEnable already warned
        }
        try {
            event.getPlayer().setResourcePack(
                    PACK_ID,
                    url,
                    HexFormat.of().parseHex(sha1),
                    MiniMessage.miniMessage().deserialize(cfg.getString("pack.prompt", "")),
                    cfg.getBoolean("pack.required", false));
        } catch (RuntimeException e) {
            plugin.getLogger().warning("Could not send sound pack: " + e.getMessage());
        }
    }
}
