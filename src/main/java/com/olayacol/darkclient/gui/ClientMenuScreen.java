package com.olayacol.darkclient.gui;

import com.olayacol.darkclient.DarkClientMod;
import com.olayacol.darkclient.config.ClientConfig;
import com.olayacol.darkclient.module.ModuleManager.Category;
import com.olayacol.darkclient.module.ModuleManager.ModuleEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ClientMenuScreen extends Screen {
    private Category selectedCategory = Category.ALL;
    private String searchQuery = "";
    private EditBox searchBox;

    public ClientMenuScreen() {
        super(Component.literal("DarkClient Menu"));
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int panelW = Math.min(580, this.width - 36);
        int panelH = Math.min(340, this.height - 36);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        searchBox = new EditBox(this.font, left + 145, top + 12, 160, 20, Component.literal("Search..."));
        searchBox.setValue(searchQuery);
        searchBox.setResponder(q -> {
            searchQuery = q;
            rebuildCards(left, top, panelW, panelH);
        });
        this.addRenderableWidget(searchBox);

        this.addRenderableWidget(Button.builder(Component.literal("Edit HUD"), btn ->
                this.minecraft.setScreen(new HudEditorScreen(this)))
                .bounds(left + panelW - 118, top + 11, 78, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
            ClientConfig.save(DarkClientMod.MODULES);
            this.onClose();
        }).bounds(left + panelW - 32, top + 11, 22, 22).build());

        int catY = top + 48;
        for (Category cat : Category.values()) {
            Category c = cat;
            this.addRenderableWidget(Button.builder(Component.literal(c.name()), btn -> {
                selectedCategory = c;
                this.init();
            }).bounds(left + 12, catY, 92, 22).build());
            catY += 28;
        }

        rebuildCards(left, top, panelW, panelH);
    }

    private void rebuildCards(int left, int top, int panelW, int panelH) {
        this.children().removeIf(w -> w instanceof Button b && b.getMessage().getString().contains("["));
        this.renderables.removeIf(r -> r instanceof Button b && b.getMessage().getString().contains("["));

        List<ModuleEntry> filtered = DarkClientMod.MODULES.all().stream()
                .filter(m -> selectedCategory == Category.ALL || m.category == selectedCategory)
                .filter(m -> searchQuery.isBlank()
                        || m.name.toLowerCase().contains(searchQuery.toLowerCase())
                        || m.description.toLowerCase().contains(searchQuery.toLowerCase()))
                .toList();

        int startX = left + 116;
        int startY = top + 48;
        int cardW = (panelW - 138) / 3;
        int cardH = 66;
        int gap = 8;

        for (int i = 0; i < filtered.size(); i++) {
            ModuleEntry mod = filtered.get(i);
            int col = i % 3;
            int row = i / 3;
            if (startY + row * (cardH + gap) + cardH > top + panelH - 8) break;
            int cx = startX + col * (cardW + gap);
            int cy = startY + row * (cardH + gap);

            String label = mod.name + (mod.enabled ? " [ON]" : " [OFF]");
            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                mod.enabled = !mod.enabled;
                ClientConfig.save(DarkClientMod.MODULES);
                btn.setMessage(Component.literal(mod.name + (mod.enabled ? " [ON]" : " [OFF]")));
            }).bounds(cx + 4, cy + 38, cardW - 10, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelW = Math.min(580, this.width - 36);
        int panelH = Math.min(340, this.height - 36);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        graphics.fill(0, 0, this.width, this.height, 0x6605040C);
        graphics.fill(left, top, left + panelW, top + panelH, 0xEC0B0A14);
        graphics.renderOutline(left, top, panelW, panelH, 0xFF00E5FF);

        graphics.drawString(this.font, "DARK CLIENT", left + 14, top + 16, 0xFF00E5FF, true);
        graphics.drawString(this.font, DarkClientMod.MODULES.all().size() + " mods", left + 314, top + 16, 0xFFB388FF, false);

        List<ModuleEntry> filtered = DarkClientMod.MODULES.all().stream()
                .filter(m -> selectedCategory == Category.ALL || m.category == selectedCategory)
                .filter(m -> searchQuery.isBlank()
                        || m.name.toLowerCase().contains(searchQuery.toLowerCase())
                        || m.description.toLowerCase().contains(searchQuery.toLowerCase()))
                .toList();

        int startX = left + 116;
        int startY = top + 48;
        int cardW = (panelW - 138) / 3;
        int cardH = 66;
        int gap = 8;

        for (int i = 0; i < filtered.size(); i++) {
            ModuleEntry mod = filtered.get(i);
            int col = i % 3;
            int row = i / 3;
            if (startY + row * (cardH + gap) + cardH > top + panelH - 8) break;
            int cx = startX + col * (cardW + gap);
            int cy = startY + row * (cardH + gap);

            graphics.fill(cx, cy, cx + cardW, cy + cardH, 0xC8141226);
            graphics.renderOutline(cx, cy, cardW, cardH, mod.enabled ? 0xFF7B2CBF : 0xFF343058);
            graphics.drawString(this.font, mod.name, cx + 6, cy + 6, 0xFFFFFFFF, true);
            graphics.drawString(this.font, mod.description, cx + 6, cy + 19, 0xFFB8B5D8, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
