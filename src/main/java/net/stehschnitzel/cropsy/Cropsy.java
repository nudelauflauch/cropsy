package net.stehschnitzel.cropsy;

import net.stehschnitzel.cropsy.init.BlockInit;
import net.stehschnitzel.cropsy.init.ItemInit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Cropsy.MOD_ID)
public class Cropsy {
	public static final String MOD_ID = "cropsy";

	public Cropsy(FMLJavaModLoadingContext ctx) {
		IEventBus bus = ctx.getModEventBus();

        CropsyConfig.register();
        BlockInit.register(bus);
        ItemInit.register(bus);

		MinecraftForge.EVENT_BUS.register(this);
	}
}
