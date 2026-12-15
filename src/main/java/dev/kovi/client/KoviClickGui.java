package dev.kovi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class KoviClickGui extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 270;

    public KoviClickGui() {
        super(Component.literal("KOVI CLIENT"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(graphics);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        graphics.fill(left - 2, top - 2, right + 2, bottom + 2, 0x663B36A8);
        graphics.fill(left, top, right, bottom, 0xE8101220);
        graphics.fill(left, top, right, top + 38, 0xF01B1D32);
        graphics.fill(left, top + 38, left + 112, bottom, 0xD817192B);

        graphics.fill(left + 12, top + 52, left + 100, top + 78, 0xAA6256D9);
        graphics.drawString(this.font, "KOVI", left + 16, top + 13, 0xFFFFFFFF);
        graphics.drawString(this.font, "CLIENT  /  BETA", left + 66, top + 14, 0xFFAAA9D8);
        graphics.drawString(this.font, "COMBAT", left + 24, top + 61, 0xFFFFFFFF);
        graphics.drawString(this.font, "MOVEMENT", left + 24, top + 94, 0xFFB8B8CC);
        graphics.drawString(this.font, "RENDER", left + 24, top + 122, 0xFFB8B8CC);
        graphics.drawString(this.font, "PLAYER", left + 24, top + 150, 0xFFB8B8CC);
        graphics.drawString(this.font, "MISC", left + 24, top + 178, 0xFFB8B8CC);

        graphics.drawString(this.font, "VISUAL MODULES", left + 132, top + 57, 0xFFFFFFFF);
        graphics.drawString(this.font, "Click a card to toggle its feature.", left + 132, top + 74, 0xFF9A9BB8);

        drawModule(graphics, left + 130, top + 105, "HUD", "Master HUD visibility", KoviModules.hudEnabled);
        drawModule(graphics, left + 130, top + 151, "COORDINATES", "Show your XYZ position", KoviModules.coordinatesEnabled);
        drawModule(graphics, left + 130, top + 197, "FPS", "Show current frame rate", KoviModules.fpsEnabled);

        graphics.drawString(this.font, "RIGHT SHIFT  •  CLOSE", left + 132, bottom - 18, 0xFF777A9B);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawModule(GuiGraphics graphics, int x, int y, String name, String description, boolean enabled) {
        int cardColor = enabled ? 0xAA292743 : 0xAA22263D;
        graphics.fill(x, y, x + 278, y + 36, cardColor);
        graphics.fill(x, y, x + 3, y + 36, enabled ? 0xFF9A8CFF : 0xFF555A73);
        graphics.drawString(this.font, name, x + 12, y + 7, 0xFFFFFFFF);
        graphics.drawString(this.font, description, x + 12, y + 21, 0xFF9EA2BD);
        graphics.fill(x + 247, y + 10, x + 269, y + 26, enabled ? 0xFF7769D6 : 0xFF41465D);
        int knobX = enabled ? x + 258 : x + 249;
        graphics.fill(knobX, y + 12, knobX + 9, y + 24, 0xFFF4F1FF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            int cardLeft = left + 130;
            if (mouseX >= cardLeft && mouseX <= cardLeft + 278) {
                if (mouseY >= top + 105 && mouseY <= top + 141) {
                    KoviModules.hudEnabled = !KoviModules.hudEnabled;
                    return true;
                }
                if (mouseY >= top + 151 && mouseY <= top + 187) {
                    KoviModules.coordinatesEnabled = !KoviModules.coordinatesEnabled;
                    return true;
                }
                if (mouseY >= top + 197 && mouseY <= top + 233) {
                    KoviModules.fpsEnabled = !KoviModules.fpsEnabled;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
