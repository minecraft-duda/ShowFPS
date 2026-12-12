package com.minecraft_duda.showfps.client.gui;

import com.minecraft_duda.showfps.client.ShowFPSClient;
import com.minecraft_duda.showfps.client.config.ShowFPSConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.DoubleFunction;

public class ShowFPSConfigScreen extends Screen {
    private static final double MIN_SCALE = 0.5;
    private static final double MAX_SCALE = 3.0;

    private final Screen parent;
    private final ShowFPSConfig config;

    public ShowFPSConfigScreen(Screen parent) {
        super(Component.translatable("screen.showfps.config"));
        this.parent = parent;
        this.config = ShowFPSClient.getInstance().getConfig();
    }

    @Override
    protected void init() {
        int buttonWidth = 150;
        int buttonHeight = 20;
        int centerX = this.width / 2;
        int y = 40; // 留出标题空间

        // 标题
        this.addRenderableWidget(new StringWidget(
                centerX - 50, 20, 100, 10,
                this.title,
                this.font
        ));

        y += 10; // 和标题隔开

        this.addRenderableWidget(
                CycleButton.onOffBuilder(config.enabled)
                        .create(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                                Component.translatable("option.showfps.enabled"),
                                (button, value) -> config.enabled = value)
        );
        y += 25;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showBackground)
                        .create(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                                Component.translatable("option.showfps.background"),
                                (button, value) -> config.showBackground = value)
        );
        y += 25;

        this.addRenderableWidget(
                CycleButton.onOffBuilder(config.colorByFps)
                        .create(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                                Component.translatable("option.showfps.color_by_fps"),
                                (button, value) -> config.colorByFps = value)
        );
        y += 25;

        this.addRenderableWidget(
                new SliderWidget(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                        Component.translatable("option.showfps.pos_x"),
                        0, this.width, config.posX,
                        value -> config.posX = (int) Math.round(value),
                        v -> String.valueOf((int) Math.round(v)))
        );
        y += 25;

        this.addRenderableWidget(
                new SliderWidget(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                        Component.translatable("option.showfps.pos_y"),
                        0, this.height, config.posY,
                        value -> config.posY = (int) Math.round(value),
                        v -> String.valueOf((int) Math.round(v)))
        );
        y += 25;

        this.addRenderableWidget(
                new SliderWidget(centerX - buttonWidth / 2, y, buttonWidth, buttonHeight,
                        Component.translatable("option.showfps.scale"),
                        MIN_SCALE, MAX_SCALE, config.scale,
                        value -> config.scale = value,
                        v -> String.format("%.1fx", v))
        );
        y += 35;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            saveAndClose();
        }).bounds(centerX - 100, y, 200, 20).build());
    }

    private void saveAndClose() {
        ShowFPSClient.getInstance().saveConfig();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(parent);
        }
    }

    private class SliderWidget extends AbstractSliderButton {
        private final Component label;
        private final double min;
        private final double max;
        private final Consumer<Double> onApply;
        private final DoubleFunction<String> formatter;

        private SliderWidget(int x, int y, int width, int height, Component label,
                             double min, double max, double current,
                             Consumer<Double> onApply, DoubleFunction<String> formatter) {
            super(x, y, width, height, Component.empty(), Math.clamp((current - min) / (max - min), 0.0, 1.0));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onApply = onApply;
            this.formatter = formatter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(label.getString() + ": " + formatter.apply(min + this.value * (max - min))));
        }

        @Override
        protected void applyValue() {
            onApply.accept(min + this.value * (max - min));
        }
    }

    // 不需要覆盖 render，一切交给父类
}