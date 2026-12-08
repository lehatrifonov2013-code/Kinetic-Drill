package com.kinetic.kineticdrill.event;

import com.kinetic.kineticdrill.enchantment.ModEnchantmentHelper;
import com.kinetic.kineticdrill.item.BhopBootsItem;
import com.kinetic.kineticdrill.network.SyncStaminaPayload;
import com.kinetic.kineticdrill.stamina.StaminaData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public class BhopPhysicsHandler {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.getAbilities().flying || player.isInWater() || player.isFallFlying()) {
            return;
        }

        float maxStamina = getMaxStamina(player);
        float stamina = StaminaData.getStamina(player);
        boolean exhausted = stamina < 0.0f;

        Vec3 motion = player.getDeltaMovement();
        double horizSpeedBlocksPerTick = Math.hypot(motion.x, motion.z);
        double speedBps = horizSpeedBlocksPerTick * 20.0;

        ItemStack bootsStack = player.getItemBySlot(EquipmentSlot.FEET);
        BhopBootsItem bhopBoots = bootsStack.getItem() instanceof BhopBootsItem b ? b : null;

        int bhopLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.FEET, ModEnchantmentHelper.BUNNYHOP);
        int springLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.FEET, ModEnchantmentHelper.SPRING_JUMP);
        int updraftLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.FEET, ModEnchantmentHelper.UPDRAFT);
        int efficiencyLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.FEET, ModEnchantmentHelper.FLOW_EFFICIENCY);
        int secondWindLvl = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.SECOND_WIND);
        int overdriveLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.FEET, ModEnchantmentHelper.OVERDRIVE);
        int slipstreamLvl = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.SLIPSTREAM);
        int wallSkimLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.LEGS, ModEnchantmentHelper.WALL_SKIM);

        double baseCapBps = bhopBoots != null ? bhopBoots.getMaxSpeedBps() : 6.5;
        baseCapBps += bhopLvl * 4.0;
        if (bhopBoots != null && bhopLvl > 0) baseCapBps *= 1.15;

        float staminaRatio = Mth.clamp(stamina / 100.0f, 0.0f, 2.0f);
        double effectiveCapBps = exhausted ? 4.0 : Math.max(6.5, baseCapBps * Math.min(1.25f, 0.35f + 0.65f * staminaRatio));
        double effectiveCapPerTick = effectiveCapBps / 20.0;

        float costMult = (bhopBoots != null ? bhopBoots.getStaminaCostMultiplier() : 1.0f) * (1.0f - efficiencyLvl * 0.15f);
        costMult = Math.max(0.25f, costMult);

        if (player.level().isClientSide()) {
            handleClientMovement(player, stamina, maxStamina, exhausted, speedBps, effectiveCapPerTick,
                    bhopBoots, bhopLvl, springLvl, updraftLvl, overdriveLvl, wallSkimLvl, costMult);
        }

        if (!player.level().isClientSide()) {
            float regenPerTick = 0.8f * (1.0f + secondWindLvl * 0.25f);
            if (exhausted) {
                if (secondWindLvl >= 3) regenPerTick *= 2.0f;
                if (bhopBoots != null && bhopBoots.getTier() >= 5) regenPerTick *= 1.25f;

                boolean netheriteBypass = bhopBoots != null && bhopBoots.getTier() >= 6 && stamina >= -15.0f;
                if (!netheriteBypass) {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 1, false, false, false));
                }
                StaminaData.addStamina(player, regenPerTick * 0.7f, maxStamina);
            } else if (player.onGround()) {
                StaminaData.addStamina(player, regenPerTick, maxStamina);
            } else if (speedBps >= 18.0 && slipstreamLvl > 0) {
                StaminaData.addStamina(player, 0.25f * slipstreamLvl, maxStamina);
            }

            if (speedBps >= 20.0 && player.tickCount % 8 == 0) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.BREEZE_IDLE_AIR, SoundSource.PLAYERS, 0.35f, 1.3f);
            }
            if (bhopBoots != null && bhopBoots.getTier() >= 6 && speedBps >= 25.0) {
                ((ServerPlayer) player).serverLevel().sendParticles(ParticleTypes.FLAME,
                        player.getX(), player.getY() + 0.1, player.getZ(), 2, 0.15, 0.05, 0.15, 0.01);
            }

            if (player.tickCount % 2 == 0 && player instanceof ServerPlayer sp) {
                PacketDistributor.sendToPlayer(sp, new SyncStaminaPayload(StaminaData.getStamina(player), maxStamina));
            }
        }
    }
    private static void handleClientMovement(Player player, float stamina, float maxStamina, boolean exhausted,
                                             double speedBps, double capPerTick, BhopBootsItem bhopBoots,
                                             int bhopLvl, int springLvl, int updraftLvl, int overdriveLvl,
                                             int wallSkimLvl, float costMult) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != player) return;

        boolean jumpHeld = mc.options.keyJump.isDown();
        boolean wHeld = mc.options.keyUp.isDown();
        boolean aHeld = mc.options.keyLeft.isDown();
        boolean dHeld = mc.options.keyRight.isDown();
        boolean shiftHeld = mc.options.keyShift.isDown();

        if (exhausted) return;

        Vec3 vel = player.getDeltaMovement();
        float yawRad = player.getYRot() * ((float) Math.PI / 180F);
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad)).normalize();
        Vec3 right = new Vec3(-forward.z, 0, forward.x);

        if (player.onGround() && jumpHeld) {
            float powerFactor = (overdriveLvl > 0 && stamina < 30.0f) ? 1.0f : Mth.clamp(stamina / 100.0f, 0.15f, 1.8f);
            float baseJump = 0.42f;
            float extraJump = (springLvl * 0.10f + (bhopBoots != null ? bhopBoots.getJumpBonus() : 0.0f)) * powerFactor;

            double currentHoriz = Math.hypot(vel.x, vel.z);
            double accel = (0.04 + bhopLvl * 0.025 + (bhopBoots != null ? bhopBoots.getTier() * 0.015 : 0.0)) * powerFactor;
            double newHoriz = Math.min(capPerTick, Math.max(currentHoriz + accel, 0.30));

            Vec3 moveDir = new Vec3(vel.x, 0, vel.z);
            moveDir = moveDir.lengthSqr() < 0.001 ? forward : moveDir.normalize();

            player.setDeltaMovement(moveDir.x * newHoriz, baseJump + extraJump, moveDir.z * newHoriz);
            player.hasImpulse = true;

            float jumpCost = (bhopBoots == null && bhopLvl == 0 ? 1.5f : 5.5f) * costMult;
            if (overdriveLvl > 0 && stamina < 30.0f) jumpCost = 45.0f;

            int combo = player.getData(StaminaData.JUMP_COMBO) + 1;
            if (bhopBoots != null && bhopBoots.getTier() == 3 && combo % 3 == 0) {
                StaminaData.addStamina(player, 8.0f, maxStamina);
            } else {
                StaminaData.addStamina(player, -jumpCost, maxStamina);
            }
            player.setData(StaminaData.JUMP_COMBO, combo);

            float pitch = (float) Mth.clamp(0.9f + (speedBps / 60.0), 0.9f, 1.8f);
            player.playSound(SoundEvents.BREEZE_JUMP, 0.45f, pitch);
        }

        if (!player.onGround()) {
            double horiz = Math.hypot(vel.x, vel.z);

            if (updraftLvl > 0 && speedBps >= 20.0 && player.getXRot() < -45.0f && vel.y < 0.35) {
                float updraftPower = (overdriveLvl > 0 && stamina < 35.0f) ? 1.0f : Mth.clamp(stamina / 100.0f, 0.2f, 1.5f);
                double launchY = (0.75 + speedBps * 0.015) * updraftPower;
                double forwardBoost = Math.min(capPerTick, horiz * 1.15);

                player.setDeltaMovement(forward.x * forwardBoost, launchY, forward.z * forwardBoost);
                float cost = (overdriveLvl > 0 && stamina < 35.0f) ? 55.0f : 32.0f * costMult;
                StaminaData.addStamina(player, -cost, maxStamina);
                player.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0.7f, 1.2f);
                return;
            }

            if (wHeld && horiz > 0.25) {
                Vec3 currentDir = new Vec3(vel.x, 0, vel.z).normalize();
                double turnRate = 0.14 + bhopLvl * 0.03 + (bhopBoots != null && bhopBoots.getTier() >= 5 ? 0.06 : 0.0);
                Vec3 driftedDir = currentDir.lerp(forward, Mth.clamp(turnRate, 0.1, 0.45)).normalize();
                double retainedSpeed = Math.min(capPerTick, horiz * 0.992);

                player.setDeltaMovement(driftedDir.x * retainedSpeed, vel.y, driftedDir.z * retainedSpeed);
                StaminaData.addStamina(player, -0.25f * costMult, maxStamina);
            } else if (!wHeld && (aHeld ^ dHeld)) {
                Vec3 wishDir = aHeld ? right.scale(-1) : right;
                double airAccel = 0.028 + bhopLvl * 0.012;
                Vec3 newVel = new Vec3(vel.x + wishDir.x * airAccel, 0, vel.z + wishDir.z * airAccel);
                double newHoriz = Math.min(capPerTick, Math.max(horiz, newVel.length()));
                Vec3 finalDir = newVel.normalize();

                player.setDeltaMovement(finalDir.x * newHoriz, vel.y, finalDir.z * newHoriz);
                StaminaData.addStamina(player, 0.12f, maxStamina);
            }

            if (wallSkimLvl > 0 && shiftHeld && player.horizontalCollision && vel.y < -0.05) {
                player.setDeltaMovement(vel.x, -0.04, vel.z);
                player.resetFallDistance();
                StaminaData.addStamina(player, -0.15f * costMult, maxStamina);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        int impactLvl = ModEnchantmentHelper.getArmorLevel(player, EquipmentSlot.LEGS, ModEnchantmentHelper.IMPACT_DASH);
        int adrenalineLvl = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.ADRENALINE_RUSH);

        if (boots.getItem() instanceof BhopBootsItem b) {
            if (b.getTier() >= 6) event.setCanceled(true);
            else if (b.getTier() >= 4) event.setDamageMultiplier(event.getDamageMultiplier() * 0.7f);
        }

        if (impactLvl > 0 && event.getDistance() > 3.5f) {
            event.setDamageMultiplier(event.getDamageMultiplier() * (1.0f - impactLvl * 0.35f));
            float yawRad = player.getYRot() * ((float) Math.PI / 180F);
            Vec3 forward = new Vec3(-Mth.sin(yawRad), 0, Mth.cos(yawRad)).normalize();
            double dash = Math.min(2.5, event.getDistance() * 0.08 * impactLvl);
            player.setDeltaMovement(player.getDeltaMovement().add(forward.scale(dash)));
            player.hasImpulse = true;

            if (adrenalineLvl > 0) {
                StaminaData.addStamina(player, 20.0f * adrenalineLvl, getMaxStamina(player));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            int lvl = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.ADRENALINE_RUSH);
            if (lvl > 0) StaminaData.addStamina(player, 25.0f * lvl, getMaxStamina(player));
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Player player) {
            int lvl = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.ADRENALINE_RUSH);
            if (lvl > 0) StaminaData.addStamina(player, 20.0f * lvl, getMaxStamina(player));
        }
    }

    public static float getMaxStamina(Player player) {
        int endurance = ModEnchantmentHelper.getTotalArmorLevel(player, ModEnchantmentHelper.ENDURANCE);
        return Math.min(200.0f, 100.0f + endurance * 25.0f);
    }
}
