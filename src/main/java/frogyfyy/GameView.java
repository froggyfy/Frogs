package frogyfyy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Pictures of the running minigame, drawn with plain rectangles. */
public class GameView {
    private static final int GREEN = 0xFF33CC55, RED = 0xFFDD3333, WOOD = 0xFF9C6B30;

    static void draw(GuiGraphics g) {
        var font = Minecraft.getInstance().font;
        Config c = Config.get();
        int cx = g.guiWidth() / 2, top = Math.max(4, g.guiHeight() / 2 - 80);
        g.fill(cx - 131, top - 1, cx + 131, top + 161, c.accent());
        g.fill(cx - 130, top, cx + 130, top + 160, c.bg());
        g.drawCenteredString(font, Giveaway.GAMES[c.game], cx, top + 5, c.accent());
        float t = Giveaway.progress(), walk = Math.min(1f, t / 0.6f);
        boolean reveal = t > 0.65f;
        int total = Giveaway.round.size(), shown = Math.min(10, total);
        if (total > shown) g.drawCenteredString(font, "+" + (total - shown) + " more", cx, top + 148, 0xFFAAAAAA);

        if (c.game == 1) {
            for (int d = 0; d < 2; d++) {
                int x = cx - 90 + d * 130;
                int color = !reveal ? WOOD : d == Giveaway.safeDoor ? GREEN : RED;
                g.fill(x - 3, top + 17, x + 53, top + 90, 0xFF4A3015);
                g.fill(x, top + 20, x + 50, top + 90, color);
                g.fill(x + 8, top + 26, x + 42, top + 50, 0x55000000);
                g.fill(x + 8, top + 58, x + 42, top + 82, 0x55000000);
                g.fill(x + 41, top + 53, x + 46, top + 57, 0xFFFFDD33);
            }
            g.drawCenteredString(font, "50/50", cx, top + 50, 0xFFFFFFFF);
        } else if (c.game == 0) {
            g.fill(cx - 30, top + 40, cx + 30, top + 80, 0xFF3FA34D);
            for (int s = -1; s <= 1; s += 2) {
                g.fill(cx + s * 18 - 9, top + 28, cx + s * 18 + 9, top + 44, 0xFF3FA34D);
                g.fill(cx + s * 18 - 5, top + 31, cx + s * 18 + 5, top + 41, 0xFFFFFFFF);
                g.fill(cx + s * 18 - 2, top + 34, cx + s * 18 + 2, top + 38, 0xFF000000);
            }
            g.fill(cx - 20, top + 62, cx + 20, top + 68, 0xFF7A1F2B);
        } else {
            g.fill(cx - 27, top + 28, cx + 27, top + 82, 0xFFB8860B);
            g.fill(cx - 24, top + 31, cx + 24, top + 79, 0xFFFFCC22);
            g.drawCenteredString(font, "?", cx, top + 51, 0xFFFFFFFF);
        }

        int left = 0, right = 0;
        for (int i = 0; i < shown; i++) {
            String name = Giveaway.round.get(i);
            boolean safe = Giveaway.safe.contains(name);
            int sx = cx - 115 + (i % 5) * 57, sy = top + 108 + (i / 5) * 22;
            int x = sx, y = sy;
            if (c.game == 1) {
                int door = safe ? Giveaway.safeDoor : 1 - Giveaway.safeDoor;
                int slot = door == 0 ? left++ : right++;
                int tx = cx - 85 + door * 130 + (slot % 3) * 18, ty = top + 66 + (slot / 3 % 2) * 14;
                x = (int) (sx + (tx - sx) * walk);
                y = (int) (sy + (ty - sy) * walk);
            } else if (c.game == 0 && reveal && !safe) {
                float eat = Math.min(1f, (t - 0.65f) / 0.25f);
                x = (int) (sx + (cx - sx) * eat);
                y = (int) (sy + (top + 65 - sy) * eat);
                g.fill(Math.min(x, cx), y, Math.max(x, cx) + 2, y + 2, 0xFFFF6688);
            }
            int body = !reveal ? c.accent() : safe ? GREEN : RED;
            g.fill(x - 3, y - 8, x + 3, y - 2, 0xFFE0AC69);
            g.fill(x - 4, y - 2, x + 4, y + 6, body);
            String label = name.length() > 9 ? name.substring(0, 9) : name;
            if (c.game != 1 || walk < 0.2f) g.drawCenteredString(font, label, sx, sy + 8, body);
        }
    }
}
