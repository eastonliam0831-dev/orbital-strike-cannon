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
        // Each TNT is fused to go off right as it lands.
        int fuse = fallTicks(c.skyHeight) + 1;
        double y = target.y + c.skyHeight;

        if (!c.ringPattern || c.spreadRadius <= 0) {
            // Random scatter over a disc (radius 0 = a single column).
            for (int i = 0; i < c.tntCount; i++) {
                double angle = RNG.nextDouble() * Math.PI * 2.0;
                double r = c.spreadRadius * Math.sqrt(RNG.nextDouble());
                add(target.x + Math.cos(angle) * r, y, target.z + Math.sin(angle) * r, fuse, c);
            }
            return;
        }

        // Concentric rings, all spawned in one tick at one height so they fall together as flat rings.
        // TNT is shared between rings in proportion to circumference, so spacing along every ring is even.
        int rings = Math.max(1, c.spreadRadius / Math.max(1, c.ringSpacing));
        double spacing = c.spreadRadius / (double) rings;
        double totalWeight = rings * (rings + 1) / 2.0;
        double cumulative = 0.0;
        int placed = 0;
        for (int k = 1; k <= rings; k++) {
            cumulative += k;
            int upTo = (int) Math.round(c.tntCount * cumulative / totalWeight);
            int n = upTo - placed;
            placed = upTo;
            if (n <= 0) continue;
            double r = k * spacing;
            double offset = k * 0.35; // slight twist per ring so rings don't line up in spokes
            for (int i = 0; i < n; i++) {
                double angle = offset + Math.PI * 2.0 * i / n;
                add(target.x + Math.cos(angle) * r, y, target.z + Math.sin(angle) * r, fuse, c);
            }
        }
    }

    private static void add(double x, double y, double z, int fuse, OrbitalConfig c) {
        QUEUE.add(String.format(Locale.ROOT,
                "summon minecraft:tnt %.2f %.2f %.2f {fuse:%d,explosion_power:%.1ff}",
                x, y, z, fuse, c.explosionPower));
    }

    public static void tick(Minecraft mc) {
        if (QUEUE.isEmpty()) return;
        LocalPlayer player = mc.player;
        if (player == null) {
            QUEUE.clear();
            return;
        }
        OrbitalConfig c = OrbitalConfig.get();
        // Ring pattern: send everything in the same tick so every ring is spawned at the same moment
        // and falls together at the same height. Scatter still honours "TNT per tick".
        boolean rings = c.ringPattern && c.spreadRadius > 0;
        int budget = rings ? Integer.MAX_VALUE : c.commandsPerTick;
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
