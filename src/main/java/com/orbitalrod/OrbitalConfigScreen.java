package com.orbitalrod;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.DoubleConsumer;

public class OrbitalConfigScreen extends Screen {
    private final Screen parent;

    public OrbitalConfigScreen(Screen parent) {
        super(Component.literal("Orbital Strike Rod"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OrbitalConfig c = OrbitalConfig.get();
        int colW = 150, gap = 10, h = 20, step = 24;
        int left = this.width / 2 - colW - gap / 2;
        int right = this.width / 2 + gap / 2;
        int y = 38;

        addRenderableWidget(new StringWidget(0, 14, this.width, 9, this.title, this.font).alignCenter());

        addRenderableWidget(new ValueSlider(left, y, colW, h, "Explosion size", 1, 100, 0.5, c.explosionPower,
                v -> c.explosionPower = (float) v));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "TNT amount", 1, 2000, 1, c.tntCount,
                v -> c.tntCount = (int) Math.round(v)));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "Spread radius", 0, 30, 1, c.spreadRadius,
                v -> c.spreadRadius = (int) Math.round(v)));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "Drop height", 20, 300, 1, c.skyHeight,
                v -> c.skyHeight = (int) Math.round(v)));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "TNT per tick", 1, 50, 1, c.commandsPerTick,
                v -> c.commandsPerTick = (int) Math.round(v)));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "Cooldown (s)", 0, 60, 1, c.cooldownSeconds,
                v -> c.cooldownSeconds = (int) Math.round(v)));
        addRenderableWidget(new ValueSlider(left, y += step, colW, h, "Target range", 16, 512, 1, c.maxRange,
                v -> c.maxRange = (int) Math.round(v)));

        int ry = 38;
        addRenderableWidget(Button.builder(modeText(c), b -> {
            c.bobberMode = !c.bobberMode;
            b.setMessage(modeText(c));
        }).bounds(right, ry, colW, h).build());

        addRenderableWidget(Button.builder(Component.literal("Give Orbital Strike Rod"),
                b -> OrbitalRodClient.giveRod()).bounds(right, ry += step, colW, h).build());

        addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), b -> {
            c.resetToDefaults();
            rebuildWidgets();
        }).bounds(right, ry += step, colW, h).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(right, 38 + step * 6, colW, h).build());

        addRenderableWidget(new StringWidget(0, this.height - 16, this.width, 9,
                Component.literal("Needs cheats / OP: uses /give and /summon"), this.font).alignCenter());
    }

    private static Component modeText(OrbitalConfig c) {
        return Component.literal(c.bobberMode ? "Trigger: bobber landing" : "Trigger: right-click aim");
    }

    @Override
    public void onClose() {
        OrbitalConfig.get().clamp();
        OrbitalConfig.get().save();
        this.minecraft.setScreen(parent);
    }

    private static final class ValueSlider extends AbstractSliderButton {
        private final String label;
        private final double min, max, step;
        private final DoubleConsumer setter;

        ValueSlider(int x, int y, int w, int h, String label, double min, double max, double step,
                    double current, DoubleConsumer setter) {
            super(x, y, w, h, Component.empty(), (Math.max(min, Math.min(max, current)) - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.setter = setter;
            updateMessage();
        }

        private double real() {
            double r = min + this.value * (max - min);
            r = Math.round(r / step) * step;
            return Math.max(min, Math.min(max, r));
        }

        @Override
        protected void updateMessage() {
            if (label == null) return;
            double r = real();
            String t = step < 1 ? String.format(Locale.ROOT, "%.1f", r) : String.valueOf((int) Math.round(r));
            setMessage(Component.literal(label + ": " + t));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
