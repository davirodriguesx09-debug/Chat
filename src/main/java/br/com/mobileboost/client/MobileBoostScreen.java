package br.com.mobileboost.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Compact touch-friendly settings screen; every control is a normal Minecraft button. */
public final class MobileBoostScreen extends Screen {
    private final Screen parent;
    private final MobileBoostConfig config;
    private final DeviceProfile profile;
    private final AutoOptimizer optimizer;

    public MobileBoostScreen(Screen parent, MobileBoostConfig config, DeviceProfile profile, AutoOptimizer optimizer) {
        super(Component.literal("MobileBoost"));
        this.parent = parent;
        this.config = config;
        this.profile = profile;
        this.optimizer = optimizer;
    }

    @Override
    protected void init() {
        int w = 190;
        int x = (this.width - w) / 2;
        int y = Math.max(34, this.height / 2 - 68);
        addRenderableWidget(Button.builder(Component.literal("Automático: " + (config.autoMode ? "ON" : "OFF")), button -> {
            config.autoMode = !config.autoMode;
            if (config.autoMode) optimizer.applyPreset(Minecraft.getInstance(), config, profile);
            else optimizer.restore(Minecraft.getInstance(), config);
            config.save();
            button.setMessage(Component.literal("Automático: " + (config.autoMode ? "ON" : "OFF")));
        }).bounds(x, y, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Perfil: " + presetName()), button -> {
            config.preset = switch (config.preset) {
                case ECO -> MobileBoostConfig.Preset.BALANCED;
                case BALANCED -> MobileBoostConfig.Preset.QUALITY;
                case QUALITY -> MobileBoostConfig.Preset.ECO;
            };
            if (config.autoMode) optimizer.applyPreset(Minecraft.getInstance(), config, profile);
            config.save();
            button.setMessage(Component.literal("Perfil: " + presetName()));
        }).bounds(x, y + 25, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("HUD: " + (config.showHud ? "ON" : "OFF")), button -> {
            config.showHud = !config.showHud;
            config.save();
            button.setMessage(Component.literal("HUD: " + (config.showHud ? "ON" : "OFF")));
        }).bounds(x, y + 50, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Aplicar perfil agora"), button -> {
            optimizer.applyPreset(Minecraft.getInstance(), config, profile);
            config.autoMode = true;
            config.save();
        }).bounds(x, y + 75, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Voltar"), button -> onClose())
                .bounds(x, y + 100, w, 20).build());
    }

    private String presetName() {
        return switch (config.preset) { case ECO -> "Eco"; case BALANCED -> "Equilibrado"; case QUALITY -> "Qualidade"; };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int x = this.width / 2;
        int y = Math.max(18, this.height / 2 - 105);
        graphics.drawCenteredString(font, "MOBILEBOOST", x, y, 0xFFB45CFF);
        graphics.drawCenteredString(font, "Perfil detectado: " + profile.tier().name(), x, y + 12, 0xFFE8E0F5);
        graphics.drawCenteredString(font, "Heap Java: " + profile.maxHeapMb() + " MB", x, y + 23, 0xFFB9AFC8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(parent); }
}
