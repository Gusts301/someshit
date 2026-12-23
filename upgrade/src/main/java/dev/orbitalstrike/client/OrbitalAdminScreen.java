package dev.orbitalstrike.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Owner-only local control panel. The server independently authenticates every request. */
public final class OrbitalAdminScreen extends Screen {
    private EditBox command;

    public OrbitalAdminScreen() {
        super(Component.literal("Orbital Strike Control"));
    }

    private void send(String commandText) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.connection.sendCommand("orbitalstrike exec " + commandText);
    }

    private void adjust(String setting, int amount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.connection.sendCommand("orbitalstrike adjust " + setting + " " + amount);
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int y = this.height / 2 - 145;
        addRenderableWidget(Button.builder(Component.literal("Toggle flight"), b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) mc.player.connection.sendCommand("orbitalstrike flight");
        }).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("NUKE radius +2"), b -> adjust("nuke-radius", 2)).bounds(left + 155, y, 145, 20).build());
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("NUKE radius -2"), b -> adjust("nuke-radius", -2)).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("NUKE damage +100"), b -> adjust("nuke-damage", 100)).bounds(left + 155, y, 145, 20).build());
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("NUKE damage -100"), b -> adjust("nuke-damage", -100)).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("STAB radius +1"), b -> adjust("stab-radius", 1)).bounds(left + 155, y, 145, 20).build());
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("STAB radius -1"), b -> adjust("stab-radius", -1)).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("STAB damage +100"), b -> adjust("stab-damage", 100)).bounds(left + 155, y, 145, 20).build());
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("STAB damage -100"), b -> adjust("stab-damage", -100)).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Range +32"), b -> adjust("range", 32)).bounds(left + 155, y, 145, 20).build());
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("Give controller"), b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) mc.player.connection.sendCommand("orbitalstrike exec give " + mc.player.getGameProfile().name());
        }).bounds(left, y, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(left + 155, y, 145, 20).build());
        y += 30;
        command = new EditBox(font, left, y, 300, 20, Component.literal("Server command"));
        command.setHint(Component.literal("e.g. op Player, ban Player, give ..."));
        addRenderableWidget(command);
        y += 25;
        addRenderableWidget(Button.builder(Component.literal("Run as server admin"), b -> {
            String value = command.getValue().trim();
            if (!value.isEmpty() && !value.startsWith("/")) send(value);
        }).bounds(left, y, 300, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 170, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Owner access: Egl53110 | server validates all actions"),
                width / 2, height / 2 + 105, 0xFFFFAA55);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
