package com.github.yimeng261.tlmattributedisplay.client.gui.widget;

import com.github.tartaricacid.touhoulittlemaid.api.client.gui.ITooltipButton;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class MaidAttributeGroupButton extends Button implements ITooltipButton {
    private static final int BORDER_COLOR = 0xFF8A7F72;
    private static final int BACKGROUND_COLOR = 0x55F2E8D9;
    private static final int SELECTED_COLOR = 0xAAFFF4DF;

    private final ItemStack icon;
    private final List<Component> tooltips;
    private final boolean selected;

    public MaidAttributeGroupButton(int x, int y, int size, boolean selected, ItemStack icon, List<Component> tooltips, OnPress onPress) {
        super(Button.builder(Component.empty(), onPress).pos(x, y).size(size, size));
        this.selected = selected;
        this.icon = icon;
        this.tooltips = tooltips;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        RenderSystem.enableDepthTest();
        int color = selected ? SELECTED_COLOR : BACKGROUND_COLOR;
        graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, color);
        graphics.fill(getX(), getY(), getX() + width, getY() + 1, BORDER_COLOR);
        graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, BORDER_COLOR);
        graphics.fill(getX(), getY(), getX() + 1, getY() + height, BORDER_COLOR);
        graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, BORDER_COLOR);
        graphics.renderItem(icon, getX() + 1, getY() + 1);
    }

    @Override
    public boolean isTooltipHovered() {
        return isHovered();
    }

    @Override
    public void renderTooltip(GuiGraphics graphics, Minecraft mc, int mouseX, int mouseY) {
        Font font = mc.font;
        graphics.renderComponentTooltip(font, tooltips, mouseX, mouseY);
    }
}
