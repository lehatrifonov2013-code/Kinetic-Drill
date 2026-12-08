package com.kinetic.kineticdrill;

import com.kinetic.kineticdrill.client.KineticAltarScreen;
import com.kinetic.kineticdrill.client.KineticHudOverlay;
import com.kinetic.kineticdrill.registry.ModMenus;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = KineticDrill.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class KineticDrillClient {

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(KineticDrill.MODID, "kinetic_hud"),
                KineticHudOverlay::render
        );
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.KINETIC_ALTAR_MENU.get(), KineticAltarScreen::new);
    }
}
