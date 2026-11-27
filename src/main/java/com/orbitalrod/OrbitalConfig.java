package com.orbitalrod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class OrbitalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("orbital_rod.json");
    private static OrbitalConfig instance = new OrbitalConfig();

    /** Explosion power of every TNT (vanilla TNT is 4). */
    public float explosionPower = 8.0f;
    /** How many TNT entities each strike summons. */
    public int tntCount = 100;
    /** Outer radius (blocks) of the strike. 0 = a single column. */
    public int spreadRadius = 24;
    /** Approximate gap between rings (blocks) in ring pattern. */
    public int ringSpacing = 4;
    /** true = Wemmbu-style concentric rings, false = random scatter over a disc. */
    public boolean ringPattern = true;
    /** How far above the target the TNT is dropped from. */
    public int skyHeight = 120;
    /** Summon commands sent per client tick. */
    public int commandsPerTick = 10;
    public int cooldownSeconds = 3;
    /** Max distance of the right-click target ray. */
    public int maxRange = 256;
    /** false = right-click strikes where you aim, true = strike where the bobber lands. */
    public boolean bobberMode = false;

    public static OrbitalConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                OrbitalConfig loaded = GSON.fromJson(Files.readString(PATH), OrbitalConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception e) {
            System.err.println("[orbital_rod] Failed to read config, using defaults: " + e);
        }
        instance.clamp();
        instance.save();
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[orbital_rod] Failed to save config: " + e);
        }
    }

    /** The menu sliders stop lower than these limits; the file may go higher. */
    public void clamp() {
        explosionPower = Math.max(0.5f, Math.min(127.0f, explosionPower));
        tntCount = Math.max(1, Math.min(20000, tntCount));
        spreadRadius = Math.max(0, Math.min(128, spreadRadius));
        ringSpacing = Math.max(1, Math.min(32, ringSpacing));
        skyHeight = Math.max(10, Math.min(400, skyHeight));
        commandsPerTick = Math.max(1, Math.min(100, commandsPerTick));
        cooldownSeconds = Math.max(0, Math.min(600, cooldownSeconds));
        maxRange = Math.max(8, Math.min(1024, maxRange));
    }

    public void resetToDefaults() {
        OrbitalConfig d = new OrbitalConfig();
        explosionPower = d.explosionPower;
        tntCount = d.tntCount;
        spreadRadius = d.spreadRadius;
        ringSpacing = d.ringSpacing;
        ringPattern = d.ringPattern;
        skyHeight = d.skyHeight;
        commandsPerTick = d.commandsPerTick;
        cooldownSeconds = d.cooldownSeconds;
        maxRange = d.maxRange;
        bobberMode = d.bobberMode;
    }
}
