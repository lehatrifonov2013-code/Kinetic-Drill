package com.kinetic.kineticdrill.client;

import com.kinetic.kineticdrill.menu.KineticAltarMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.enchantment.Enchantment;

public class KineticAltarScreen extends AbstractContainerScreen<KineticAltarMenu> {

    public KineticAltarScreen(KineticAltarMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Фон окна в стиле интерфейса Minecraft
        gfx.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        gfx.renderOutline(x, y, this.imageWidth, this.imageHeight, 0xFF373737);

        // Рамки двух входных слотов (Предмет + Катализатор)
        drawSlotBox(gfx, x + 14, y + 25);
        drawSlotBox(gfx, x + 34, y + 25);

        // 3 кнопки зачарований справа (как в столе зачарований)
        for (int i = 0; i < 3; i++) {
            int btnX = x + 60;
            int btnY = y + 14 + i * 19;
            int btnW = 108;
            int btnH = 19;

            boolean active = this.menu.enchantIds[i] >= 0;
            boolean hovered = active && mouseX >= btnX && mouseX < btnX + btnW && mouseY >= btnY && mouseY < btnY + btnH;

            int bgColor = !active ? 0xFF555555 : (hovered ? 0xFF4A6B82 : 0xFF2D4354);
            gfx.fill(btnX, btnY, btnX + btnW, btnY + btnH - 1, bgColor);
            gfx.renderOutline(btnX, btnY, btnW, btnH - 1, 0xFF1A1A1A);

            if (active && this.minecraft != null && this.minecraft.level != null) {
                var registry = this.minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                var holderOpt = registry.get(this.menu.enchantIds[i]);
                if (holderOpt.isPresent()) {
                    Component name = Enchantment.getFullname(holderOpt.get(), this.menu.enchantLevels[i]);
                    gfx.drawString(this.font, name, btnX + 4, btnY + 5, hovered ? 0xFFFF80 : 0xFFFFFF, true);
                }
                String costStr = this.menu.costs[i] + " ур.";
                gfx.drawString(this.font, costStr, btnX + btnW - this.font.width(costStr) - 3, btnY + 5, 0x80FF20, true);
            } else {
                gfx.drawString(this.font, "—", btnX + 48, btnY + 5, 0x888888, false);
            }
        }

        // Сетка слотов инвентаря игрока
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gfx, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gfx, x + 7 + col * 18, y + 141);
        }
    }

    private void drawSlotBox(GuiGraphics gfx, int x, int y) {
        gfx.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        gfx.renderOutline(x, y, 18, 18, 0xFF373737);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < 3; i++) {
            int btnX = this.leftPos + 60;
            int btnY = this.topPos + 14 + i * 19;
            if (mouseX >= btnX && mouseX < btnX + 108 && mouseY >= btnY && mouseY < btnY + 18) {
                if (this.minecraft != null && this.minecraft.gameMode != null && this.menu.clickMenuButton(this.minecraft.player, i)) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        super.render(gfx, mouseX, mouseY, partialTick);
        this.renderTooltip(gfx, mouseX, mouseY);
    }
}
