package dev.kovi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.util.Mth;

public final class KoviModules {
    public static boolean hudEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean fpsEnabled = true;

    public static boolean killAura = false;
    public static boolean autoClicker = false;
    public static boolean aimAssist = false;

    public static boolean sprint = false;
    public static boolean speed = false;

    public static boolean playerEsp = false;
    public static boolean tracers = false;
    public static boolean fullbright = false;
    public static boolean autoTotem = false;
    public static boolean chestStealer = false;
    private static int chestStealerDelay = 0;

    private static double previousGamma = 1.0;
    private static boolean gammaWasSaved = false;
    private static boolean previousFullbright = false;

    private KoviModules() {}

    public static void onTick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) {
            return;
        }

        updateFullbright(client);
        updateEsp(client);

        Player target = findTarget(client, killAura ? 4.5 : 5.0);
        if (aimAssist && target != null) {
            aimAt(client.player, target, 0.18F);
        }

        if (killAura && target != null) {
            aimAt(client.player, target, 1.0F);
            if (client.player.getAttackStrengthScale(0.5F) >= 0.92F) {
                client.gameMode.attack(client.player, target);
                client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
        }

        if (autoClicker && client.options.keyAttack.isDown()
                && client.hitResult instanceof EntityHitResult hit) {
            Entity entity = hit.getEntity();
            if (entity instanceof net.minecraft.world.entity.LivingEntity
                    && entity.isAlive()
                    && client.player.getAttackStrengthScale(0.5F) >= 0.92F) {
                client.gameMode.attack(client.player, entity);
                client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
        }

        if (sprint && client.player.input.hasForwardImpulse() && !client.player.isCrouching()) {
            client.player.setSprinting(true);
        }

        if (autoTotem) {
            equipTotem(client);
        }

        if (chestStealer && client.player.containerMenu instanceof ChestMenu) {
            stealChestItems(client);
        }

        if (speed && client.player.isSprinting() && client.player.onGround()) {
            var velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(velocity.x * 1.025, velocity.y, velocity.z * 1.025);
        }
    }

    private static void equipTotem(Minecraft client) {
        Inventory inventory = client.player.getInventory();
        if (inventory.getItem(Inventory.SLOT_OFFHAND).is(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        for (int inventorySlot = 0; inventorySlot < 36; inventorySlot++) {
            if (inventory.getItem(inventorySlot).is(Items.TOTEM_OF_UNDYING)) {
                int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
                client.gameMode.handleInventoryMouseClick(
                        client.player.inventoryMenu.containerId,
                        menuSlot,
                        40,
                        ClickType.SWAP,
                        client.player
                );
                return;
            }
        }
    }

    private static void stealChestItems(Minecraft client) {
        if (chestStealerDelay > 0) {
            chestStealerDelay--;
            return;
        }

        var menu = client.player.containerMenu;
        int containerSlots = Math.max(0, menu.slots.size() - 36);
        for (int slot = 0; slot < containerSlots; slot++) {
            if (menu.slots.get(slot).hasItem()) {
                client.gameMode.handleInventoryMouseClick(
                        menu.containerId,
                        slot,
                        0,
                        ClickType.QUICK_MOVE,
                        client.player
                );
                chestStealerDelay = 2;
                return;
            }
        }
        chestStealerDelay = 4;
    }

    private static Player findTarget(Minecraft client, double range) {
        Player best = null;
        double bestDistance = range;
        for (Player candidate : client.level.players()) {
            if (candidate == client.player || !candidate.isAlive() || candidate.isSpectator()) {
                continue;
            }
            double distance = client.player.distanceTo(candidate);
            if (distance < bestDistance && client.player.hasLineOfSight(candidate)) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static void aimAt(Player player, Entity target, float strength) {
        double dx = target.getX() - player.getX();
        double dy = target.getEyeY() - player.getEyeY();
        double dz = target.getZ() - player.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float targetPitch = (float) (-Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        float yawDelta = Mth.wrapDegrees(targetYaw - player.getYRot());
        float pitchDelta = targetPitch - player.getXRot();

        player.setYRot(player.getYRot() + yawDelta * strength);
        player.setXRot(Mth.clamp(player.getXRot() + pitchDelta * strength, -90.0F, 90.0F));
    }

    private static void updateEsp(Minecraft client) {
        for (Player player : client.level.players()) {
            if (player != client.player) {
                player.setGlowingTag(playerEsp);
            }
        }
    }

    private static void updateFullbright(Minecraft client) {
        if (fullbright && !previousFullbright) {
            previousGamma = client.options.gamma().get();
            gammaWasSaved = true;
            client.options.gamma().set(1.0);
        } else if (!fullbright && previousFullbright && gammaWasSaved) {
            client.options.gamma().set(previousGamma);
            gammaWasSaved = false;
        }
        previousFullbright = fullbright;
        if (fullbright) {
            client.options.gamma().set(1.0);
        }
    }

    public static boolean isEnabled(String id) {
        return switch (id) {
            case "hud" -> hudEnabled;
            case "coords" -> coordinatesEnabled;
            case "fps" -> fpsEnabled;
            case "killaura" -> killAura;
            case "autoclicker" -> autoClicker;
            case "aimassist" -> aimAssist;
            case "sprint" -> sprint;
            case "speed" -> speed;
            case "esp" -> playerEsp;
            case "tracers" -> tracers;
            case "fullbright" -> fullbright;
            case "autototem" -> autoTotem;
            case "cheststealer" -> chestStealer;
            default -> false;
        };
    }

    public static void toggle(String id) {
        switch (id) {
            case "hud" -> hudEnabled = !hudEnabled;
            case "coords" -> coordinatesEnabled = !coordinatesEnabled;
            case "fps" -> fpsEnabled = !fpsEnabled;
            case "killaura" -> killAura = !killAura;
            case "autoclicker" -> autoClicker = !autoClicker;
            case "aimassist" -> aimAssist = !aimAssist;
            case "sprint" -> sprint = !sprint;
            case "speed" -> speed = !speed;
            case "esp" -> playerEsp = !playerEsp;
            case "tracers" -> tracers = !tracers;
            case "fullbright" -> fullbright = !fullbright;
            case "autototem" -> autoTotem = !autoTotem;
            case "cheststealer" -> chestStealer = !chestStealer;
        }
    }
}
