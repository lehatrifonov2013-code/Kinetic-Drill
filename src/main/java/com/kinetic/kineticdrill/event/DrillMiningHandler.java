package com.kinetic.kineticdrill.event;

import com.kinetic.kineticdrill.enchantment.ModEnchantmentHelper;
import com.kinetic.kineticdrill.stamina.StaminaData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;

public class DrillMiningHandler {

    private static final ThreadLocal<Boolean> IS_DRILLING = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (IS_DRILLING.get()) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) return;

        int drillLvl = ModEnchantmentHelper.getLevel(tool, player, ModEnchantmentHelper.DRILL);
        int magnetLvl = ModEnchantmentHelper.getLevel(tool, player, ModEnchantmentHelper.MAGNETISM);
        BlockPos center = event.getPos();

        if (drillLvl > 0 && !player.isShiftKeyDown()) {
            IS_DRILLING.set(true);
            try {
                Direction look = player.getDirection();
                if (player.getXRot() < -55) look = Direction.UP;
                else if (player.getXRot() > 55) look = Direction.DOWN;

                breakCube(level, player, tool, center, drillLvl, look, magnetLvl > 0);
            } finally {
                IS_DRILLING.set(false);
            }
        }

        if (magnetLvl > 0) {
            level.getServer().execute(() -> pullDropsToPlayer(level, player, center, 3.5));
        }
    }

    private static void breakCube(ServerLevel level, ServerPlayer player, ItemStack tool, BlockPos center, int levelTier, Direction look, boolean magnet) {
        if (levelTier <= 1) return;

        int minX, maxX, minY, maxY, minZ, maxZ;
        if (levelTier == 2) {
            int dx = look.getStepX() >= 0 ? 1 : -1;
            int dz = look.getStepZ() >= 0 ? 1 : -1;
            minX = Math.min(0, dx); maxX = Math.max(0, dx);
            minY = 0; maxY = 1;
            minZ = Math.min(0, dz); maxZ = Math.max(0, dz);
        } else {
            minX = -1; maxX = 1;
            minY = -1; maxY = 1;
            minZ = -1; maxZ = 1;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    if (tool.isEmpty() || tool.getDamageValue() >= tool.getMaxDamage() - 1) return;

                    BlockPos target = center.offset(x, y, z);
                    BlockState state = level.getBlockState(target);
                    if (state.isAir() || state.getDestroySpeed(level, target) < 0) continue;
                    if (!tool.isCorrectToolForDrops(state)) continue;

                    if (magnet) {
                        List<ItemStack> drops = Block.getDrops(state, level, target, level.getBlockEntity(target), player, tool);
                        for (ItemStack drop : drops) {
                            if (!player.getInventory().add(drop)) {
                                Block.popResource(level, target, drop);
                            }
                        }
                        level.removeBlock(target, false);
                        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    } else {
                        player.gameMode.destroyBlock(target);
                    }
                }
            }
        }
    }

    private static void pullDropsToPlayer(ServerLevel level, ServerPlayer player, BlockPos pos, double radius) {
        AABB box = new AABB(pos).inflate(radius);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            ItemStack stack = item.getItem();
            if (player.getInventory().add(stack)) {
                item.discard();
            }
        }
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
            player.giveExperiencePoints(orb.getValue());
            orb.discard();
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return;

        ItemStack tool = player.getMainHandItem();
        int seismicLvl = ModEnchantmentHelper.getLevel(tool, player, ModEnchantmentHelper.SEISMIC_STRIKE);
        if (seismicLvl <= 0) return;

        Vec3 vel = player.getDeltaMovement();
        double speedBps = Math.hypot(vel.x, vel.z) * 20.0;
        if (speedBps < 15.0) return;

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);

        boolean isSoft = hardness >= 0 && hardness <= 1.6f &&
                (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL));

        if (isSoft && tool.isCorrectToolForDrops(state)) {
            sp.gameMode.destroyBlock(pos);
            StaminaData.addStamina(player, 2.0f, BhopPhysicsHandler.getMaxStamina(player));
        }
    }
}
