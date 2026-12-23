package com.whivisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class WhiVisualsClient implements ClientModInitializer {

    private static KeyBinding openGuiKey;
    private float animatedTargetHp = 0f;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.whivisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "WhiVisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new WhiGuiScreen());
            }
            if (WhiConfig.fpsBoost && client.options != null) {
                client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                client.options.getBobView().setValue(false);
                client.options.getParticles().setValue(ParticlesMode.DECREASED);
                client.options.getEntityShadows().setValue(false);
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int accent = WhiConfig.getAccentColor();
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        if (WhiConfig.watermark) {
            int fps = client.getCurrentFps();
            String text = String.format("WhiVisuals | %d FPS | %d, %d, %d",
                    fps, (int) client.player.getX(), (int) client.player.getY(), (int) client.player.getZ());
            int w = client.textRenderer.getWidth(text) + 12;
            context.fill(8, 8, 8 + w, 26, 0xB50E0E16);
            context.fill(8, 8, 8 + w, 10, accent);
            context.drawTextWithShadow(client.textRenderer, text, 14, 14, 0xFFFFFFFF);
        }

        if (WhiConfig.keystrokes) {
            int kx = 8;
            int ky = 34;
            int size = 20;
            int gap = 2;

            drawKey(context, client, "W", kx + size + gap, ky, size, size, client.options.forwardKey.isPressed(), accent);
            drawKey(context, client, "A", kx, ky + size + gap, size, size, client.options.leftKey.isPressed(), accent);
            drawKey(context, client, "S", kx + size + gap, ky + size + gap, size, size, client.options.backKey.isPressed(), accent);
            drawKey(context, client, "D", kx + (size + gap) * 2, ky + size + gap, size, size, client.options.rightKey.isPressed(), accent);
            drawKey(context, client, "SPACE", kx, ky + (size + gap) * 2, size * 3 + gap * 2, 16, client.options.jumpKey.isPressed(), accent);
        }

        if (WhiConfig.armorHud) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ax = screenW / 2 + 98;
            int ay = screenH - 20;
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = client.player.getEquippedStack(slots[i]);
                if (!stack.isEmpty()) {
                    context.drawItem(stack, ax + i * 18, ay);
                    context.drawStackOverlay(client.textRenderer, stack, ax + i * 18, ay);
                }
            }
        }

        if (WhiConfig.targetHud) {
            HitResult hit = client.crosshairTarget;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY && ((EntityHitResult) hit).getEntity() instanceof LivingEntity target) {
                int tw = 140;
                int th = 34;
                int tx = (screenW - tw) / 2;
                int ty = (screenH / 2) + 28;

                float hp = target.getHealth();
                float maxHp = Math.max(1f, target.getMaxHealth());
                float targetRatio = Math.max(0f, Math.min(1f, hp / maxHp));
                animatedTargetHp += (targetRatio - animatedTargetHp) * 0.15f;

                context.fill(tx, ty, tx + tw, ty + th, 0xBC0E0E16);
                context.fill(tx, ty, tx + tw, ty + 2, accent);

                String name = target.getName().getString();
                String hpStr = String.format("%.1f ❤", hp);
                context.drawTextWithShadow(client.textRenderer, name, tx + 6, ty + 6, 0xFFFFFFFF);
                context.drawTextWithShadow(client.textRenderer, hpStr, tx + tw - client.textRenderer.getWidth(hpStr) - 6, ty + 6, accent);

                int barX = tx + 6;
                int barY = ty + 21;
                int barW = tw - 12;
                context.fill(barX, barY, barX + barW, barY + 6, 0xFF22222E);
                context.fill(barX, barY, barX + (int) (barW * animatedTargetHp), barY + 6, accent);
            } else {
                animatedTargetHp = 0f;
            }
        }
    }

    private void drawKey(DrawContext context, MinecraftClient client, String label, int x, int y, int w, int h, boolean pressed, int accent) {
        int bg = pressed ? (accent & 0x00FFFFFF) | 0xAA000000 : 0x950E0E16;
        int textColor = pressed ? 0xFF000000 : 0xFFFFFFFF;
        context.fill(x, y, x + w, y + h, bg);
        if (!pressed) {
            context.fill(x, y, x + w, y + 1, accent);
        }
        int textX = x + (w - client.textRenderer.getWidth(label)) / 2;
        int textY = y + (h - 8) / 2;
        context.drawTextWithShadow(client.textRenderer, label, textX, textY, textColor);
    }
}
