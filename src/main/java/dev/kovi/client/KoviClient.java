package dev.kovi.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class KoviClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("kovi", "main")
    );

    private static final KeyMapping OPEN_GUI = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.kovi.open_gui",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_RIGHT_SHIFT,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        KoviWorldRender.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KoviModules.onTick(client);
            while (OPEN_GUI.consumeClick()) {
                if (client.screen instanceof KoviClickGui) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new KoviClickGui());
                }
            }
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("kovi", "client_hud"),
                KoviClient::renderHud
        );

        System.out.println("[KOVI CLIENT] Initialized. Press RIGHT SHIFT to open ClickGUI.");
    }

    private static void renderHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !KoviModules.hudEnabled) return;

        int y = 8;
        if (KoviModules.coordinatesEnabled) {
            var pos = client.player.position();
            String coords = String.format("XYZ  %.1f  %.1f  %.1f", pos.x, pos.y, pos.z);
            drawHudLine(graphics, coords, 8, y);
            y += 14;
        }

        if (KoviModules.fpsEnabled) {
            drawHudLine(graphics, "FPS  " + client.getFps(), 8, y);
        }
    }

    private static void drawHudLine(GuiGraphics graphics, String text, int x, int y) {
        int width = Minecraft.getInstance().font.width(text);
        graphics.fill(x - 4, y - 3, x + width + 5, y + 11, 0xA817192B);
        graphics.fill(x - 4, y - 3, x - 2, y + 11, 0xFF8174FF);
        graphics.drawString(Minecraft.getInstance().font, text, x, y, 0xFFF2F0FF, true);
    }
}
