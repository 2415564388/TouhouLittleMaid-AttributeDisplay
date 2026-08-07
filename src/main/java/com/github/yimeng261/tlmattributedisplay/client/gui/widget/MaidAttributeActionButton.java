package com.github.yimeng261.tlmattributedisplay.client.gui.widget;

import com.github.tartaricacid.touhoulittlemaid.api.client.gui.ITooltipButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

public class MaidAttributeActionButton extends Button implements ITooltipButton {
    private static final int BORDER_COLOR = 0xFF8A7F72;
    private static final int BACKGROUND_COLOR = 0x55F2E8D9;
    private static final int HOVER_BACKGROUND_COLOR = 0x88FFF4DF;
    private static final int TEXT_COLOR = 0x303030;

    private final List<Component> tooltips;

    public MaidAttributeActionButton(int x, int y, int size, Component message, List<Component> tooltips, OnPress onPress) {
        super(Button.builder(message, onPress).pos(x, y).size(size, size));
        this.tooltips = tooltips;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int background = isHovered() ? HOVER_BACKGROUND_COLOR : BACKGROUND_COLOR;
        graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, background);
        graphics.fill(getX(), getY(), getX() + width, getY() + 1, BORDER_COLOR);
        graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, BORDER_COLOR);
        graphics.fill(getX(), getY(), getX() + 1, getY() + height, BORDER_COLOR);
        graphics.fill(getX() + width - 1, getY(), getX() + width, getY() + height, BORDER_COLOR);
        Font font = Minecraft.getInstance().font;
        int textX = getX() + (width - font.width(getMessage())) / 2;
        graphics.drawString(font, getMessage(), textX, getY() + (height - 8) / 2, TEXT_COLOR, false);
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
