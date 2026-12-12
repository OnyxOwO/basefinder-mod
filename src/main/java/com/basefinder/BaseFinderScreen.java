package com.basefinder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class BaseFinderScreen extends Screen {
    private final Screen parent;
    public BaseFinderScreen(Screen parent) {
        super(Component.literal("BaseFinder Config"));
        this.parent = parent;
    }
    @Override
    protected void init() {
        int cx = this.width / 2;
        this.addRenderableWidget(Button.builder(
            Component.literal("Scan: " + (BaseFinderClient.scanning ? "ON" : "OFF")),
            b -> { BaseFinderClient.scanning = !BaseFinderClient.scanning; b.setMessage(Component.literal("Scan: " + (BaseFinderClient.scanning ? "ON" : "OFF"))); }
        ).bounds(cx - 100, 60, 200, 20).build());
        this.addRenderableWidget(Button.builder(
            Component.literal("Radius: " + BaseFinderClient.scanRadius),
            b -> { BaseFinderClient.scanRadius = BaseFinderClient.scanRadius >= 16 ? 2 : BaseFinderClient.scanRadius + 2; b.setMessage(Component.literal("Radius: " + BaseFinderClient.scanRadius)); }
        ).bounds(cx - 100, 90, 200, 20).build());
        this.addRenderableWidget(Button.builder(
            Component.literal("Close"),
            b -> this.minecraft.setScreen(parent)
        ).bounds(cx - 100, 130, 200, 20).build());
    }
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g, mx, my, pt);
        g.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(g, mx, my, pt);
    }
}
