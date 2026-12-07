package com.madness.client;

import com.madness.effect.ModEffects;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.MathHelper;

public class MadnessHudOverlay implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        StatusEffectInstance insanity = client.player.getStatusEffect(ModEffects.INSANITY);
        if (insanity == null) {
            return;
        }

        int level = MathHelper.clamp(insanity.getAmplifier() + 1, 1, 4);
        int width = drawContext.getScaledWindowWidth();
        int height = drawContext.getScaledWindowHeight();

        float pulse = 0.85f + 0.15f * MathHelper.sin((client.player.age + tickCounter.getTickDelta(false)) * 0.14f);
        int edgeAlpha = MathHelper.clamp((int) ((18 + level * 14) * pulse), 0, 110);
        int border = 26 + level * 12;

        // Alternate subtle violet and amber-gold edges as Insanity rises
        int violet = (edgeAlpha << 24) | 0x6A1B9A;
        int gold = ((edgeAlpha * 2 / 3) << 24) | 0xE5C158;
        int outerColor = level >= 4 ? gold : violet;
        int transparent = 0x00000000;

        // Top & bottom edge gradients
        drawContext.fillGradient(0, 0, width, border, outerColor, transparent);
        drawContext.fillGradient(0, height - border, width, height, transparent, outerColor);

        // Subtle left & right accent bars
        int sideAlpha = Math.max(8, edgeAlpha / 2);
        int sideColor = (sideAlpha << 24) | (level >= 3 ? 0xE5C158 : 0x6A1B9A);
        int sideWidth = 10 + level * 4;
        drawContext.fill(0, 0, sideWidth, height, sideColor);
        drawContext.fill(width - sideWidth, 0, width, height, sideColor);
    }
}
