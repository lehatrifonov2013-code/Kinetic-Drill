package com.kinetic.kineticdrill;

import com.kinetic.kineticdrill.event.BhopPhysicsHandler;
import com.kinetic.kineticdrill.event.DrillMiningHandler;
import com.kinetic.kineticdrill.network.SyncStaminaPayload;
import com.kinetic.kineticdrill.registry.ModItems;
import com.kinetic.kineticdrill.registry.ModMenus;
import com.kinetic.kineticdrill.stamina.StaminaData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(KineticDrill.MODID)
public class KineticDrill {
    public static final String MODID = "kineticdrill";

    public KineticDrill(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModItems.BLOCKS.register(modEventBus);
        ModItems.CREATIVE_TABS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        StaminaData.ATTACHMENTS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);

        NeoForge.EVENT_BUS.register(BhopPhysicsHandler.class);
        NeoForge.EVENT_BUS.register(DrillMiningHandler.class);
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                SyncStaminaPayload.TYPE,
                SyncStaminaPayload.STREAM_CODEC,
                SyncStaminaPayload::handleOnClient
        );
    }
}
