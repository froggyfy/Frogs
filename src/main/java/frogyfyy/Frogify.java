package frogyfyy;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Frogify implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping("Open FrogyFyy menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            Giveaway.tick();
            Pay.tick(mc);
        });
        Pay.register();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("frogify", "hud"), (g, delta) -> {
            if (Minecraft.getInstance().screen instanceof MoveScreen) return;
            drawText(g);
            if (Giveaway.visible()) drawHud(g);
            if (Giveaway.showGame()) GameView.draw(g);
        });
    }

    static void drawText(GuiGraphics g) {
        Config c = Config.get();
        if (c.screenText.isEmpty()) return;
        long now = System.currentTimeMillis();
        int color = Config.COLORS[c.textColor], y = c.textY;
        if (c.animation == 1 && now / 500 % 2 == 0) return;
        if (c.animation == 2) y += (int) (Math.sin(now / 200.0) * 4);
        if (c.animation == 3) color = Config.COLORS[(int) (now / 250 % Config.COLORS.length)];
        g.drawString(Minecraft.getInstance().font, c.screenText, c.textX, y, color, true);
    }

    static void drawHud(GuiGraphics g) {
        var font = Minecraft.getInstance().font;
        Config c = Config.get();
        int x = c.hudX, y = c.hudY;
        g.fill(x - 1, y - 1, x + 161, y + 67, c.accent());
        g.fill(x, y, x + 160, y + 66, c.bg());
        g.drawString(font, "GIVEAWAY  " + Giveaway.players.size() + " joined", x + 5, y + 4, c.accent(), true);
        g.drawString(font, Giveaway.status(), x + 5, y + 16, 0xFFFFFFFF, true);
        g.drawString(font, "Type: " + c.joinWord + " <username>", x + 5, y + 28, 0xFFAAAAAA, true);
        g.drawString(font, "Prize: " + c.prize + " | " + Giveaway.GAMES[c.game], x + 5, y + 40, 0xFFAAAAAA, true);
        g.drawString(font, Giveaway.recent(), x + 5, y + 52, 0xFF55FF55, true);
    }
}
