package com.github.yimeng261.tlmattributedisplay;

import com.github.yimeng261.tlmattributedisplay.config.ModConfig;
import com.github.yimeng261.tlmattributedisplay.init.ModMenus;
import com.github.yimeng261.tlmattributedisplay.network.ModNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(TlmAtrributeDisplay.MOD_ID)
public final class TlmAtrributeDisplay {
    public static final String MOD_ID = "tlm_atrribute_display";

    public TlmAtrributeDisplay(IEventBus modBus) {
        ModMenus.MENUS.register(modBus);
        ModConfig.init();
        ModNetwork.init(modBus);
    }
}
