package com.example.extendedcraft.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Экран полностью рисуется кодом, PNG не нужен. */
public class ExtendedWorkbenchScreen extends AbstractContainerScreen<ExtendedWorkbenchMenu> {

    private static final int BLACK = 0xFF000000;
    private static final int PANEL = 0xFFC6C6C6;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int SHADOW = 0xFF555555;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int SLOT_FILL = 0xFF8B8B8B;

    public ExtendedWorkbenchScreen(ExtendedWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 206;
        this.inventoryLabelY = 112;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);

        for (Slot slot : menu.slots) {
            // Выходной слот крупнее, как в ванильном верстаке
            int padding = slot.index == ExtendedWorkbenchMenu.RESULT_INDEX ? 5 : 1;
            drawSlot(graphics, leftPos + slot.x - padding, topPos + slot.y - padding, 16 + padding * 2);
        }

        drawArrow(graphics, leftPos + 119, topPos + 55);
    }

    private void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, BLACK);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, SHADOW);
        graphics.fill(x + 1, y + 1, x + width - 3, y + height - 3, LIGHT);
        graphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, PANEL);
    }

    private void drawSlot(GuiGraphics graphics, int x, int y, int size) {
        graphics.fill(x, y, x + size, y + size, SLOT_DARK);
        graphics.fill(x + 1, y + 1, x + size, y + size, LIGHT);
        graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, SLOT_FILL);
    }

    /** Стрелка из прямоугольников: 18x14 пикселей. */
    private void drawArrow(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y + 5, x + 11, y + 9, SLOT_FILL);
        for (int i = 0; i < 7; i++) {
            graphics.fill(x + 11 + i, y + i, x + 12 + i, y + 14 - i, SLOT_FILL);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
