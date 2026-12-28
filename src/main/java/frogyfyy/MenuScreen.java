package frogyfyy;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Giveaway", "Players", "Move HUD"};
    private static int tab = 0;
    private int left, top, w, h, scroll;

    public MenuScreen() { super(Component.literal("FrogyFyy Giveaway Mod")); }

    @Override
    protected void init() {
        w = Math.min(width - 10, 400);
        h = Math.min(height - 10, 224);
        left = (width - w) / 2;
        top = (height - h) / 2;
        for (int i = 0; i < TABS.length; i++) {
            int index = i, y = top + 30 + i * 22 - scroll;
            if (y < top + 28 || y > top + h - 22) continue;
            button(TABS[i], left + 6, y, 88, () -> {
                if (index == 2) minecraft.setScreen(new MoveScreen());
                else { tab = index; rebuildWidgets(); }
            });
        }
        Config c = Config.get();
        int x = left + 180, y = top + 30, fw = w - 188;
        if (tab == 0) {
            field(x, y, fw, c.channel, v -> c.channel = v);
            field(x, y + 22, fw, c.joinWord, v -> c.joinWord = v);
            field(x, y + 44, fw, c.prize, v -> c.prize = v);
            field(x, y + 66, fw, "" + c.countdown, v -> c.countdown = number(v, c.countdown));
            field(x, y + 88, fw, "" + c.gameLength, v -> c.gameLength = number(v, c.gameLength));
            field(x, y + 110, fw, "" + c.winners, v -> c.winners = number(v, c.winners));
            button(Giveaway.GAMES[c.game], x, y + 132, fw, () -> {
                c.game = (c.game + 1) % Giveaway.GAMES.length;
                rebuildWidgets();
            });
            button("Start giveaway", left + 104, y + 160, 140, () -> {
                if (Giveaway.state == Giveaway.State.IDLE) Giveaway.start();
                tab = 1;
                rebuildWidgets();
            });
        } else {
            int bx = left + 104, by = top + h - 48, bw = (w - 116) / 2;
            button("+30s", bx, by, bw, () -> Giveaway.addTime(30));
            button("-30s", bx + bw + 4, by, bw, () -> Giveaway.addTime(-30));
            button("Start now", bx, by + 22, bw, Giveaway::startNow);
            button("Cancel", bx + bw + 4, by + 22, bw, Giveaway::cancel);
            button("+10 test players", bx, by - 22, bw, () -> {
                for (int i = 1; i <= 10; i++) Giveaway.join("Tester" + i);
            });
        }
    }

    private void button(String text, int x, int y, int bw, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, bw, 20).build());
    }

    private void field(int x, int y, int fw, String value, Consumer<String> setter) {
        EditBox box = new EditBox(font, x, y, fw, 18, Component.empty());
        box.setMaxLength(32);
        box.setValue(value);
        box.setResponder(setter);
        addRenderableWidget(box);
    }

    private static int number(String text, int fallback) {
        try { return Math.max(1, Integer.parseInt(text.trim())); }
        catch (NumberFormatException e) { return fallback; }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        box(g, left, top, w, 22);
        box(g, left, top + 24, 100, h - 24);
        box(g, left + 102, top + 24, w - 102, h - 24);
    }

    private static void box(GuiGraphics g, int x, int y, int bw, int bh) {
        g.fill(x, y, x + bw, y + bh, 0xFF008CFF);
        g.fill(x + 1, y + 1, x + bw - 1, y + bh - 1, 0xF0020F26);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, title, left + 8, top + 7, 0xFF00BFFF, true);
        if (tab == 0) {
            String[] labels = {"Twitch channel", "Join word", "Prize", "Countdown (s)", "Game (s)", "Winners", "Minigame"};
            for (int i = 0; i < labels.length; i++)
                g.drawString(font, labels[i], left + 108, top + 35 + i * 22, 0xFFFFFFFF, true);
        } else {
            g.drawString(font, Giveaway.status(), left + 108, top + 30, 0xFFFFFFFF, true);
            int i = 0, rows = Math.max(1, (h - 120) / 10);
            var list = new java.util.ArrayList<>(Giveaway.players);
            for (int n = Math.max(0, list.size() - rows * 2); n < list.size(); n++, i++)
                g.drawString(font, list.get(n), left + 108 + (i / rows) * 130, top + 44 + (i % rows) * 10, 0xFFAAAAAA, true);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (mx < left + 100) {
            int max = Math.max(0, TABS.length * 22 - (h - 34));
            scroll = Math.max(0, Math.min(max, scroll - (int) (dy * 22)));
            rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mx, my, dx, dy);
    }

    @Override
    public void removed() { Config.save(); }
}
