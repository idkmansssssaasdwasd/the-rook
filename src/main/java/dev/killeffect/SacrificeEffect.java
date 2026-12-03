package dev.killeffect;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * "He sacrifices the rook": a golden rook slides in from the killer's side,
 * crashes into the victim's king and shatters, and the king goes down.
 */
final class SacrificeEffect {

    private static final String KING = "\u265A";
    private static final String ROOK = "\u265C";

    private final KillEffectPlugin plugin;
    private final Set<TextDisplay> active = new HashSet<>();

    SacrificeEffect(KillEffectPlugin plugin) {
        this.plugin = plugin;
    }

    void play(Player victim, Player killer) {
        var cfg = plugin.getConfig();
        Location base = victim.getLocation().add(0, 1.3, 0);
        World world = base.getWorld();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        if (cfg.getBoolean("sound.enabled", true)) {
            playSound(world, base);
        }

        String message = cfg.getString("message", "");
        if (message != null && !message.isBlank()) {
            killer.sendActionBar(MiniMessage.miniMessage().deserialize(message));
        }

        // The rook comes in from the killer's side (random side if they're stacked).
        Vector3f dir = new Vector3f(
                (float) (killer.getLocation().getX() - victim.getLocation().getX()), 0f,
                (float) (killer.getLocation().getZ() - victim.getLocation().getZ()));
        if (dir.lengthSquared() < 0.01f) {
            double a = rng.nextDouble(Math.PI * 2);
            dir.set((float) Math.cos(a), 0f, (float) Math.sin(a));
        }
        Vector3f offset = dir.normalize().mul(3f);

        TextDisplay king = spawnPiece(base, KING, 0xFFFFFF, 2.5f);
        TextDisplay rook = spawnPiece(base.clone().add(offset.x, 0, offset.z), ROOK, 0xFFD700, 2.2f);

        // Slide into the king.
        later(3, () -> animate(rook, new Vector3f(offset).negate(), 2.2f, 6));

        // Impact: the rook shatters and the king goes down.
        later(9, () -> {
            discard(rook);
            world.spawnParticle(Particle.POOF, base, 25, 0.3, 0.3, 0.3, 0.05);
            world.spawnParticle(Particle.CRIT, base, 40, 0.4, 0.4, 0.4, 0.35);

            for (int i = 0; i < 4; i++) {
                TextDisplay shard = spawnPiece(base, ROOK, 0xFFD700, 0.9f);
                Vector3f out = new Vector3f(
                        (float) rng.nextDouble(-1.6, 1.6), 0f, (float) rng.nextDouble(-1.6, 1.6));
                Vector3f peak = new Vector3f(out).mul(0.6f);
                peak.y = 1.0f;
                Vector3f end = new Vector3f(out);
                end.y = -1.1f;

                later(1, () -> animate(shard, peak, 0.9f, 8));
                later(10, () -> animate(shard, end, 0.9f, 12));
                later(26, () -> discard(shard));
            }

            later(6, () -> animate(king, new Vector3f(0f, -1.2f, 0f), 2.5f, 10));
        });

        later(40, () -> discard(king));
    }

    private void playSound(World world, Location loc) {
        var cfg = plugin.getConfig();
        try {
            Sound sound = Sound.sound(
                    Key.key(cfg.getString("sound.key", "killeffect:he_sacrifices_the_rook")),
                    Sound.Source.PLAYER,
                    (float) cfg.getDouble("sound.volume", 1.5),
                    (float) cfg.getDouble("sound.pitch", 1.0));
            world.playSound(sound, loc.getX(), loc.getY(), loc.getZ());
        } catch (RuntimeException e) {
            plugin.getLogger().warning("Could not play kill sound: " + e.getMessage());
        }
    }

    private TextDisplay spawnPiece(Location loc, String glyph, int rgb, float scale) {
        TextDisplay display = loc.getWorld().spawn(loc, TextDisplay.class, d -> {
            d.text(Component.text(glyph, TextColor.color(rgb)));
            d.setBillboard(Display.Billboard.CENTER);
            d.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            d.setShadowed(true);
            d.setPersistent(false);
            d.setTransformation(new Transformation(
                    new Vector3f(), new AxisAngle4f(), new Vector3f(scale), new AxisAngle4f()));
        });
        active.add(display);
        return display;
    }

    private void animate(TextDisplay display, Vector3f translation, float scale, int ticks) {
        if (!display.isValid()) {
            return;
        }
        display.setInterpolationDelay(0);
        display.setInterpolationDuration(ticks);
        display.setTransformation(new Transformation(
                translation, new AxisAngle4f(), new Vector3f(scale), new AxisAngle4f()));
    }

    private void discard(TextDisplay display) {
        display.remove();
        active.remove(display);
    }

    private void later(long ticks, Runnable task) {
        Bukkit.getScheduler().runTaskLater(plugin, task, ticks);
    }

    void cleanup() {
        for (TextDisplay display : new HashSet<>(active)) {
            display.remove();
        }
        active.clear();
    }
}
