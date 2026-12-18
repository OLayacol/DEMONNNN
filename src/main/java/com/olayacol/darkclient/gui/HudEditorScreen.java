package com.olayacol.darkclient.gui;

import com.olayacol.darkclient.DarkClientMod;
import com.olayacol.darkclient.config.ClientConfig;
import com.olayacol.darkclient.hud.HudOverlayRenderer;
import com.olayacol.darkclient.module.ModuleManager.ModuleEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private ModuleEntry dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Edit HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Save & Exit"), btn -> {
            ClientConfig.save(DarkClientMod.MODULES);
            this.minecraft.setScreen(parent);
        }).bounds(this.width / 2 - 48, this.height - 34, 96, 22).build());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x();
        int my = (int) event.y();
        for (ModuleEntry mod : DarkClientMod.MODULES.all()) {
            if (mx >= mod.hudX - 2 && mx <= mod.hudX + mod.width + 2
                    && my >= mod.hudY - 2 && my <= mod.hudY + mod.height + 2) {
                dragging = mod;
                dragOffsetX = mx - mod.hudX;
                dragOffsetY = my - mod.hudY;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            int rawX = (int) event.x() - dragOffsetX;
            int rawY = (int) event.y() - dragOffsetY;
            // Snapping cada 4px para alinear HUDs limpio
            dragging.hudX = Math.max(0, Math.min(this.width - dragging.width, (rawX / 4) * 4));
            dragging.hudY = Math.max(0, Math.min(this.height - dragging.height, (rawY / 4) * 4));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x55090814);
        HudOverlayRenderer.renderAll(graphics, this.minecraft.getDeltaTracker(), true);
        graphics.drawCenteredString(this.font, "Drag HUD elements - Snapping 4px", this.width / 2, 14, 0xFF00E5FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
