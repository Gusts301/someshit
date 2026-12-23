package dev.orbitalstrike.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Registers the O key owner panel. */
public final class OrbitalStrikeClient implements ClientModInitializer {
    private static KeyMapping openPanel;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("orbitalstrike", "admin"));
        openPanel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.orbitalstrike.open_admin",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_O,
                category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.consumeClick()) {
                if (client.player == null) continue;
                if (!"Egl53110".equals(client.player.getGameProfile().name())) continue;
                if (client.gui.screen() instanceof OrbitalAdminScreen) client.gui.setScreen(null);
                else if (client.gui.screen() == null) client.gui.setScreen(new OrbitalAdminScreen());
            }
        });
    }
}
