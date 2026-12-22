package com.minecart.createaddon.client;

import com.minecart.createaddon.ModBlockEntities;
import com.minecart.createaddon.ModBlocks;
import com.minecart.createaddon.ModPartialModel;
import com.minecart.createaddon.client.renderer.LabwareRenderer;
import com.minecart.createaddon.client.renderer.LabwareWithoutLevelRenderer;
import com.minecart.createaddon.ponder.ModPonder;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = com.minecart.createaddon.CreateAddon.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BEAKER.get(), LabwareRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MEASURING_CYLINDER.get(), LabwareRenderer::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(
                SimpleCustomRenderer.create(ModBlocks.BEAKER.asItem(), new LabwareWithoutLevelRenderer()),
                ModBlocks.BEAKER.asItem()
        );
        event.registerItem(
                SimpleCustomRenderer.create(ModBlocks.MEASURING_CYLINDER.asItem(), new LabwareWithoutLevelRenderer()),
                ModBlocks.MEASURING_CYLINDER.asItem()
        );
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ModPartialModel.register();
        PonderIndex.addPlugin(new ModPonder());
    }
}
