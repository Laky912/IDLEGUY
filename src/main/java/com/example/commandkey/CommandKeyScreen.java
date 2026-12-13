package com.example.commandkey;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class CommandKeyScreen extends Screen {
    private TextFieldWidget commandField;
    private TextFieldWidget keyField;
    private int editing = -1;
    private String status = "";

    public CommandKeyScreen() { super(Text.literal("CommandKey")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        commandField = new TextFieldWidget(textRenderer, left, 48, 205, 20, Text.literal("Comando"));
        commandField.setMaxLength(256);
        commandField.setPlaceholder(Text.literal("/spawn"));
        keyField = new TextFieldWidget(textRenderer, left + 212, 48, 48, 20, Text.literal("Tecla"));
        keyField.setMaxLength(8);
        keyField.setPlaceholder(Text.literal("O"));
        addDrawableChild(commandField);
        addDrawableChild(keyField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Guardar"), button -> saveEntry())
                .dimensions(left, 74, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Limpiar"), button -> clearForm())
                .dimensions(left + 106, 74, 100, 20).build());

        int visible = Math.min(CommandKey.COMMANDS.size(), 6);
        for (int i = 0; i < visible; i++) {
            final int index = i;
            int y = 112 + i * 21;
            addDrawableChild(ButtonWidget.builder(Text.literal("Editar"), button -> edit(index))
                    .dimensions(left + 174, y, 55, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Borrar"), button -> {
                CommandKey.COMMANDS.remove(index);
                CommandKey.save();
                clearAndRebuild();
            }).dimensions(left + 232, y, 55, 18).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(CommandKey.COMMANDS.get(i).enabled ? "ON" : "OFF"), button -> {
                CommandKey.COMMANDS.get(index).enabled = !CommandKey.COMMANDS.get(index).enabled;
                CommandKey.save();
                clearAndRebuild();
            }).dimensions(left + 116, y, 52, 18).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close())
                .dimensions(left + 190, this.height - 30, 100, 20).build());
    }

    private void saveEntry() {
        String command = commandField.getText().trim();
        String key = keyField.getText().trim().toUpperCase();
        if (command.isEmpty() || key.isEmpty()) {
            status = "Escribe un comando y una tecla.";
            return;
        }
        if (CommandKey.keyCode(key) < 0) {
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
        commandField.setText(entry.command);
        keyField.setText(entry.key);
        status = "Editando comando " + (index + 1);
    }

    private void clearForm() {
        editing = -1;
        commandField.setText("");
        keyField.setText("");
        status = "";
    }

    private void clearAndRebuild() {
        clearChildren();
        init();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        int left = this.width / 2 - 150;
        context.drawCenteredTextWithShadow(textRenderer, "CommandKey", this.width / 2, 16, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "Comando", left, 36, 0xB8B8B8);
        context.drawTextWithShadow(textRenderer, "Tecla", left + 212, 36, 0xB8B8B8);
        context.drawTextWithShadow(textRenderer, "Tus comandos (máximo 6 visibles)", left, 101, 0xFFFFFF);
        for (int i = 0; i < Math.min(CommandKey.COMMANDS.size(), 6); i++) {
            CommandKey.CommandEntry entry = CommandKey.COMMANDS.get(i);
            int y = 117 + i * 21;
            String line = entry.command + "  [" + entry.key + "]";
            context.drawTextWithShadow(textRenderer, line, left, y, entry.enabled ? 0xE0E0E0 : 0x777777);
        }
        if (!status.isEmpty()) context.drawCenteredTextWithShadow(textRenderer, status, this.width / 2, this.height - 42, 0xFFFF55);
        context.drawTextWithShadow(textRenderer, "Abrir este menú: J (configurable en Controles)", 8, this.height - 12, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() { return false; }
}
