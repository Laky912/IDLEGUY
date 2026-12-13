package com.example.commandkey;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CommandKeyScreen extends Screen {
    private EditBox commandField;
    private EditBox keyField;
    private int editing = -1;
    private String status = "";

    public CommandKeyScreen() { super(Component.literal("CommandKey")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        commandField = new EditBox(font, left, 48, 205, 20, Component.literal("Comando"));
        commandField.setMaxLength(256);
        commandField.setHint(Component.literal("/spawn"));
        keyField = new EditBox(font, left + 212, 48, 48, 20, Component.literal("Tecla"));
        keyField.setMaxLength(8);
        keyField.setHint(Component.literal("O"));
        addRenderableWidget(commandField);
        addRenderableWidget(keyField);
        addRenderableWidget(Button.builder(Component.literal("Guardar"), button -> saveEntry())
                .bounds(left, 74, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Limpiar"), button -> clearForm())
                .bounds(left + 106, 74, 100, 20).build());

        int visible = Math.min(CommandKey.COMMANDS.size(), 6);
        for (int i = 0; i < visible; i++) {
            final int index = i;
            int y = 112 + i * 21;
            addRenderableWidget(Button.builder(Component.literal("Editar"), button -> edit(index))
                    .bounds(left + 174, y, 55, 18).build());
            addRenderableWidget(Button.builder(Component.literal("Borrar"), button -> {
                CommandKey.COMMANDS.remove(index);
                CommandKey.save();
                clearAndRebuild();
            }).bounds(left + 232, y, 55, 18).build());
            addRenderableWidget(Button.builder(Component.literal(CommandKey.COMMANDS.get(i).enabled ? "ON" : "OFF"), button -> {
                CommandKey.COMMANDS.get(index).enabled = !CommandKey.COMMANDS.get(index).enabled;
                CommandKey.save();
                clearAndRebuild();
            }).bounds(left + 116, y, 52, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Cerrar"), button -> onClose())
                .bounds(left + 190, this.height - 30, 100, 20).build());
    }

    private void saveEntry() {
        String command = commandField.getValue().trim();
        String key = keyField.getValue().trim().toUpperCase();
        if (command.isEmpty() || key.isEmpty()) {
            status = "Escribe un comando y una tecla.";
            return;
        }
        if (CommandKey.keyCode(key) == org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN) {
            status = "Tecla no reconocida. Usa letras, números o F1-F12.";
            return;
        }
        if (editing >= 0 && editing < CommandKey.COMMANDS.size()) {
            CommandKey.CommandEntry entry = CommandKey.COMMANDS.get(editing);
            entry.command = command;
            entry.key = key;
            entry.enabled = true;
        } else {
            CommandKey.COMMANDS.add(new CommandKey.CommandEntry(command, key));
        }
        CommandKey.save();
        status = "Guardado.";
        editing = -1;
        clearAndRebuild();
    }

    private void edit(int index) {
        CommandKey.CommandEntry entry = CommandKey.COMMANDS.get(index);
        editing = index;
        commandField.setValue(entry.command);
        keyField.setValue(entry.key);
        status = "Editando comando " + (index + 1);
    }

    private void clearForm() {
        editing = -1;
        commandField.setValue("");
        keyField.setValue("");
        status = "";
    }

    private void clearAndRebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
