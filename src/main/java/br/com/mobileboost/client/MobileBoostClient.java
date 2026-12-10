package br.com.mobileboost.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class MobileBoostClient implements ClientModInitializer {
    private static final MobileBoostConfig CONFIG = MobileBoostConfig.load();
    private static final PerformanceMonitor MONITOR = new PerformanceMonitor();
    private static final DeviceProfile PROFILE = DeviceProfile.detect();
    private static final AutoOptimizer OPTIMIZER = new AutoOptimizer();
    private static KeyMapping openMenuKey;
    private static KeyMapping toggleAutoKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("mobileboost", "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.mobileboost.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
        toggleAutoKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.mobileboost.toggle_auto", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        // Add a native entry point to Minecraft's Video Settings screen.
        // The simple-name check avoids linking against a screen class that may be
        // renamed by mappings while keeping this integration isolated and optional.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!screen.getClass().getSimpleName().equals("VideoSettingsScreen")) return;
            int buttonWidth = Math.min(132, Math.max(104, scaledWidth - 16));
            int buttonX = Math.max(4, scaledWidth - buttonWidth - 8);
            int buttonY = 8;
            Button entry = Button.builder(Component.literal("MobileBoost"), button ->
                    client.setScreen(new MobileBoostScreen(screen, CONFIG, PROFILE, OPTIMIZER)))
                    .bounds(buttonX, buttonY, buttonWidth, 20)
                    .build();
            Screens.getButtons(screen).add(entry);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("mobileboost").executes(context -> {
                    Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(new MobileBoostScreen(
                            Minecraft.getInstance().screen, CONFIG, PROFILE, OPTIMIZER)));
                    return 1;
                })
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MONITOR.tick(client);
            while (openMenuKey.consumeClick()) client.setScreen(new MobileBoostScreen(client.screen, CONFIG, PROFILE, OPTIMIZER));
            while (toggleAutoKey.consumeClick()) toggleAuto(client);
            if (CONFIG.autoMode && client.player != null) {
                if (!OPTIMIZER.isActive(CONFIG)) OPTIMIZER.applyPreset(client, CONFIG, PROFILE);
                OPTIMIZER.adapt(client, MONITOR, PROFILE);
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("mobileboost", "compact_status"), (graphics, deltaTracker) -> {
            Minecraft client = Minecraft.getInstance();
            if (!CONFIG.showHud || client.player == null || client.options.hideGui) return;
            int x = 6, y = 6, width = 112, height = 31;
            graphics.fill(x, y, x + width, y + height, 0xB5100D1C);
            graphics.fill(x, y, x + 2, y + height, 0xFFB45CFF);
            graphics.drawString(client.font, "MOBILEBOOST", x + 7, y + 4, 0xFFB45CFF, false);
            graphics.drawString(client.font, "FPS " + MONITOR.getFps(), x + 7, y + 17, 0xFFF4F0FF, false);
            graphics.drawString(client.font, "AUTO " + (CONFIG.autoMode ? "ON" : "OFF"), x + 61, y + 17, 0xFFB9AFC8, false);
        });
    }

    private static void toggleAuto(Minecraft client) {
        CONFIG.autoMode = !CONFIG.autoMode;
        if (CONFIG.autoMode) OPTIMIZER.applyPreset(client, CONFIG, PROFILE);
        else OPTIMIZER.restore(client, CONFIG);
        CONFIG.save();
        if (client.player != null) client.player.displayClientMessage(Component.literal(
                "[MobileBoost] Automático " + (CONFIG.autoMode ? "ativado" : "desativado")), true);
    }
}
