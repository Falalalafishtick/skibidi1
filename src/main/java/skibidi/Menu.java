package skibidi;

import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class Menu extends Screen {
    private static final String[] TABS = {"Modules", "HUD", "Settings"};
    private static final String[] CATS = {"Mace", "Spear", "Swap", "HUD"};
    private int tab, cat, x, y, w, h, scroll;
    private String search = "";
    private float open, tabSlide, catSlide;
    private long last = Util.getMeasuringTimeMs();
    private boolean dragging;

    public Menu() {
        super(Text.literal("Skibidi Client"));
    }

    @Override
    protected void init() {
        w = Math.min(520, width - 20);
        h = Math.min(300, height - 20);
        x = (width - w) / 2;
        y = (height - h) / 2;
    }

    /** Leaves the vanilla blur and removes the dark tint behind it. */
    @Override
    protected void renderDarkening(DrawContext context) {}

    @Override
    public boolean shouldPause() {
        return false;
    }

    private List<Module> shown() {
        return java.util.Arrays.stream(Module.values())
                .filter(m -> search.isEmpty() ? m.category.equals(CATS[cat])
                        : m.title.toLowerCase().contains(search.toLowerCase()))
                .toList();
    }

    private static float ease(float from, float to, float dt) {
        return from + (to - from) * Math.min(1, dt * 14);
    }

    private static boolean in(double mx, double my, int bx, int by, int bw, int bh) {
        return mx >= bx && mx < bx + bw && my >= by && my < by + bh;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long now = Util.getMeasuringTimeMs();
        float dt = Math.min(0.05f, (now - last) / 1000f);
        last = now;
        open = ease(open, 1, dt);
        tabSlide = ease(tabSlide, tab, dt);
        catSlide = ease(catSlide, cat, dt);

        c.getMatrices().pushMatrix();
        c.getMatrices().translate(0, (1 - open) * 30);
        Glass.pane(c, x, y, w, h, 0);

        // Drifting bubbles inside the pane
        for (int i = 0; i < 14; i++) {
            float t = (now / (4000f + i * 300) + i * 0.137f) % 1f;
            int bx = x + 10 + (i * 83) % (w - 30);
            int by = y + h - 12 - (int) (t * (h - 24));
            Glass.round(c, bx, by, 6, 6, 3, Glass.accent((int) (50 * Math.sin(t * Math.PI))));
        }

        int wave = (int) (Math.sin(now / 300.0) * 1.5);
        c.drawTextWithShadow(textRenderer, "SKIBIDI", x + 14, y + 8 + wave, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "CLIENT", x + 14, y + 18 - wave, Glass.accent(255));

        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 100 + i * 64;
            Glass.pane(c, tx, y + 8, 58, 20, in(mx, my, tx, y + 8, 58, 20) ? 0.5f : 0);
            c.drawCenteredTextWithShadow(textRenderer, TABS[i], tx + 29, y + 14, 0xFFFFFFFF);
        }
        int ux = x + 108 + Math.round(tabSlide * 64);
        c.fill(ux, y + 30, ux + 42, y + 32, Glass.accent(255));
        c.drawTextWithShadow(textRenderer, "X", x + w - 18, y + 14, 0xFFFFFFFF);
        c.fill(x + 1, y + 36, x + w - 1, y + 37, 0x30FFFFFF);

        if (tab == 0) modules(c, mx, my, dt);
        else if (tab == 1) {
            c.drawCenteredTextWithShadow(textRenderer, "Drag anywhere below to move the HUD", x + w / 2, y + 52, 0xFFFFFFFF);
            Glass.pane(c, Config.hudX, Config.hudY, 110, 60, 1);
            c.drawTextWithShadow(textRenderer, "HUD goes here", Config.hudX + 8, Config.hudY + 8, 0xFFFFFFFF);
        } else {
            int bx = x + 20, by = y + 52;
            Glass.pane(c, bx, by, w - 40, 30, in(mx, my, bx, by, w - 40, 30) ? 1 : 0);
            c.drawTextWithShadow(textRenderer, "Accent colour (click to change)", bx + 10, by + 11, 0xFFFFFFFF);
            Glass.round(c, bx + w - 66, by + 8, 14, 14, 7, Glass.accent(255));
        }
        c.getMatrices().popMatrix();
    }

    private void modules(DrawContext c, int mx, int my, float dt) {
        int sy = y + 46 + Math.round(catSlide * 30);
        c.fill(x + 8, sy + 4, x + 10, sy + 20, Glass.accent(255));
        for (int i = 0; i < CATS.length; i++) {
            int by = y + 46 + i * 30;
            Glass.pane(c, x + 12, by, 84, 24, i == cat || in(mx, my, x + 12, by, 84, 24) ? 0.8f : 0);
            c.drawTextWithShadow(textRenderer, CATS[i], x + 22, by + 8, 0xFFFFFFFF);
        }

        int left = x + 108, cw = w - 120;
        Glass.pane(c, left, y + 44, cw, 20, search.isEmpty() ? 0 : 1);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Type to search modules" : search + "_",
                left + 8, y + 50, search.isEmpty() ? 0xFFB0B8C4 : 0xFFFFFFFF);

        List<Module> list = shown();
        c.enableScissor(left, y + 70, left + cw, y + h - 8);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int by = y + 70 + i * 36 - scroll;
            m.hover = ease(m.hover, in(mx, my, left, by, cw, 32) ? 1 : 0, dt);
            m.anim = ease(m.anim, m.on ? 1 : 0, dt);
            Glass.pane(c, left, by, cw, 32, m.hover);
            int tx = left + 10 + Math.round(m.hover * 3);
            c.drawTextWithShadow(textRenderer, m.title, tx, by + 7, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.info, cw - 56), tx, by + 19, 0xFFB0B8C4);
            int sx = left + cw - 36;
            Glass.round(c, sx, by + 9, 28, 14, 7, m.on ? Glass.accent(200) : 0x60FFFFFF);
            Glass.round(c, sx + 2 + Math.round(m.anim * 14), by + 11, 10, 10, 5, 0xFFFFFFFF);
        }
        c.disableScissor();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return false;
        if (in(mx, my, x + w - 24, y + 8, 18, 18)) {
            close();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            if (in(mx, my, x + 100 + i * 64, y + 8, 58, 20)) {
                tab = i;
                return true;
            }
        }
        if (tab == 1 && my > y + 36) {
            dragging = true;
            moveHud(mx, my);
        } else if (tab == 2 && in(mx, my, x + 20, y + 52, w - 40, 30)) {
            Config.accent = (Config.accent + 1) % Config.ACCENTS.length;
        } else if (tab == 0) {
            for (int i = 0; i < CATS.length; i++) {
                if (in(mx, my, x + 12, y + 46 + i * 30, 84, 24)) {
                    cat = i;
                    scroll = 0;
                    search = "";
                }
            }
            List<Module> list = shown();
            for (int i = 0; i < list.size(); i++) {
                int by = y + 70 + i * 36 - scroll;
                if (my >= y + 70 && my < y + h - 8 && in(mx, my, x + 108, by, w - 120, 32)) list.get(i).on ^= true;
            }
        }
        return true;
    }

    private void moveHud(double mx, double my) {
        Config.hudX = Math.max(0, Math.min(width - 110, (int) mx - 55));
        Config.hudY = Math.max(0, Math.min(height - 60, (int) my - 30));
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging) moveHud(click.x(), click.y());
        return dragging;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, shown().size() * 36 - (h - 78));
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 18)));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (tab != 0 || search.length() >= 24) return false;
        search += input.asString();
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 259 && !search.isEmpty()) { // backspace
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
