package br.com.mobileboost.client;

import net.minecraft.client.Minecraft;

/** Lightweight sampler. It deliberately avoids per-frame allocations and expensive scans. */
public final class PerformanceMonitor {
    private int fps;
    private int averageFps;
    private int lowFps;
    private int memoryPercent;
    private long lastSample;
    private long fpsTotal;
    private int sampleCount;
    private int windowMinimum = Integer.MAX_VALUE;
    private int consecutiveLowSamples;
    private int consecutiveHighSamples;

    public void tick(Minecraft client) {
        long now = System.currentTimeMillis();
        if (now - lastSample < 1000) return;
        lastSample = now;
        fps = Math.max(0, client.getFps());
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = Math.max(1, runtime.maxMemory());
        memoryPercent = (int) Math.min(100, (used * 100L) / max);
        if (fps > 0) {
            fpsTotal += fps;
            windowMinimum = Math.min(windowMinimum, fps);
            sampleCount++;
        }
        if (sampleCount >= 10) {
            averageFps = (int) (fpsTotal / sampleCount);
            lowFps = windowMinimum == Integer.MAX_VALUE ? 0 : windowMinimum;
            fpsTotal = 0;
            sampleCount = 0;
            windowMinimum = Integer.MAX_VALUE;
        }
        if (fps > 0 && fps < 28) { consecutiveLowSamples++; consecutiveHighSamples = 0; }
        else if (fps >= 48) { consecutiveHighSamples++; consecutiveLowSamples = 0; }
        else { consecutiveLowSamples = 0; consecutiveHighSamples = 0; }
    }

    public int getFps() { return fps; }
    public int getAverageFps() { return averageFps; }
    public int getLowFps() { return lowFps; }
    public int getMemoryPercent() { return memoryPercent; }
    public boolean isSustainedLow() { return consecutiveLowSamples >= 3; }
    public boolean isSustainedHigh() { return consecutiveHighSamples >= 8; }
}
