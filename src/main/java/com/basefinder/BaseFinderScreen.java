package com.basefinder;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BaseFinderScreen extends Screen {
    private final Screen parent;
    public BaseFinderScreen(Screen parent) {
        super(Text.literal("BaseFinder Config"));
        this.parent = parent;
    }
    @Override
    protected void init() {
        int cx = this.width / 2;
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Scan: " + (BaseFinderClient.scanning ? "ON" : "OFF")),
            b -> { BaseFinderClient.scanning = !BaseFinderClient.scanning; b.setMessage(Text.literal("Scan: " + (BaseFinderClient.scanning ? "ON" : "OFF"))); }
        ).dimensions(cx - 100, 60, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Radius: " + BaseFinderClient.scanRadius),
            b -> { BaseFinderClient.scanRadius = BaseFinderClient.scanRadius >= 16 ? 2 : BaseFinderClient.scanRadius + 2; b.setMessage(Text.literal("Radius: " + BaseFinderClient.scanRadius)); }
        ).dimensions(cx - 100, 90, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Close"),
            b -> this.client.setScreen(parent)
        ).dimensions(cx - 100, 130, 200, 20).build());
    }
    @Override
    public void render(DrawContext ctx, int mx, int my, float pt) {
        this.renderBackground(ctx, mx, my, pt);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(ctx, mx, my, pt);
    }
}
