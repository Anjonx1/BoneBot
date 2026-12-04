package dev.bonebot;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * BoneBot starter for Fabric 1.21.11.
 *
 * Important: the shop's slot IDs and the server's DropAll control are not
 * discoverable from the old screen coordinates. Set the slot IDs below after
 * inspecting the shop GUI. -1 means "not configured" and safely pauses.
 */
public final class BoneBotClient implements ClientModInitializer {
    private static final String MOD_ID = "bonebot";

    // ---- CONFIGURATION: fill these in after identifying the shop slot IDs ----
    // Slot IDs are the numbered slots in the open handled screen, NOT screen pixels.
    private static final int BONE_CATEGORY_SLOT = -1;
    private static final int BUY_MORE_SLOT = -1;
    private static final int BUY_36_STACKS_SLOT = -1;

    // Delay values are client ticks (20 ticks = about 1 second).
    private static final int SHOP_OPEN_TICKS = 18;
    private static final int MENU_TICKS = 8;
    private static final int PURCHASE_TICKS = 12;
    private static final int BETWEEN_CYCLES_TICKS = 10;

    private static final KeyMapping START_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyMapping(
            "key.bonebot.start",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F6,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "controls"))
        )
    );

    private static final KeyMapping STOP_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyMapping(
            "key.bonebot.stop",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "controls"))
        )
    );

    private enum Step {
        IDLE, WAIT_SHOP, CLICK_BONE, WAIT_BONE_MENU,
        CLICK_BUY_MORE, WAIT_BUY_MENU, CLICK_BUY_36,
        WAIT_PURCHASE, CLOSE_SHOP, WAIT_NEXT
    }

    private static boolean running = false;
    private static Step step = Step.IDLE;
    private static int ticks = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (START_KEY.consumeClick()) start(client);
            while (STOP_KEY.consumeClick()) stop(client, "Stopped.");

            if (!running || client.player == null || client.getConnection() == null) return;

            // Stop if the player disconnects or the configured workflow cannot proceed.
            if (BONE_CATEGORY_SLOT < 0 || BUY_MORE_SLOT < 0 || BUY_36_STACKS_SLOT < 0) {
                stop(client, "Setup required: configure the three shop slot IDs in BoneBotClient.java.");
                return;
            }

            if (ticks > 0) {
                ticks--;
                return;
            }

            switch (step) {
                case WAIT_SHOP -> {
                    if (client.player.containerMenu == client.player.inventoryMenu) {
                        ticks = 2;
                    } else {
                        step = Step.CLICK_BONE;
                    }
                }
                case CLICK_BONE -> {
                    clickSlot(client, BONE_CATEGORY_SLOT);
                    step = Step.WAIT_BONE_MENU;
                    ticks = MENU_TICKS;
                }
                case WAIT_BONE_MENU -> {
                    step = Step.CLICK_BUY_MORE;
                }
                case CLICK_BUY_MORE -> {
                    clickSlot(client, BUY_MORE_SLOT);
                    step = Step.WAIT_BUY_MENU;
                    ticks = MENU_TICKS;
                }
                case WAIT_BUY_MENU -> {
                    step = Step.CLICK_BUY_36;
                }
                case CLICK_BUY_36 -> {
                    clickSlot(client, BUY_36_STACKS_SLOT);
                    step = Step.WAIT_PURCHASE;
                    ticks = PURCHASE_TICKS;
                }
                case WAIT_PURCHASE -> {
                    step = Step.CLOSE_SHOP;
                }
                case CLOSE_SHOP -> {
                    client.player.closeContainer();
                    step = Step.WAIT_NEXT;
                    ticks = BETWEEN_CYCLES_TICKS;
                }
                case WAIT_NEXT -> {
                    // DropAll is server/plugin-specific. Do not guess a slot or button.
                    stop(client, "Shop purchase step finished. DropAll needs its actual GUI control/slot ID.");
                }
                default -> stop(client, "Unexpected state; stopped safely.");
            }
        });
    }

    private static void start(Minecraft client) {
        if (client.player == null || client.getConnection() == null) {
            return;
        }
        if (BONE_CATEGORY_SLOT < 0 || BUY_MORE_SLOT < 0 || BUY_36_STACKS_SLOT < 0) {
            message(client, "Set the three shop slot IDs in BoneBotClient.java before starting.");
            return;
        }
        running = true;
        step = Step.WAIT_SHOP;
        ticks = SHOP_OPEN_TICKS;
        client.getConnection().sendChatCommand("shop mobdrops");
        message(client, "BoneBot started. Press F7 to stop.");
    }

    private static void stop(Minecraft client, String reason) {
        running = false;
        step = Step.IDLE;
        ticks = 0;
        message(client, "BoneBot: " + reason);
    }

    private static void clickSlot(Minecraft client, int slotId) {
        if (client.player == null || client.gameMode == null) {
            stop(client, "No active player or interaction manager.");
            return;
        }
        var handler = client.player.containerMenu;
        if (slotId < 0 || slotId >= handler.slots.size()) {
            stop(client, "Slot ID is outside the currently open menu. Check the slot number.");
            return;
        }
        client.gameMode.handleInventoryMouseClick(
            handler.containerId,
            slotId,
            0,
            net.minecraft.world.inventory.ClickType.PICKUP,
            client.player
        );
    }

    private static void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(text), false);
        }
    }
}
