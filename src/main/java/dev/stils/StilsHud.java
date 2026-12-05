package dev.stils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Comparator;
import java.util.List;

public final class StilsHud {
    private static float animatedHealth = 20f;

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        TextRenderer tr = client.textRenderer;
        int accent = StilsMod.INSTANCE.getThemeColor();
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        String title = "STILS  •  1.21.11";
        int wmW = tr.getWidth(title) + 18;
        drawGlassBox(ctx, 10, 10, wmW, 20, accent);
        ctx.drawTextWithShadow(tr, title, 19, 16, 0xFFFFFFFF);

        List<Module> active = StilsMod.INSTANCE.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> tr.getWidth(m.getName())).reversed())
                .toList();

        int y = 10;
        for (Module m : active) {
            int bw = tr.getWidth(m.getName()) + 14;
            int bx = screenW - bw - 10;
            ctx.fill(bx, y, bx + bw, y + 16, 0x960B101B);
            ctx.fill(bx + bw - 2, y, bx + bw, y + 16, accent);
            ctx.drawTextWithShadow(tr, m.getName(), bx + 6, y + 4, 0xFFF8FAFC);
            y += 17;
        }

        LivingEntity target = KillAura.currentTarget;
        if (target != null && target.isAlive()) {
            int cardW = 148;
            int cardH = 44;
            int cx = screenW / 2 + 16;
            int cy = screenH / 2 - cardH / 2;

            drawGlassBox(ctx, cx, cy, cardW, cardH, accent);

            String name = target.getName().getString();
            float hp = target.getHealth();
            float maxHp = Math.max(1f, target.getMaxHealth());
            animatedHealth = MathHelper.lerp(0.15f, animatedHealth, hp);

            ctx.drawTextWithShadow(tr, name, cx + 10, cy + 8, 0xFFFFFFFF);
            String hpText = String.format("%.1f HP  |  %.1fm", hp, client.player.distanceTo(target));
            ctx.drawTextWithShadow(tr, hpText, cx + 10, cy + 20, 0xFFCBD5E1);

            int barX = cx + 10;
            int barY = cy + 33;
            int barW = cardW - 20;
            float ratio = MathHelper.clamp(animatedHealth / maxHp, 0f, 1f);
            ctx.fill(barX, barY, barX + barW, barY + 5, 0x33FFFFFF);
            ctx.fill(barX, barY, barX + (int) (barW * ratio), barY + 5, accent);
        }
    }

    // Compatible with the ready archive's HUD callback signature.
    public static void render(DrawContext ctx, List<Module> modules, int accent) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        TextRenderer tr = client.textRenderer;
        String title = "STILS  •  1.21.11";
        drawGlassBox(ctx, 10, 10, tr.getWidth(title) + 18, 20, accent);
        ctx.drawTextWithShadow(tr, title, 19, 16, 0xFFFFFFFF);
        int y = 10;
        for (Module module : modules) {
            if (!module.isEnabled()) continue;
            int width = tr.getWidth(module.getName()) + 14;
            int x = client.getWindow().getScaledWidth() - width - 10;
            ctx.fill(x, y, x + width, y + 16, 0x960B101B);
            ctx.fill(x + width - 2, y, x + width, y + 16, accent);
            ctx.drawTextWithShadow(tr, module.getName(), x + 6, y + 4, 0xFFF8FAFC);
            y += 17;
        }
    }

    private static void drawGlassBox(DrawContext ctx, int x, int y, int w, int h, int accent) {
        ctx.fill(x, y, x + w, y + h, 0xA60B101B);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 8, 0x1FFFFFFF);
        ctx.fill(x, y, x + w, y + 1, (accent & 0x00FFFFFF) | 0x88000000);
        ctx.fill(x, y + h - 1, x + w, y + h, 0x44FFFFFF);
        ctx.fill(x, y, x + 1, y + h, 0x44FFFFFF);
        ctx.fill(x + w - 1, y, x + w, y + h, 0x44FFFFFF);
    }
}
