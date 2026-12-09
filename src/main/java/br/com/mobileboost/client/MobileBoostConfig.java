package br.com.mobileboost.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Persistent, dependency-free settings. A damaged config falls back to safe defaults. */
public final class MobileBoostConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mobileboost.json");
    private static final Pattern HUD = Pattern.compile("\\\"showHud\\\"\\s*:\\s*(true|false)");
    private static final Pattern AUTO = Pattern.compile("\\\"autoMode\\\"\\s*:\\s*(true|false)");
    private static final Pattern PRESET = Pattern.compile("\\\"preset\\\"\\s*:\\s*\\\"(ECO|BALANCED|QUALITY)\\\"");
    private static final Pattern BASELINE = Pattern.compile("\\\"baselineCaptured\\\"\\s*:\\s*(true|false)");
    private static final Pattern RENDER = Pattern.compile("\\\"originalRenderDistance\\\"\\s*:\\s*(\\d+)");
    private static final Pattern SIMULATION = Pattern.compile("\\\"originalSimulationDistance\\\"\\s*:\\s*(\\d+)");
    private static final Pattern ENTITY = Pattern.compile("\\\"originalEntityDistance\\\"\\s*:\\s*([0-9.]+)");
    private static final Pattern PARTICLES = Pattern.compile("\\\"originalParticles\\\"\\s*:\\s*\\\"(ALL|DECREASED|MINIMAL)\\\"");
    private static final Pattern CLOUDS = Pattern.compile("\\\"originalClouds\\\"\\s*:\\s*\\\"(OFF|FAST|FANCY)\\\"");
    private static final Pattern SHADOWS = Pattern.compile("\\\"originalEntityShadows\\\"\\s*:\\s*(true|false)");

    public boolean showHud = true;
    public boolean autoMode = true;
    public Preset preset = Preset.BALANCED;
    public boolean baselineCaptured = false;
    public int originalRenderDistance = 8;
    public int originalSimulationDistance = 8;
    public double originalEntityDistance = 1.0;
    public String originalParticles = "ALL";
    public String originalClouds = "FANCY";
    public boolean originalEntityShadows = true;

    public enum Preset { ECO, BALANCED, QUALITY }

    public static MobileBoostConfig load() {
        MobileBoostConfig config = new MobileBoostConfig();
        if (!Files.exists(FILE)) { config.save(); return config; }
        try {
            String json = Files.readString(FILE, StandardCharsets.UTF_8);
            config.showHud = readBoolean(HUD, json, true);
            config.autoMode = readBoolean(AUTO, json, true);
            Matcher matcher = PRESET.matcher(json);
            if (matcher.find()) config.preset = Preset.valueOf(matcher.group(1));
            config.baselineCaptured = readBoolean(BASELINE, json, false);
            config.originalRenderDistance = readInt(RENDER, json, 8);
            config.originalSimulationDistance = readInt(SIMULATION, json, 8);
            config.originalEntityDistance = readDouble(ENTITY, json, 1.0);
            config.originalParticles = readString(PARTICLES, json, "ALL");
            config.originalClouds = readString(CLOUDS, json, "FANCY");
            config.originalEntityShadows = readBoolean(SHADOWS, json, true);
        } catch (Exception ignored) { /* Keep defaults; never block game startup. */ }
        return config;
    }

    private static boolean readBoolean(Pattern pattern, String text, boolean fallback) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? Boolean.parseBoolean(matcher.group(1)) : fallback;
    }
    private static int readInt(Pattern pattern, String text, int fallback) {
        Matcher matcher = pattern.matcher(text);
        try { return matcher.find() ? Integer.parseInt(matcher.group(1)) : fallback; }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static double readDouble(Pattern pattern, String text, double fallback) {
        Matcher matcher = pattern.matcher(text);
        try { return matcher.find() ? Double.parseDouble(matcher.group(1)) : fallback; }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static String readString(Pattern pattern, String text, String fallback) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : fallback;
    }

    public void save() {
        String json = "{\n  \"showHud\": " + showHud + ",\n  \"autoMode\": " + autoMode
                + ",\n  \"preset\": \"" + preset.name() + "\","
                + "\n  \"baselineCaptured\": " + baselineCaptured
                + ",\n  \"originalRenderDistance\": " + originalRenderDistance
                + ",\n  \"originalSimulationDistance\": " + originalSimulationDistance
                + ",\n  \"originalEntityDistance\": " + originalEntityDistance
                + ",\n  \"originalParticles\": \"" + originalParticles + "\""
                + ",\n  \"originalClouds\": \"" + originalClouds + "\""
                + ",\n  \"originalEntityShadows\": " + originalEntityShadows + "\n}\n";
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, json, StandardCharsets.UTF_8);
        } catch (IOException ignored) { /* Config persistence must not crash Minecraft. */ }
    }
}
