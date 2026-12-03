package dev.killeffect;

import org.bukkit.plugin.java.JavaPlugin;

public final class KillEffectPlugin extends JavaPlugin {

    private SacrificeEffect effect;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        effect = new SacrificeEffect(this);
        getServer().getPluginManager().registerEvents(new KillListener(this, effect), this);
        getServer().getPluginManager().registerEvents(new PackListener(this), this);

        String url = getConfig().getString("pack.url", "");
        if (getConfig().getBoolean("pack.enabled", true) && (url.isBlank() || url.contains("YOUR_USER"))) {
            getLogger().warning("pack.url is not set, so players won't get the sound. Set it in config.yml.");
        }
    }

    @Override
    public void onDisable() {
        if (effect != null) {
            effect.cleanup();
        }
    }
}
