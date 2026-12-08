package com.kinetic.kineticdrill.registry;

import com.kinetic.kineticdrill.KineticDrill;
import com.kinetic.kineticdrill.block.KineticAltarBlock;
import com.kinetic.kineticdrill.item.BhopBootsItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(KineticDrill.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(KineticDrill.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KineticDrill.MODID);

    public static final DeferredBlock<Block> KINETIC_ALTAR = BLOCKS.registerBlock("kinetic_altar",
            KineticAltarBlock::new,
            BlockBehaviour.Properties.of().strength(3.5f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST));
    public static final DeferredItem<BlockItem> KINETIC_ALTAR_ITEM = ITEMS.registerSimpleBlockItem("kinetic_altar", KINETIC_ALTAR);

    public static final DeferredItem<BhopBootsItem> LEATHER_BHOP_BOOTS = ITEMS.registerItem("leather_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.LEATHER, ArmorType.BOOTS).durability(120),
                    1, 10.0, 0.90f, 0.05f));

    public static final DeferredItem<BhopBootsItem> COAL_BHOP_BOOTS = ITEMS.registerItem("coal_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.CHAINMAIL, ArmorType.BOOTS).durability(240),
                    2, 18.0, 0.85f, 0.15f));

    public static final DeferredItem<BhopBootsItem> COPPER_BHOP_BOOTS = ITEMS.registerItem("copper_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS).durability(360),
                    3, 30.0, 0.80f, 0.20f));

    public static final DeferredItem<BhopBootsItem> IRON_BHOP_BOOTS = ITEMS.registerItem("iron_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.IRON, ArmorType.BOOTS).durability(520),
                    4, 50.0, 0.75f, 0.30f));

    public static final DeferredItem<BhopBootsItem> DIAMOND_BHOP_BOOTS = ITEMS.registerItem("diamond_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.BOOTS).durability(1100),
                    5, 75.0, 0.65f, 0.40f));

    public static final DeferredItem<BhopBootsItem> NETHERITE_BHOP_BOOTS = ITEMS.registerItem("netherite_bhop_boots",
            props -> new BhopBootsItem(props.humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.BOOTS).durability(2031).fireResistant(),
                    6, 100.0, 0.55f, 0.50f));

    public static final Supplier<CreativeModeTab> KINETIC_TAB = CREATIVE_TABS.register("kinetic_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Kinetic & Drill"))
                    .icon(() -> new ItemStack(NETHERITE_BHOP_BOOTS.get()))
                    .displayItems((params, output) -> {
                        output.accept(KINETIC_ALTAR_ITEM.get());
                        output.accept(LEATHER_BHOP_BOOTS.get());
                        output.accept(COAL_BHOP_BOOTS.get());
                        output.accept(COPPER_BHOP_BOOTS.get());
                        output.accept(IRON_BHOP_BOOTS.get());
                        output.accept(DIAMOND_BHOP_BOOTS.get());
                        output.accept(NETHERITE_BHOP_BOOTS.get());
                    })
                    .build());
}
