package br.com.mobileboost.client;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;

/** Applies conservative vanilla settings and stores a persistent restore point. */
public final class AutoOptimizer {
    private long lastAdjustment;

    public boolean isActive(MobileBoostConfig config) {
        return config.baselineCaptured;
    }

    public void applyPreset(Minecraft client, MobileBoostConfig config, DeviceProfile profile) {
        captureBaseline(client, config);
        int render = switch (config.preset) {
            case ECO -> Math.min(5, profile.recommendedRenderDistance());
            case BALANCED -> profile.recommendedRenderDistance();
            case QUALITY -> Math.min(10, profile.recommendedRenderDistance() + 2);
        };
        int simulation = config.preset == MobileBoostConfig.Preset.ECO
                ? 5 : profile.recommendedSimulationDistance();
        client.options.renderDistance().set(clamp(render, 2, 16));
        client.options.simulationDistance().set(clamp(simulation, 5, 12));
        client.options.entityDistanceScaling().set(config.preset == MobileBoostConfig.Preset.ECO ? 0.5 : 0.75);
        client.options.particles().set(config.preset == MobileBoostConfig.Preset.QUALITY
                ? ParticleStatus.DECREASED : ParticleStatus.MINIMAL);
        client.options.cloudStatus().set(CloudStatus.OFF);
        client.options.entityShadows().set(false);
        lastAdjustment = System.currentTimeMillis();
        client.options.save();
    }

    public void adapt(Minecraft client, PerformanceMonitor monitor, DeviceProfile profile) {
        if (client.player == null) return;
        long now = System.currentTimeMillis();
        if (now - lastAdjustment < 10000) return;
        int current = client.options.renderDistance().get();
        int floor = Math.max(3, profile.recommendedRenderDistance() - 2);
        int ceiling = Math.min(12, profile.recommendedRenderDistance() + 1);
        if (monitor.isSustainedLow() && current > floor) {
            client.options.renderDistance().set(current - 1);
            lastAdjustment = now;
            client.options.save();
        } else if (monitor.isSustainedHigh() && current < ceiling) {
            client.options.renderDistance().set(current + 1);
            lastAdjustment = now;
            client.options.save();
        }
    }

    public void restore(Minecraft client, MobileBoostConfig config) {
        if (!config.baselineCaptured) return;
        client.options.renderDistance().set(clamp(config.originalRenderDistance, 2, 32));
        client.options.simulationDistance().set(clamp(config.originalSimulationDistance, 5, 32));
        client.options.entityDistanceScaling().set(Math.max(0.0, Math.min(1.0, config.originalEntityDistance)));
        try { client.options.particles().set(ParticleStatus.valueOf(config.originalParticles)); }
        catch (IllegalArgumentException ignored) { client.options.particles().set(ParticleStatus.ALL); }
        try { client.options.cloudStatus().set(CloudStatus.valueOf(config.originalClouds)); }
        catch (IllegalArgumentException ignored) { client.options.cloudStatus().set(CloudStatus.FANCY); }
        client.options.entityShadows().set(config.originalEntityShadows);
        config.baselineCaptured = false;
        config.save();
        client.options.save();
    }

    private void captureBaseline(Minecraft client, MobileBoostConfig config) {
        if (config.baselineCaptured) return;
        config.originalRenderDistance = client.options.renderDistance().get();
        config.originalSimulationDistance = client.options.simulationDistance().get();
        config.originalEntityDistance = client.options.entityDistanceScaling().get();
        config.originalParticles = client.options.particles().get().name();
        config.originalClouds = client.options.cloudStatus().get().name();
        config.originalEntityShadows = client.options.entityShadows().get();
        config.baselineCaptured = true;
        config.save();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
