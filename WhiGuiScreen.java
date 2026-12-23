package com.whivisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WhiGuiScreen extends Screen {

    public WhiGuiScreen() {
        super(Text.literal("WhiVisuals Menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 75;
        int btnW = 180;
        int btnH = 20;
        int gap = 24;

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Watermark HUD", WhiConfig.watermark), btn -> {
            WhiConfig.watermark = !WhiConfig.watermark;
            btn.setMessage(getToggleText("Watermark HUD", WhiConfig.watermark));
        }).dimensions(centerX - btnW / 2, startY, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Target HUD", WhiConfig.targetHud), btn -> {
            WhiConfig.targetHud = !WhiConfig.targetHud;
            btn.setMessage(getToggleText("Target HUD", WhiConfig.targetHud));
        }).dimensions(centerX - btnW / 2, startY + gap, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Keystrokes (WASD)", WhiConfig.keystrokes), btn -> {
            WhiConfig.keystrokes = !WhiConfig.keystrokes;
            btn.setMessage(getToggleText("Keystrokes (WASD)", WhiConfig.keystrokes));
        }).dimensions(centerX - btnW / 2, startY + gap * 2, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Armor Status", WhiConfig.armorHud), btn -> {
            WhiConfig.armorHud = !WhiConfig.armorHud;
            btn.setMessage(getToggleText("Armor Status", WhiConfig.armorHud));
        }).dimensions(centerX - btnW / 2, startY + gap * 3, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("FPS Boost Engine", WhiConfig.fpsBoost), btn -> {
            WhiConfig.fpsBoost = !WhiConfig.fpsBoost;
            btn.setMessage(getToggleText("FPS Boost Engine", WhiConfig.fpsBoost));
        }).dimensions(centerX - btnW / 2, startY + gap * 4, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Тема: " + WhiConfig.getThemeName()), btn -> {
            WhiConfig.themeIndex = (WhiConfig.themeIndex + 1) % 4;
            btn.setMessage(Text.literal("Тема: " + WhiConfig.getThemeName()));
        }).dimensions(centerX - btnW / 2, startY + gap * 5, btnW, btnH).build());
    }

    private Text getToggleText(String name, boolean state) {
        return Text.literal(name + ": " + (state ? "§aВКЛ" : "§cВЫКЛ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int centerX = this.width / 2;
        int startY = this.height / 2 - 105;

        context.fill(centerX - 105, startY, centerX + 105, startY + 185, 0xCC0D0D14);
        context.fill(centerX - 105, startY, centerX + 105, startY + 3, WhiConfig.getAccentColor());
        context.drawCenteredTextWithShadow(this.textRenderer, "§lWhiVisuals 1.21.11", centerX, startY + 10, WhiConfig.getAccentColor());

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
