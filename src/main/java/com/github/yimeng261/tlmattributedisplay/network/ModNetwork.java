package com.github.yimeng261.tlmattributedisplay.network;

import com.github.yimeng261.tlmattributedisplay.TlmAtrributeDisplay;
import com.github.yimeng261.tlmattributedisplay.network.message.OpenMaidAttributeScreenMessage;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TlmAtrributeDisplay.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {
    private static final String VERSION = "1";

    private ModNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(
                OpenMaidAttributeScreenMessage.TYPE,
                OpenMaidAttributeScreenMessage.STREAM_CODEC,
                (message, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        OpenMaidAttributeScreenMessage.handle(message, player);
                    }
                }
        );
    }

    @SuppressWarnings("unused")
    public static void init(IEventBus modBus) {
        // Registration happens via @SubscribeEvent on RegisterPayloadHandlersEvent
    }
}
