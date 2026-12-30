package skibidi;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Util;

public final class Hud {
    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Trainer.frame(mc);
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof Menu) return;
        int x = Config.hudX, y = Config.hudY;

        if (Module.CPS.on) y = line(c, mc, "CPS " + Trainer.CLICKS.size(), x, y);
        if (Module.SPEAR_CHARGE.on && Trainer.chargeSeconds > 0)
            y = line(c, mc, String.format("Charge %.1fs", Trainer.chargeSeconds), x, y);
        if (Module.SPEAR_SPEED.on)
            y = line(c, mc, String.format("Speed %.1f  Best %.1f", Trainer.speed, Trainer.bestSpeed), x, y);
        if (Module.KEYS.on) {
            var o = mc.options;
            key(c, mc, "W", o.forwardKey, x + 22, y);
            key(c, mc, "A", o.leftKey, x, y + 22);
            key(c, mc, "S", o.backKey, x + 22, y + 22);
            key(c, mc, "D", o.rightKey, x + 44, y + 22);
            key(c, mc, "LMB", o.attackKey, x, y + 44);
            key(c, mc, "RMB", o.useKey, x + 33, y + 44);
        }
        int cx = c.getScaledWindowWidth() / 2, cy = c.getScaledWindowHeight() / 2;
        if (Module.COOLDOWN.on) {
            float p = mc.player.getAttackCooldownProgress(0);
            if (p < 1) {
                Glass.round(c, cx - 20, cy + 14, 40, 4, 2, 0x60FFFFFF);
                c.fill(cx - 20, cy + 14, cx - 20 + (int) (40 * p), cy + 18, Glass.accent(230));
            }
        }
        if (Module.FEED.on) {
            long now = Util.getMeasuringTimeMs();
            int row = 0;
            for (Trainer.Message m : Trainer.FEED) {
                long age = now - m.time();
                if (age > 3000) continue;
                int tw = mc.textRenderer.getWidth(m.text()) + 14;
                int slide = (int) (Math.max(0, 1 - age / 200f) * 40);
                int fade = (int) (255 * Math.min(1, (3000 - age) / 400f));
                int my = cy + 30 + row++ * 18;
                Glass.round(c, cx - tw / 2 + slide, my, tw, 15, 6, Glass.argb(fade / 4, 0xFFFFFF));
                if (fade > 8) c.drawCenteredTextWithShadow(mc.textRenderer, m.text(), cx + slide, my + 4, Glass.argb(fade, 0xFFFFFF));
            }
        }
    }

    private static int line(DrawContext c, MinecraftClient mc, String s, int x, int y) {
        Glass.pane(c, x, y, mc.textRenderer.getWidth(s) + 14, 17, 0);
        c.drawTextWithShadow(mc.textRenderer, s, x + 7, y + 5, 0xFFFFFFFF);
        return y + 20;
    }

    private static void key(DrawContext c, MinecraftClient mc, String label, KeyBinding k, int x, int y) {
        int w = label.length() > 1 ? 31 : 20;
        Glass.round(c, x, y, w, 20, 5, k.isPressed() ? Glass.accent(190) : 0x40FFFFFF);
        c.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
