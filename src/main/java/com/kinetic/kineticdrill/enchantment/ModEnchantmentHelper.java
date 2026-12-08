package com.kinetic.kineticdrill.enchantment;

import com.kinetic.kineticdrill.KineticDrill;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantmentHelper {
    public static final ResourceKey<Enchantment> BUNNYHOP = key("bunnyhop");
    public static final ResourceKey<Enchantment> SPRING_JUMP = key("spring_jump");
    public static final ResourceKey<Enchantment> UPDRAFT = key("updraft");
    public static final ResourceKey<Enchantment> IMPACT_DASH = key("impact_dash");
    public static final ResourceKey<Enchantment> WALL_SKIM = key("wall_skim");

    public static final ResourceKey<Enchantment> ENDURANCE = key("endurance");
    public static final ResourceKey<Enchantment> FLOW_EFFICIENCY = key("flow_efficiency");
    public static final ResourceKey<Enchantment> SECOND_WIND = key("second_wind");
    public static final ResourceKey<Enchantment> ADRENALINE_RUSH = key("adrenaline_rush");
    public static final ResourceKey<Enchantment> OVERDRIVE = key("overdrive");
    public static final ResourceKey<Enchantment> SLIPSTREAM = key("slipstream");

    public static final ResourceKey<Enchantment> DRILL = key("drill");
    public static final ResourceKey<Enchantment> MAGNETISM = key("magnetism");
    public static final ResourceKey<Enchantment> SEISMIC_STRIKE = key("seismic_strike");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(KineticDrill.MODID, name));
    }

    public static int getLevel(ItemStack stack, LivingEntity entity, ResourceKey<Enchantment> enchantment) {
        if (stack.isEmpty() || entity == null) return 0;
        var registry = entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var holder = registry.get(enchantment);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }

    public static int getArmorLevel(LivingEntity entity, EquipmentSlot slot, ResourceKey<Enchantment> enchantment) {
        return getLevel(entity.getItemBySlot(slot), entity, enchantment);
    }

    public static int getTotalArmorLevel(LivingEntity entity, ResourceKey<Enchantment> enchantment) {
        int total = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            total += getArmorLevel(entity, slot, enchantment);
        }
        return total;
    }
}
