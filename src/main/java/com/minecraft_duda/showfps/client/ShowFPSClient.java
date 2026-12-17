package com.minecraft_duda.showfps.client;

import com.minecraft_duda.showfps.ShowFPS;
import com.minecraft_duda.showfps.client.config.ShowFPSConfig;
import com.minecraft_duda.showfps.client.key.ShowFPSKeyBinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ShowFPSClient implements ClientModInitializer {
    private static ShowFPSClient instance;
    private ShowFPSConfig config;

    @Override
    public void onInitializeClient() {
        instance = this;
        config = ShowFPSConfig.load();
        ShowFPSKeyBinds.register();

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ShowFPS.MOD_ID, "fps_counter"),
                this::renderFpsHud
        );
    }

    private void renderFpsHud(GuiGraphicsExtractor graphics) {
        if (!config.enabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.getDebugOverlay().showDebugScreen()) return;

        int fps = client.getFps();
        String fpsText = fps + " FPS";

        int color = 0xFFFFFFFF;
        if (config.colorByFps) {
            if (fps < 60) color = 0xFFFF5555;
            else if (fps <= 120) color = 0xFF55FF55;
            else color = 0xFF5555FF;
        }

        Font font = client.font;
        int textWidth = font.width(fpsText);
        int textHeight = font.lineHeight;

        int x = Math.max(0, config.posX);
        int y = Math.max(0, config.posY);
        float scale = (float) Math.max(0.25, config.scale);

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);

        if (config.showBackground) {
            graphics.fill(-2, -2, textWidth + 2, textHeight + 2, 0x80000000);
        }

        graphics.text(font, Component.literal(fpsText), 0, 0, color, true);

        pose.popMatrix();
    }

    public static ShowFPSClient getInstance() { return instance; }
    public ShowFPSConfig getConfig() { return config; }
    public void saveConfig() { config.save(); }
}
