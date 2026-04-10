package net.stehschnitzel.cropsy;

import net.stehschnitzel.cropsy.init.CroBlockEntityInit;
import net.stehschnitzel.cropsy.init.CroBlockInit;
import net.stehschnitzel.cropsy.init.CroItemInit;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Cropsy.MOD_ID)
public class Cropsy {
	public static final String MOD_ID = "cropsy";

	public Cropsy(FMLJavaModLoadingContext ctx) {
		IEventBus bus = ctx.getModEventBus();

        CropsyConfig.register();
        CroBlockInit.register(bus);
        CroItemInit.register(bus);
        CroBlockEntityInit.register(bus);

		MinecraftForge.EVENT_BUS.register(this);
	}
}
