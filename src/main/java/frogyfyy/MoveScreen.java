package frogyfyy;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MoveScreen extends Screen {
    public MoveScreen() { super(Component.literal("Move HUD")); }

    private boolean textSelected;

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Config c = Config.get();
        textSelected = !c.screenText.isEmpty() && event.x() >= c.textX && event.x() <= c.textX + font.width(c.screenText)
                && event.y() >= c.textY - 4 && event.y() <= c.textY + 12;
        move(event);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        move(event);
        return true;
    }

    private void move(MouseButtonEvent event) {
        Config c = Config.get();
        if (textSelected) {
            c.textX = Math.max(0, (int) event.x() - 20);
            c.textY = Math.max(0, (int) event.y() - 4);
            return;
        }
        c.hudX = Math.max(0, Math.min(width - 160, (int) event.x() - 80));
        c.hudY = Math.max(0, Math.min(height - 66, (int) event.y() - 33));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Drag to move the HUD. Esc to save.", width / 2, height - 20, 0xFFFFFFFF);
        Frogify.drawHud(g);
        Frogify.drawText(g);
    }

    @Override
    public void removed() { Config.save(); }
}
