package com.example.autototem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class AutoTotem implements ClientModInitializer {
    private static KeyBinding activateKey;

    @Override
    public void onInitializeClient() {
        activateKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autototem.activate",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.autototem"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (activateKey.wasPressed()) {
                if (client.player == null || client.interactionManager == null) return;
                if (client.currentScreen != null) {
                    client.player.sendMessage(Text.literal("Cierra el inventario antes de usar AutoTotem."), true);
                    return;
                }

                var player = client.player;
                if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                    player.sendMessage(Text.literal("Ya tienes un tótem equipado."), true);
                    return;
                }
                if (!player.currentScreenHandler.getCursorStack().isEmpty()) {
                    player.sendMessage(Text.literal("Deja libre el cursor para usar AutoTotem."), true);
                    return;
                }

                for (int i = 0; i < 36; i++) {
                    if (player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                        int slotId = i < 9 ? 36 + i : i;
                        client.interactionManager.clickSlot(
                                player.currentScreenHandler.syncId,
                                slotId,
                                40,
                                SlotActionType.SWAP,
                                player
                        );
                        player.sendMessage(Text.literal("Tótem equipado en la mano secundaria."), true);
                        return;
                    }
                }
                player.sendMessage(Text.literal("No tienes ningún tótem en el inventario."), true);
            }
        });
    }
}
