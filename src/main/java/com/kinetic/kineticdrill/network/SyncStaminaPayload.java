package com.kinetic.kineticdrill.network;

import com.kinetic.kineticdrill.KineticDrill;
import com.kinetic.kineticdrill.stamina.StaminaData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncStaminaPayload(float stamina, float maxStamina) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncStaminaPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(KineticDrill.MODID, "sync_stamina"));

    public static final StreamCodec<ByteBuf, SyncStaminaPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SyncStaminaPayload::stamina,
            ByteBufCodecs.FLOAT, SyncStaminaPayload::maxStamina,
            SyncStaminaPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(final SyncStaminaPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null) {
                StaminaData.setStamina(context.player(), payload.stamina(), payload.maxStamina());
            }
        });
    }
}
