package frogyfyy;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Giveaway", "Players", "Payments", "Customize", "Move HUD"};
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
                if (index == 4) minecraft.setScreen(new MoveScreen());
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
        } else if (tab == 2) {
            int row = 0;
            for (Pay.Payment p : Pay.recent()) {
                int py = top + 30 + row++ * 22, px = left + w - 118;
                if (py > top + h - 22) break;
                Button twice = button("2x", px, py, 36, () -> { Pay.doubleIt(p); if (minecraft.screen == this) rebuildWidgets(); });
                twice.active = !p.done;
                button("Bal", px + 38, py, 36, () -> Pay.send("bal " + p.name));
                button(p.done ? "\u2714" : "\u2610", px + 76, py, 36, () -> { p.done = !p.done; rebuildWidgets(); });
            }
        } else if (tab == 3) {
            field(x, y, fw, c.screenText, v -> c.screenText = v);
            cycle("Text color", Config.COLOR_NAMES, c.textColor, y + 22, v -> c.textColor = v);
            cycle("Animation", Config.ANIMATIONS, c.animation, y + 44, v -> c.animation = v);
            cycle("Menu color", Config.COLOR_NAMES, c.menuColor, y + 66, v -> c.menuColor = v);
            cycle("Background", Config.BG_NAMES, c.background, y + 88, v -> c.background = v);
            cycle("Money color", Config.COLOR_NAMES, c.moneyColor, y + 110, v -> c.moneyColor = v);
            field(x, y + 132, fw, c.payLimit, v -> c.payLimit = v);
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

    private void cycle(String label, String[] names, int current, int y, java.util.function.IntConsumer setter) {
        button(label + ": " + names[current], left + 108, y, w - 116, () -> {
            setter.accept((current + 1) % names.length);
            rebuildWidgets();
        });
    }

    private Button button(String text, int x, int y, int bw, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, bw, 20).build());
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
        g.fill(x, y, x + bw, y + bh, Config.get().accent());
        g.fill(x + 1, y + 1, x + bw - 1, y + bh - 1, Config.get().bg());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, title, left + 8, top + 7, Config.get().accent(), true);
        if (tab == 0) {
            String[] labels = {"Twitch channel", "Join word", "Prize", "Countdown (s)", "Game (s)", "Winners", "Minigame"};
            for (int i = 0; i < labels.length; i++)
                g.drawString(font, labels[i], left + 108, top + 35 + i * 22, 0xFFFFFFFF, true);
        } else if (tab == 2) {
            var list = Pay.recent();
            if (list.isEmpty()) g.drawString(font, "No payments yet", left + 108, top + 36, 0xFFAAAAAA, true);
            for (int i = 0; i < list.size() && top + 30 + i * 22 <= top + h - 22; i++)
                g.drawString(font, list.get(i).name + " $" + Pay.format(list.get(i).amount), left + 108, top + 36 + i * 22,
                        Config.COLORS[Config.get().moneyColor], true);
        } else if (tab == 3) {
            g.drawString(font, "Screen text", left + 108, top + 35, 0xFFFFFFFF, true);
            g.drawString(font, "Confirm above", left + 108, top + 167, 0xFFFFFFFF, true);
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
