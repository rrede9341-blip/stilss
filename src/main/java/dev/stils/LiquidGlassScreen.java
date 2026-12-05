package dev.stils;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class LiquidGlassScreen extends Screen {
    private float anim = 0f;
    private Module.Category activeCategory = Module.Category.COMBAT;
    private Module activeModule;

    public LiquidGlassScreen() {
        super(Text.literal("stils Liquid Glass"));
    }

    @Override
    protected void init() {
        if (activeModule == null && !StilsMod.INSTANCE.getModules().isEmpty()) {
            activeModule = StilsMod.INSTANCE.getModules().get(0);
        }
    }

    @Override
    public void removed() {
        ConfigManager.save();
        super.removed();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        anim = Math.min(1f, anim + delta * 0.16f);
        float smooth = 1f - (1f - anim) * (1f - anim);

        int w = 560;
        int h = 320;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2 + (int) ((1f - smooth) * 12f);

        int accent = StilsMod.INSTANCE.getThemeColor();
        int accentSoft = (accent & 0x00FFFFFF) | 0x40000000;

        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0x38FFFFFF);
        ctx.fill(x, y, x + w, y + h, 0xA80B101B);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 28, 0x24FFFFFF);
        stroke(ctx, x, y, w, h, 0x66BAE6FD);

        ctx.drawTextWithShadow(this.textRenderer, "STILS  •  LIQUID GLASS", x + 14, y + 10, accent);

        int tx = x + 170;
        for (Module.Category cat : Module.Category.values()) {
            int tw = 96;
            boolean sel = cat == activeCategory;
            if (sel) {
                ctx.fill(tx, y + 6, tx + tw, y + 22, accentSoft);
                ctx.fill(tx, y + 21, tx + tw, y + 22, accent);
            }
            ctx.drawCenteredTextWithShadow(this.textRenderer, cat.getLabel(), tx + tw / 2, y + 10, sel ? 0xFFFFFFFF : 0xFF94A3B8);
            tx += tw + 8;
        }

        int mx = x + 12;
        int my = y + 38;
        int mw = 192;
        for (Module m : StilsMod.INSTANCE.getModules()) {
            if (m.getCategory() != activeCategory) continue;

            boolean chosen = m == activeModule;
            ctx.fill(mx, my, mx + mw, my + 24, chosen ? 0x36FFFFFF : 0x14FFFFFF);
            if (m.isEnabled()) {
                ctx.fill(mx, my, mx + 3, my + 24, accent);
            }
            ctx.drawTextWithShadow(this.textRenderer, m.getName(), mx + 10, my + 8, m.isEnabled() ? 0xFFFFFFFF : 0xFF94A3B8);
            my += 28;
        }

        boolean hasCategoryModules = StilsMod.INSTANCE.getModules().stream()
                .anyMatch(m -> m.getCategory() == activeCategory);
        if (!hasCategoryModules) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, "No modules in this category",
                    x + 300, y + 160, 0xFF94A3B8);
        }

        if (activeModule != null) {
            int px = x + 216;
            int py = y + 38;
            int pw = w - 228;
            int ph = h - 50;

            ctx.fill(px, py, px + pw, py + ph, 0x18FFFFFF);
            stroke(ctx, px, py, pw, ph, 0x33FFFFFF);

            ctx.drawTextWithShadow(this.textRenderer, activeModule.getName(), px + 12, py + 11, 0xFFFFFFFF);

            int bx = px + pw - 46;
            int by = py + 9;
            ctx.fill(bx, by, bx + 34, by + 14, activeModule.isEnabled() ? accent : 0x55334155);
            ctx.fill(activeModule.isEnabled() ? bx + 20 : bx + 2, by + 2, (activeModule.isEnabled() ? bx + 20 : bx + 2) + 12, by + 12, 0xFFFFFFFF);

            int sy = py + 36;
            for (Module.Setting<?> s : activeModule.getSettings()) {
                if (s instanceof Module.BoolSetting boolSet) {
                    ctx.drawTextWithShadow(this.textRenderer, boolSet.getTitle(), px + 12, sy + 2, 0xFFE2E8F0);
                    ctx.fill(px + pw - 26, sy, px + pw - 12, sy + 12, boolSet.getValue() ? accent : 0x44475569);
                    sy += 22;
                } else if (s instanceof Module.NumberSetting numSet) {
                    String text = numSet.getTitle() + ": " + String.format("%.2f", numSet.getValue());
                    ctx.drawTextWithShadow(this.textRenderer, text, px + 12, sy, 0xFFE2E8F0);
                    int barX = px + 12;
                    int barY = sy + 12;
                    int barW = pw - 24;
                    ctx.fill(barX, barY, barX + barW, barY + 5, 0x33FFFFFF);
                    ctx.fill(barX, barY, barX + (int) (barW * numSet.getNormalized()), barY + 5, accent);
                    sy += 26;
                } else if (s instanceof Module.ChoiceSetting choiceSet) {
                    ctx.drawTextWithShadow(this.textRenderer, choiceSet.getTitle() + ": " + choiceSet.getValue(), px + 12, sy + 2, 0xFFE2E8F0);
                    ctx.fill(px + pw - 74, sy, px + pw - 12, sy + 14, 0x33FFFFFF);
                    ctx.drawCenteredTextWithShadow(this.textRenderer, "Switch", px + pw - 43, sy + 3, accent);
                    sy += 22;
                } else if (s instanceof Module.SwatchSetting swatchSet) {
                    ctx.drawTextWithShadow(this.textRenderer, swatchSet.getTitle() + " (Click)", px + 12, sy + 2, 0xFFE2E8F0);
                    ctx.fill(px + pw - 36, sy, px + pw - 12, sy + 14, swatchSet.getValue());
                    stroke(ctx, px + pw - 36, sy, 24, 14, 0x88FFFFFF);
                    sy += 22;
                }
            }
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int w = 560;
        int h = 320;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        int tx = x + 170;
        for (Module.Category cat : Module.Category.values()) {
            int tw = 96;
            if (mouseX >= tx && mouseX <= tx + tw && mouseY >= y + 6 && mouseY <= y + 22) {
                activeCategory = cat;
                activeModule = StilsMod.INSTANCE.getModules().stream()
                        .filter(m -> m.getCategory() == cat)
                        .findFirst().orElse(null);
                return true;
            }
            tx += tw + 8;
        }

        int mx = x + 12;
        int my = y + 38;
        int mw = 192;
        for (Module m : StilsMod.INSTANCE.getModules()) {
            if (m.getCategory() != activeCategory) continue;
            if (mouseX >= mx && mouseX <= mx + mw && mouseY >= my && mouseY <= my + 24) {
                if (button == 0) activeModule = m;
                if (button == 1) m.setEnabled(!m.isEnabled());
                return true;
            }
            my += 28;
        }

        if (activeModule != null) {
            int px = x + 216;
            int py = y + 38;
            int pw = w - 228;

            int bx = px + pw - 46;
            int by = py + 9;
            if (mouseX >= bx && mouseX <= bx + 34 && mouseY >= by && mouseY <= by + 14) {
                activeModule.setEnabled(!activeModule.isEnabled());
                return true;
            }

            int sy = py + 36;
            for (Module.Setting<?> s : activeModule.getSettings()) {
                if (s instanceof Module.BoolSetting boolSet) {
                    if (mouseX >= px && mouseX <= px + pw && mouseY >= sy && mouseY <= sy + 16) {
                        boolSet.toggle();
                        return true;
                    }
                    sy += 22;
                } else if (s instanceof Module.NumberSetting numSet) {
                    int barX = px + 12;
                    int barY = sy + 12;
                    int barW = pw - 24;
                    if (mouseX >= barX && mouseX <= barX + barW && mouseY >= barY - 3 && mouseY <= barY + 8) {
                        numSet.setFromNormalized((mouseX - barX) / barW);
                        return true;
                    }
                    sy += 26;
                } else if (s instanceof Module.ChoiceSetting choiceSet) {
                    if (mouseX >= px && mouseX <= px + pw && mouseY >= sy && mouseY <= sy + 16) {
                        choiceSet.next();
                        return true;
                    }
                    sy += 22;
                } else if (s instanceof Module.SwatchSetting swatchSet) {
                    if (mouseX >= px && mouseX <= px + pw && mouseY >= sy && mouseY <= sy + 16) {
                        swatchSet.cycleColor();
                        return true;
                    }
                    sy += 22;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void stroke(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }
}
