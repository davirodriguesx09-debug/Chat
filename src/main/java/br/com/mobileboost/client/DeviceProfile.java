package br.com.mobileboost.client;

/** Conservative capability estimate based on JVM-visible resources, not guessed phone models. */
public record DeviceProfile(Tier tier, int processors, long maxHeapMb, String architecture) {
    public enum Tier { LOW, BALANCED, HIGH }

    public static DeviceProfile detect() {
        Runtime runtime = Runtime.getRuntime();
        int processors = Math.max(1, runtime.availableProcessors());
        long heapMb = Math.max(256, runtime.maxMemory() / (1024L * 1024L));
        String arch = System.getProperty("os.arch", "unknown");
        Tier tier;
        if (heapMb < 2500 || processors <= 4) tier = Tier.LOW;
        else if (heapMb < 5000 || processors <= 6) tier = Tier.BALANCED;
        else tier = Tier.HIGH;
        return new DeviceProfile(tier, processors, heapMb, arch);
    }

    public int recommendedRenderDistance() {
        return switch (tier) { case LOW -> 5; case BALANCED -> 7; case HIGH -> 9; };
    }
    public int recommendedSimulationDistance() {
        return switch (tier) { case LOW -> 4; case BALANCED -> 5; case HIGH -> 6; };
    }
}
