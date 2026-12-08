package com.kinetic.kineticdrill.registry;

import com.kinetic.kineticdrill.KineticDrill;
import com.kinetic.kineticdrill.menu.KineticAltarMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, KineticDrill.MODID);

    public static final Supplier<MenuType<KineticAltarMenu>> KINETIC_ALTAR_MENU = MENUS.register(
            "kinetic_altar_menu",
            () -> new MenuType<>(KineticAltarMenu::new, FeatureFlags.DEFAULT_FLAGS)
    );
}
