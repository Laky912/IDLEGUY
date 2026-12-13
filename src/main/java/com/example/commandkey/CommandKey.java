package com.example.commandkey;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CommandKey implements ClientModInitializer {
    public static final List<CommandEntry> COMMANDS = new ArrayList<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("commandkey.json");
    private static KeyMapping openMenu;
    private static final List<Boolean> WAS_DOWN = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        load();
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.commandkey.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.gui.setScreen(new CommandKeyScreen());
            }
            if (client.player == null || client.level == null || client.screen != null) {
                WAS_DOWN.clear();
                return;
            }
            long window = client.getWindow().getWindow();
            while (WAS_DOWN.size() < COMMANDS.size()) WAS_DOWN.add(false);
            for (int i = 0; i < COMMANDS.size(); i++) {
                CommandEntry entry = COMMANDS.get(i);
                int code = keyCode(entry.key);
                boolean down = code != GLFW.GLFW_KEY_UNKNOWN && GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
                if (down && !WAS_DOWN.get(i) && entry.enabled) {
                    String command = entry.command.trim();
                    if (command.startsWith("/")) command = command.substring(1);
                    if (!command.isBlank()) client.player.connection.sendCommand(command);
                }
                WAS_DOWN.set(i, down);
            }
        });
    }

    public static int keyCode(String key) {
        if (key == null || key.isBlank()) return GLFW.GLFW_KEY_UNKNOWN;
        String normalized = key.trim().toUpperCase();
        if (normalized.length() == 1) {
            char c = normalized.charAt(0);
            if (c >= 'A' && c <= 'Z') return GLFW.GLFW_KEY_A + (c - 'A');
            if (c >= '0' && c <= '9') return GLFW.GLFW_KEY_0 + (c - '0');
        }
        if (normalized.matches("F([1-9]|1[0-2])")) return GLFW.GLFW_KEY_F1 + Integer.parseInt(normalized.substring(1)) - 1;
        return switch (normalized) {
            case "SPACE" -> GLFW.GLFW_KEY_SPACE;
            case "ENTER" -> GLFW.GLFW_KEY_ENTER;
            case "TAB" -> GLFW.GLFW_KEY_TAB;
            case "RSHIFT" -> GLFW.GLFW_KEY_RIGHT_SHIFT;
            case "LSHIFT" -> GLFW.GLFW_KEY_LEFT_SHIFT;
            case "RCTRL" -> GLFW.GLFW_KEY_RIGHT_CONTROL;
            case "LCTRL" -> GLFW.GLFW_KEY_LEFT_CONTROL;
            case "ALT" -> GLFW.GLFW_KEY_LEFT_ALT;
            default -> GLFW.GLFW_KEY_UNKNOWN;
        };
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            JsonArray array = new JsonArray();
            for (CommandEntry entry : COMMANDS) array.add(GSON.toJsonTree(entry));
            Files.writeString(CONFIG, GSON.toJson(array));
        } catch (IOException exception) {
            exception.printStackTrace();
        }
        WAS_DOWN.clear();
    }

    private static void load() {
        try {
            if (!Files.exists(CONFIG)) return;
            JsonElement parsed = JsonParser.parseString(Files.readString(CONFIG));
            if (parsed.isJsonArray()) {
                for (JsonElement element : parsed.getAsJsonArray()) {
                    CommandEntry entry = GSON.fromJson(element, CommandEntry.class);
                    if (entry != null && entry.command != null && entry.key != null) COMMANDS.add(entry);
                }
            }
        } catch (Exception exception) {
            System.err.println("[CommandKey] No se pudo cargar la configuración: " + exception.getMessage());
        }
    }

    public static class CommandEntry {
        public String command;
        public String key;
        public boolean enabled = true;
        public CommandEntry(String command, String key) { this.command = command; this.key = key; }
    }
}
