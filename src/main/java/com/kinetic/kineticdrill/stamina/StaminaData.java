package com.kinetic.kineticdrill.stamina;

import com.kinetic.kineticdrill.KineticDrill;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class StaminaData {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, KineticDrill.MODID);

    public static final Supplier<AttachmentType<Float>> STAMINA = ATTACHMENTS.register(
            "stamina",
            () -> AttachmentType.builder(() -> 100.0f)
                    .serialize(Codec.FLOAT.fieldOf("stamina"))
                    .build()
    );

    public static final Supplier<AttachmentType<Integer>> JUMP_COMBO = ATTACHMENTS.register(
            "jump_combo",
            () -> AttachmentType.builder(() -> 0)
                    .build()
    );

    public static float getStamina(Player player) {
        return player.getData(STAMINA);
    }

    public static void setStamina(Player player, float value, float maxStamina) {
        float clamped = Math.max(-50.0f, Math.min(maxStamina, value));
        player.setData(STAMINA, clamped);
    }

    public static void addStamina(Player player, float delta, float maxStamina) {
        setStamina(player, getStamina(player) + delta, maxStamina);
    }

    public static boolean isExhausted(Player player) {
        return getStamina(player) < 0.0f;
    }
}
