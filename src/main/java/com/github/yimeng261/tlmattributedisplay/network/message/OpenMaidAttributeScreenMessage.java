package com.github.yimeng261.tlmattributedisplay.network.message;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.yimeng261.tlmattributedisplay.TlmAtrributeDisplay;
import com.github.yimeng261.tlmattributedisplay.inventory.MaidAttributeContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public record OpenMaidAttributeScreenMessage(int entityId) implements CustomPacketPayload {
    public static final Type<OpenMaidAttributeScreenMessage> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TlmAtrributeDisplay.MOD_ID, "open_attribute"));

    public static final StreamCodec<FriendlyByteBuf, OpenMaidAttributeScreenMessage> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    OpenMaidAttributeScreenMessage::entityId,
                    OpenMaidAttributeScreenMessage::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenMaidAttributeScreenMessage message, @Nullable ServerPlayer player) {
        if (player == null) {
            return;
        }
        Entity entity = player.level().getEntity(message.entityId);
        if (entity instanceof EntityMaid maid && stillValid(player, maid)) {
            player.openMenu(MaidAttributeContainer.create(maid.getId()), buf -> buf.writeVarInt(maid.getId()));
        }
    }

    private static boolean stillValid(ServerPlayer player, EntityMaid maid) {
        return maid.isOwnedBy(player) && !maid.isSleeping() && maid.isAlive()
                && player.distanceToSqr(maid) <= 64;
    }
}
