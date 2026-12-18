package com.olayacol.darkclient;

import com.mojang.blaze3d.platform.InputConstants;
import com.olayacol.darkclient.config.ClientConfig;
import com.olayacol.darkclient.gui.ClientMenuScreen;
import com.olayacol.darkclient.hud.HudOverlayRenderer;
import com.olayacol.darkclient.input.CpsTracker;
import com.olayacol.darkclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DarkClientMod implements ClientModInitializer {
    public static final String MOD_ID = "darkclient";
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyMapping openMenuKey;
    private static boolean prevLeftDown = false;
    private static boolean prevRightDown = false;

    @Override
    public void onInitializeClient() {
        ClientConfig.load(MODULES);

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.darkclient.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "hud_overlay"),
                (graphics, deltaTracker) -> HudOverlayRenderer.renderAll(graphics, deltaTracker, false)
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ClientMenuScreen());
                }
            }

            if (client.player != null && client.screen == null) {
                boolean leftDown = client.options.keyAttack.isDown();
                boolean rightDown = client.options.keyUse.isDown();
                if (leftDown && !prevLeftDown) CpsTracker.recordLeft();
                if (rightDown && !prevRightDown) CpsTracker.recordRight();
                prevLeftDown = leftDown;
                prevRightDown = rightDown;
            }
        });
    }
}
