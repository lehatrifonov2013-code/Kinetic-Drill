package com.kinetic.kineticdrill.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class BhopBootsItem extends Item {
    private final int tier;
    private final double maxSpeedBps;
    private final float staminaCostMultiplier;
    private final float jumpBonus;

    public BhopBootsItem(Properties properties, int tier, double maxSpeedBps, float staminaCostMultiplier, float jumpBonus) {
        super(properties);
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
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(Component.literal("Макс. скорость БХОП: " + (int) maxSpeedBps + " б/с")
                .withStyle(ChatFormatting.AQUA));
        tooltipAdder.accept(Component.literal("Уровень ботинок: " + tier + " / 6")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
    }
}
