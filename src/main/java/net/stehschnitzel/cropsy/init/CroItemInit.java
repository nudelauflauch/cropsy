package net.stehschnitzel.cropsy.init;

import java.util.Random;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.stehschnitzel.cropsy.Cropsy;

public class CroItemInit {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Cropsy.MOD_ID);
	public static final DeferredRegister<Item> VANILLA_ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,
			"minecraft");
	
	Random block = new Random();
	
	public static final RegistryObject<BlockItem> CROPSY_BLOCK = ITEMS.register("cropsy_block",
			() -> new BlockItem(CroBlockInit.CROPSY_STEM.get(), new Item.Properties()));


    public static final RegistryObject<BlockItem> CROPSY_VEIN = ITEMS.register("cropsy_vein",
            () -> new BlockItem(CroBlockInit.CROPSY_VEIN.get(), new Item.Properties()));

    /*
	public static final RegistryObject<CropItem> WHEAT_SEEDS = VANILLA_ITEMS.register("wheat_seeds",
			() -> new CropItem(Blocks.CARROTS, BlockInit.CARROTS_1.get(), Blocks.AIR, Blocks.AIR, 50, 50, 0, 0,
					new Item.Properties()));

	public static final RegistryObject<CropItem> CARROT = VANILLA_ITEMS.register("carrot",
			() -> new CropItem(Blocks.CARROTS, Blocks.AIR, Blocks.AIR, Blocks.AIR, 100, 0, 0, 0,
					new Item.Properties()));

	public static final RegistryObject<CropItem> POTATO = VANILLA_ITEMS.register("potato",
			() -> new CropItem(Blocks.POTATOES, Blocks.AIR, Blocks.AIR, Blocks.AIR, 100, 0, 0, 0,
					new Item.Properties()));
					*/


    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        VANILLA_ITEMS.register(bus);
    }
}
