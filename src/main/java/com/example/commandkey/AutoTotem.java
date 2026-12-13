package com.example.commandkey;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Equips a totem from any player-inventory slot into the offhand when G is pressed.
 */
public final class AutoTotem {
    private static KeyBinding equipKey;

    private AutoTotem() {}

    public static void initialize() {
        equipKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.commandkey.autototem",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.commandkey"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(AutoTotem::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        while (equipKey.wasPressed()) {
            if (client.player == null || client.world == null || client.interactionManager == null
                    || client.currentScreen != null) {
                continue;
            }

            var player = client.player;
            var inventory = player.getInventory();

            // Do not disturb an item already held on the cursor.
            if (!player.currentScreenHandler.getCursorStack().isEmpty()) {
                player.sendMessage(Text.literal("§eAutoTotem: deja vacío el cursor."), true);
                continue;
            }

            if (inventory.offHand.get(0).isOf(Items.TOTEM_OF_UNDYING)) {
                player.sendMessage(Text.literal("§aAutoTotem: ya tienes un tótem equipado."), true);
                continue;
            }

            int inventoryIndex = -1;
            for (int i = 0; i < inventory.size(); i++) {
                if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    inventoryIndex = i;
                    break;
                }
            }

            if (inventoryIndex == -1) {
                player.sendMessage(Text.literal("§cAutoTotem: no tienes ningún tótem."), true);
                continue;
            }

            // PlayerScreenHandler: main inventory slots 9-35, hotbar slots 36-44,
            // and offhand slot 45. SWAP button 40 targets the offhand.
            int sourceSlot = inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId,
                    sourceSlot,
                    40,
                    SlotActionType.SWAP,
                    player
            );
            player.sendMessage(Text.literal("§aAutoTotem: tótem equipado en la mano secundaria."), true);
        }
    }
}
