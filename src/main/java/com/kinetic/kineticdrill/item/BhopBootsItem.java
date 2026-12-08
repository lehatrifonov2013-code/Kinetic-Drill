package com.kinetic.kineticdrill.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class BhopBootsItem extends ArmorItem {
    private final int tier;
    private final double maxSpeedBps;
    private final float staminaCostMultiplier;
    private final float jumpBonus;

    public BhopBootsItem(Holder<ArmorMaterial> material, Properties properties, int tier, double maxSpeedBps, float staminaCostMultiplier, float jumpBonus) {
        super(material, Type.BOOTS, properties);
        this.tier = tier;
        this.maxSpeedBps = maxSpeedBps;
        this.staminaCostMultiplier = staminaCostMultiplier;
        this.jumpBonus = jumpBonus;
    }

    public int getTier() {
        return tier;
    }

    public double getMaxSpeedBps() {
        return maxSpeedBps;
    }

    public float getStaminaCostMultiplier() {
        return staminaCostMultiplier;
    }

    public float getJumpBonus() {
        return jumpBonus;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.literal("Макс. скорость БХОП: " + (int) maxSpeedBps + " б/с")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.add(Component.literal("Уровень ботинок: " + tier + " / 6")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
