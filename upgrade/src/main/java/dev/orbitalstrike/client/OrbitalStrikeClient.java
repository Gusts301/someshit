package dev.orbitalstrike.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Registers the O key owner panel. */
public final class OrbitalStrikeClient implements ClientModInitializer {
    private static KeyMapping openPanel;

    @Override
    public void onInitializeClient() {
        openPanel = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.orbitalstrike.open_admin",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.orbitalstrike"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.consumeClick()) {
                if (client.player == null) continue;
                if (!"Egl53110".equals(client.player.getGameProfile().name())) {
                    client.player.displayClientMessage(Component.literal("Orbital admin panel is owner-only."), true);
                    continue;
                }
                if (client.screen instanceof OrbitalAdminScreen) client.setScreen(null);
                else if (client.screen == null) client.setScreen(new OrbitalAdminScreen());
            }
        });
    }
}
