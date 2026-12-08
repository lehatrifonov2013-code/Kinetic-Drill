package com.kinetic.kineticdrill.registry;

import com.kinetic.kineticdrill.KineticDrill;
import com.kinetic.kineticdrill.item.BhopBootsItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(KineticDrill.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KineticDrill.MODID);

    public static final DeferredItem<BhopBootsItem> LEATHER_BHOP_BOOTS = ITEMS.register("leather_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.LEATHER, new Item.Properties().durability(120),
                    1, 10.0, 0.90f, 0.05f));

    public static final DeferredItem<BhopBootsItem> COAL_BHOP_BOOTS = ITEMS.register("coal_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.CHAIN, new Item.Properties().durability(240),
                    2, 18.0, 0.85f, 0.15f));

    public static final DeferredItem<BhopBootsItem> COPPER_BHOP_BOOTS = ITEMS.register("copper_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.IRON, new Item.Properties().durability(360),
                    3, 30.0, 0.80f, 0.20f));

    public static final DeferredItem<BhopBootsItem> IRON_BHOP_BOOTS = ITEMS.register("iron_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.IRON, new Item.Properties().durability(520),
                    4, 50.0, 0.75f, 0.30f));

    public static final DeferredItem<BhopBootsItem> DIAMOND_BHOP_BOOTS = ITEMS.register("diamond_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.DIAMOND, new Item.Properties().durability(1100),
                    5, 75.0, 0.65f, 0.40f));

    public static final DeferredItem<BhopBootsItem> NETHERITE_BHOP_BOOTS = ITEMS.register("netherite_bhop_boots",
            () -> new BhopBootsItem(ArmorMaterials.NETHERITE, new Item.Properties().durability(2031).fireResistant(),
                    6, 100.0, 0.55f, 0.50f));

    public static final Supplier<CreativeModeTab> KINETIC_TAB = CREATIVE_TABS.register("kinetic_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Kinetic & Drill"))
                    .icon(() -> new ItemStack(NETHERITE_BHOP_BOOTS.get()))
                    .displayItems((params, output) -> {
                        output.accept(LEATHER_BHOP_BOOTS.get());
                        output.accept(COAL_BHOP_BOOTS.get());
                        output.accept(COPPER_BHOP_BOOTS.get());
                        output.accept(IRON_BHOP_BOOTS.get());
                        output.accept(DIAMOND_BHOP_BOOTS.get());
                        output.accept(NETHERITE_BHOP_BOOTS.get());
                    })
                    .build());
}
