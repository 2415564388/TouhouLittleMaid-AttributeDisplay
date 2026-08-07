package com.github.yimeng261.tlmattributedisplay.inventory;

import com.github.tartaricacid.touhoulittlemaid.inventory.container.AbstractMaidContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public class MaidAttributeContainer extends AbstractMaidContainer {
    public static final MenuType<MaidAttributeContainer> TYPE =
            IMenuTypeExtension.create((windowId, inv, data) -> new MaidAttributeContainer(windowId, inv, data.readVarInt()));

    public MaidAttributeContainer(int id, Inventory inventory, int entityId) {
        super(TYPE, id, inventory, entityId);
    }

    public static MenuProvider create(int entityId) {
        return new SimpleMenuProvider(
                (windowId, inventory, player) -> new MaidAttributeContainer(windowId, inventory, entityId),
                Component.translatable("screen.tlm_atrribute_display.maid_attribute")
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
