package dev.kovi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class KoviClickGui extends Screen {
    private static final int PANEL_WIDTH = 590;
    private static final int PANEL_HEIGHT = 370;
    private static final int SIDEBAR_WIDTH = 142;

    private static final Category[] CATEGORIES = {
            new Category("COMBAT", "Combat", new ModuleEntry[]{
                    new ModuleEntry("killaura", "KillAura", "Attacks nearby players automatically", true),
                    new ModuleEntry("autoclicker", "AutoClicker", "Repeats attacks while holding attack", true),
                    new ModuleEntry("aimassist", "Aim Assist", "Smoothly follows the nearest player", true)
            }),
            new Category("MOVEMENT", "Movement", new ModuleEntry[]{
                    new ModuleEntry("sprint", "Auto Sprint", "Automatically sprints while moving", true),
                    new ModuleEntry("speed", "Speed", "Small client movement boost", true)
            }),
            new Category("RENDER", "Render", new ModuleEntry[]{
                    new ModuleEntry("esp", "Player ESP", "Highlights other players", true),
                    new ModuleEntry("fullbright", "Fullbright", "Sets the game brightness to maximum", true),
                    new ModuleEntry("tracers", "Tracers", "Draws lines to other players", true)
            }),
            new Category("PLAYER", "Player", new ModuleEntry[]{
                    new ModuleEntry("autototem", "Auto Totem", "Automatically equips a totem", true),
                    new ModuleEntry("cheststealer", "Chest Stealer", "Moves chest contents to inventory", true)
            }),
            new Category("MISC", "Miscellaneous", new ModuleEntry[]{
                    new ModuleEntry(null, "Fast Place", "Reduces placement delay", false),
                    new ModuleEntry(null, "Auto Respawn", "Respawns after death", false)
            }),
            new Category("HUD", "Interface", new ModuleEntry[]{
                    new ModuleEntry("hud", "HUD", "Master HUD visibility", true),
                    new ModuleEntry("coords", "Coordinates", "Shows your XYZ position", true),
                    new ModuleEntry("fps", "FPS", "Shows current frame rate", true)
            })
    };

    private int selectedCategory = 0;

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

        // Layered translucent surfaces create the glass-panel look.
        roundRect(graphics, left - 7, top - 7, PANEL_WIDTH + 14, PANEL_HEIGHT + 14, 22, 0x443F36B9);
        roundRect(graphics, left - 3, top - 3, PANEL_WIDTH + 6, PANEL_HEIGHT + 6, 20, 0x885B52C9);
        roundRect(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT, 18, 0xE90E1020);
        roundRect(graphics, left + 1, top + 1, PANEL_WIDTH - 2, 55, 17, 0xF31B1D34);
        roundRect(graphics, left + 8, top + 62, SIDEBAR_WIDTH, PANEL_HEIGHT - 74, 15, 0xB8141729);

        roundRect(graphics, left + 17, top + 14, 28, 28, 10, 0xFF7669DE);
        graphics.drawString(this.font, "K", left + 26, top + 24, 0xFFFFFFFF, true);
        graphics.drawString(this.font, "KOVI CLIENT", left + 55, top + 15, 0xFFFFFFFF, true);
        graphics.drawString(this.font, "GLASS EDITION  •  1.21.11", left + 55, top + 31, 0xFFAAA9CF, false);

        roundRect(graphics, right - 104, top + 15, 82, 23, 12, 0x663B3D5A);
        graphics.drawString(this.font, "BETA  0.2", right - 88, top + 23, 0xFFC9C6FF, false);
        roundRect(graphics, right - 18 - 24, top + 15, 24, 24, 12, 0x55464A67);
        graphics.drawString(this.font, "×", right - 35, top + 21, 0xFFD8D8EB, true);

        graphics.drawString(this.font, "CATEGORIES", left + 20, top + 75, 0xFF777D9D, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 94 + i * 39;
            boolean selected = i == selectedCategory;
            if (selected) {
                roundRect(graphics, left + 15, y - 5, SIDEBAR_WIDTH - 6, 31, 12, 0xAA514A94);
                roundRect(graphics, left + 15, y - 5, 3, 31, 2, 0xFF9B8EFF);
            } else if (mouseX >= left + 15 && mouseX <= left + SIDEBAR_WIDTH + 8
                    && mouseY >= y - 5 && mouseY <= y + 26) {
                roundRect(graphics, left + 15, y - 5, SIDEBAR_WIDTH - 6, 31, 12, 0x443C405C);
            }
            graphics.drawString(this.font, CATEGORIES[i].label, left + 29, y + 5,
                    selected ? 0xFFFFFFFF : 0xFFB5B8D0, false);
        }

        Category category = CATEGORIES[selectedCategory];
        int contentX = left + SIDEBAR_WIDTH + 28;
        graphics.drawString(this.font, category.title, contentX, top + 76, 0xFFFFFFFF, true);
        graphics.drawString(this.font, "Toggle modules with a click. Active modules are saved for this session.",
                contentX, top + 92, 0xFF9297B4, false);

        int cardWidth = 192;
        int cardHeight = 75;
        int cardGap = 13;
        int cardStartY = top + 118;
        for (int i = 0; i < category.modules.length; i++) {
            ModuleEntry module = category.modules[i];
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardWidth + cardGap);
            int y = cardStartY + row * (cardHeight + 13);
            drawModule(graphics, x, y, cardWidth, cardHeight, module, mouseX, mouseY);
        }

        int count = 0;
        for (Category item : CATEGORIES) {
            for (ModuleEntry module : item.modules) {
                if (module.ready && KoviModules.isEnabled(module.id)) count++;
            }
        }
        roundRect(graphics, contentX, bottom - 40, 390, 25, 12, 0x55272A43);
        graphics.drawString(this.font, count + " ACTIVE MODULES", contentX + 12, bottom - 31, 0xFFBDB9FF, false);
        graphics.drawString(this.font, "RIGHT SHIFT  •  CLOSE", right - 156, bottom - 31, 0xFF777D9D, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawModule(GuiGraphics graphics, int x, int y, int width, int height,
                            ModuleEntry module, int mouseX, int mouseY) {
        boolean enabled = module.ready && KoviModules.isEnabled(module.id);
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        int background = !module.ready ? 0x88202434
                : enabled ? 0xCC2B2948 : hovered ? 0xAA292D48 : 0x99202437;
        roundRect(graphics, x, y, width, height, 13, background);
        roundRect(graphics, x + 1, y + 1, 3, height - 2, 2,
                !module.ready ? 0xFF555A70 : enabled ? 0xFF9A8CFF : 0xFF555A73);

        graphics.drawString(this.font, module.name, x + 12, y + 12,
                module.ready ? 0xFFF4F2FF : 0xFF9A9DB2, true);
        graphics.drawString(this.font, module.description, x + 12, y + 29, 0xFF9DA2BD, false);

        if (module.ready) {
            roundRect(graphics, x + width - 49, y + 10, 37, 19, 10,
                    enabled ? 0xFF7668D5 : 0xFF41465D);
            roundRect(graphics, x + (enabled ? width - 27 : width - 47), y + 12, 15, 15, 8,
                    enabled ? 0xFFF7F5FF : 0xFFC0C3D2);
            graphics.drawString(this.font, enabled ? "ON" : "OFF", x + 12, y + 52,
                    enabled ? 0xFFB9ADFF : 0xFF777E9D, false);
        } else {
            graphics.drawString(this.font, "IN DEVELOPMENT", x + 12, y + 52, 0xFF747B98, false);
        }
    }

    private static void roundRect(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
        int r = Math.min(radius, Math.min(width, height) / 2);
        for (int row = 0; row < height; row++) {
            int distanceFromCorner = Math.min(row, height - 1 - row);
            int inset = 0;
            if (distanceFromCorner < r) {
                double offset = r - distanceFromCorner;
                inset = (int) Math.ceil(r - Math.sqrt(Math.max(0.0, r * r - offset * offset)));
            }
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mouseX = event.x();
            double mouseY = event.y();
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            int right = left + PANEL_WIDTH;

            if (mouseX >= right - 42 && mouseX <= right - 10 && mouseY >= top + 10 && mouseY <= top + 44) {
                this.onClose();
                return true;
            }

            for (int i = 0; i < CATEGORIES.length; i++) {
                int y = top + 89 + i * 39;
                if (mouseX >= left + 15 && mouseX <= left + SIDEBAR_WIDTH + 8
                        && mouseY >= y && mouseY <= y + 31) {
                    selectedCategory = i;
                    return true;
                }
            }

            Category category = CATEGORIES[selectedCategory];
            int contentX = left + SIDEBAR_WIDTH + 28;
            int cardWidth = 192;
            int cardHeight = 75;
            int cardGap = 13;
            int cardStartY = top + 118;
            for (int i = 0; i < category.modules.length; i++) {
                ModuleEntry module = category.modules[i];
                int x = contentX + (i % 2) * (cardWidth + cardGap);
                int y = cardStartY + (i / 2) * (cardHeight + 13);
                if (mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + cardHeight) {
                    if (module.ready) {
                        KoviModules.toggle(module.id);
                    }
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

    private record Category(String label, String title, ModuleEntry[] modules) {}
    private record ModuleEntry(String id, String name, String description, boolean ready) {}
}
