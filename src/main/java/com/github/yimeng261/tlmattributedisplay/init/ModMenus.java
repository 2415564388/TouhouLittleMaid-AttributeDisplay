package com.github.yimeng261.tlmattributedisplay.init;

import com.github.yimeng261.tlmattributedisplay.TlmAtrributeDisplay;
import com.github.yimeng261.tlmattributedisplay.inventory.MaidAttributeContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TlmAtrributeDisplay.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<MaidAttributeContainer>> MAID_ATTRIBUTE_MENU =
            MENUS.register("maid_attribute_menu", () -> MaidAttributeContainer.TYPE);

    private ModMenus() {
    }
}
