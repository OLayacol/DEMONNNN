package com.olayacol.darkclient.hud;

import com.olayacol.darkclient.DarkClientMod;
import com.olayacol.darkclient.input.CpsTracker;
import com.olayacol.darkclient.module.ModuleManager.ModuleEntry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class HudOverlayRenderer {
    public static void renderAll(GuiGraphics g, DeltaTracker deltaTracker, boolean editorMode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        for (ModuleEntry mod : DarkClientMod.MODULES.all()) {
            if (!mod.enabled && !editorMode) continue;
            switch (mod.id) {
                case "fps_display" -> renderBox(g, mc, mod, "FPS: " + mc.getFps(), 0xFF00E5FF);
                case "cps_display" -> renderBox(g, mc, mod, "CPS: " + CpsTracker.getLeftCps() + " | " + CpsTracker.getRightCps(), 0xFFB388FF);
                case "coords_display" -> {
                    int x = mc.player.getBlockX();
                    int y = mc.player.getBlockY();
                    int z = mc.player.getBlockZ();
                    Direction dir = mc.player.getDirection();
                    String facing = dir.getName().substring(0, 1).toUpperCase();
                    renderBox(g, mc, mod, x + ", " + y + ", " + z + " [" + facing + "]", 0xFFE6EEFF);
                }
                case "ping_display" -> {
                    int ping = 0;
                    if (mc.getConnection() != null) {
                        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                        if (info != null) ping = info.getLatency();
                    }
                    renderBox(g, mc, mod, "Ping: " + ping + "ms", 0xFF69F0AE);
                }
                case "effect_timer" -> renderEffects(g, mc, mod);
                case "armor_status" -> renderArmor(g, mc, mod);
                case "keystrokes" -> renderKeystrokes(g, mc, mod);
                case "totem_count" -> renderTotems(g, mc, mod);
                case "shield_monitor" -> renderShield(g, mc, mod);
                default -> {}
            }

            if (editorMode) {
                int border = mod.enabled ? 0xFF00E5FF : 0xFF666680;
                g.renderOutline(mod.hudX - 2, mod.hudY - 2, mod.width + 4, mod.height + 4, border);
            }
        }
    }

    private static void renderBox(GuiGraphics g, Minecraft mc, ModuleEntry mod, String text, int color) {
        int w = Math.max(mod.width, mc.font.width(text) + 10);
        mod.width = w;
        mod.height = 16;
        if (mod.background) {
            g.fill(mod.hudX, mod.hudY, mod.hudX + w, mod.hudY + 16, 0xA80B0A14);
            g.renderOutline(mod.hudX, mod.hudY, w, 16, 0xFF4B2E83);
        }
        g.drawString(mc.font, text, mod.hudX + 5, mod.hudY + 4, color, true);
    }

    private static void renderEffects(GuiGraphics g, Minecraft mc, ModuleEntry mod) {
        List<MobEffectInstance> effects = new ArrayList<>(mc.player.getActiveEffects());
        int rows = Math.max(1, Math.min(4, effects.size()));
        mod.width = 126;
        mod.height = 12 + rows * 12;
        if (mod.background) {
            g.fill(mod.hudX, mod.hudY, mod.hudX + mod.width, mod.hudY + mod.height, 0xA80B0A14);
            g.renderOutline(mod.hudX, mod.hudY, mod.width, mod.height, 0xFF4B2E83);
        }
        g.drawString(mc.font, "Effects", mod.hudX + 4, mod.hudY + 2, 0xFFB388FF, true);
        if (effects.isEmpty()) {
            g.drawString(mc.font, "None", mod.hudX + 4, mod.hudY + 14, 0xFF9090B0, false);
            return;
        }
        for (int i = 0; i < Math.min(4, effects.size()); i++) {
            MobEffectInstance eff = effects.get(i);
            int secs = Math.max(0, eff.getDuration() / 20);
            String line = eff.getEffect().value().getDisplayName().getString() + " " + (secs / 60) + ":" + String.format("%02d", secs % 60);
            g.drawString(mc.font, line, mod.hudX + 4, mod.hudY + 14 + i * 11, 0xFFFFFFFF, false);
        }
    }

    private static void renderArmor(GuiGraphics g, Minecraft mc, ModuleEntry mod) {
        mod.width = 96;
        mod.height = 72;
        if (mod.background) {
            g.fill(mod.hudX, mod.hudY, mod.hudX + mod.width, mod.hudY + mod.height, 0xA80B0A14);
            g.renderOutline(mod.hudX, mod.hudY, mod.width, mod.height, 0xFF4B2E83);
        }
        // Slots de armadura en orden visual (cabeza -> botas)
        int[] slots = {3, 2, 1, 0};
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getInventory().getItem(36 + slots[i]);
            int y = mod.hudY + 3 + i * 17;
            if (!stack.isEmpty()) {
                g.renderItem(stack, mod.hudX + 3, y - 1);
                if (stack.isDamageableItem()) {
                    int rem = stack.getMaxDamage() - stack.getDamageValue();
                    g.drawString(mc.font, String.valueOf(rem), mod.hudX + 24, y + 4, 0xFFE6EEFF, true);
                }
            }
        }
    }

    private static void renderKeystrokes(GuiGraphics g, Minecraft mc, ModuleEntry mod) {
        mod.width = 68;
        mod.height = 86;
        int x = mod.hudX;
        int y = mod.hudY;
        drawKey(g, mc, "W", x + 23, y, 20, 20, mc.options.keyUp.isDown());
        drawKey(g, mc, "A", x + 1, y + 22, 20, 20, mc.options.keyLeft.isDown());
        drawKey(g, mc, "S", x + 23, y + 22, 20, 20, mc.options.keyDown.isDown());
        drawKey(g, mc, "D", x + 45, y + 22, 20, 20, mc.options.keyRight.isDown());
        drawKey(g, mc, "LMB", x + 1, y + 44, 31, 20, mc.options.keyAttack.isDown());
        drawKey(g, mc, "RMB", x + 34, y + 44, 31, 20, mc.options.keyUse.isDown());
        drawKey(g, mc, "---", x + 1, y + 66, 64, 16, mc.options.keyJump.isDown());
    }

    private static void drawKey(GuiGraphics g, Minecraft mc, String label, int x, int y, int w, int h, boolean pressed) {
        int bg = pressed ? 0xD87B2CBF : 0xA810101E;
        int border = pressed ? 0xFF00E5FF : 0xFF3A3566;
        g.fill(x, y, x + w, y + h, bg);
        g.renderOutline(x, y, w, h, border);
        g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static void renderTotems(GuiGraphics g, Minecraft mc, ModuleEntry mod) {
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack st = mc.player.getInventory().getItem(i);
            if (st.is(Items.TOTEM_OF_UNDYING)) count += st.getCount();
        }
        mod.width = 76;
        mod.height = 18;
        if (mod.background) {
            g.fill(mod.hudX, mod.hudY, mod.hudX + mod.width, mod.hudY + mod.height, 0xA80B0A14);
            g.renderOutline(mod.hudX, mod.hudY, mod.width, mod.height, 0xFF4B2E83);
        }
        g.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), mod.hudX + 2, mod.hudY + 1);
        g.drawString(mc.font, "x" + count, mod.hudX + 24, mod.hudY + 5, 0xFFFFD54F, true);
    }

    private static void renderShield(GuiGraphics g, Minecraft mc, ModuleEntry mod) {
        boolean cooling = mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.SHIELD));
        String status = cooling ? "Shield: CD" : "Shield: READY";
        int color = cooling ? 0xFFFF5252 : 0xFF69F0AE;
        renderBox(g, mc, mod, status, color);
    }
}
