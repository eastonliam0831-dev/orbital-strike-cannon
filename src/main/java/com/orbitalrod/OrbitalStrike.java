package com.orbitalrod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Random;

/**
 * Builds a strike as a queue of /summon commands and drains it a few per tick,
 * so a big strike doesn't flood the connection in a single tick.
 */
public final class OrbitalStrike {
    private static final ArrayDeque<String> QUEUE = new ArrayDeque<>();
    private static final Random RNG = new Random();

    private OrbitalStrike() {}

    public static boolean isRunning() {
        return !QUEUE.isEmpty();
    }

    public static int remaining() {
        return QUEUE.size();
    }

    public static void clear() {
        QUEUE.clear();
    }

    public static void start(Vec3 target) {
        OrbitalConfig c = OrbitalConfig.get();
        // Each TNT is fused to go off right as it lands. Because the queue spawns them over
        // several ticks, they land (and detonate) in a rolling cascade, Wemmbu style.
        int fuse = fallTicks(c.skyHeight) + 1;
        for (int i = 0; i < c.tntCount; i++) {
            double angle = RNG.nextDouble() * Math.PI * 2.0;
            double r = c.spreadRadius * Math.sqrt(RNG.nextDouble());
            double x = target.x + Math.cos(angle) * r;
            double z = target.z + Math.sin(angle) * r;
            double y = target.y + c.skyHeight;
            QUEUE.add(String.format(Locale.ROOT,
                    "summon minecraft:tnt %.2f %.2f %.2f {fuse:%d,explosion_power:%.1ff}",
                    x, y, z, fuse, c.explosionPower));
        }
    }

    public static void tick(Minecraft mc) {
        if (QUEUE.isEmpty()) return;
        LocalPlayer player = mc.player;
        if (player == null) {
            QUEUE.clear();
            return;
        }
        int budget = OrbitalConfig.get().commandsPerTick;
        for (int n = 0; n < budget && !QUEUE.isEmpty(); n++) {
            player.connection.sendCommand(QUEUE.poll());
        }
    }

    /** Ticks a TNT entity takes to fall {@code height} blocks (gravity 0.04, drag 0.98). */
    static int fallTicks(double height) {
        double v = 0.0, d = 0.0;
        int t = 0;
        while (d < height && t < 5000) {
            v -= 0.04;
            d += -v;
            v *= 0.98;
            t++;
        }
        return t;
    }
}
