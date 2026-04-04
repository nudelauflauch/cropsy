package net.stehschnitzel.cropsy.init;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.stehschnitzel.cropsy.Cropsy;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.stehschnitzel.cropsy.common.blocks.CropsyBlock;

public class BlockInit {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Cropsy.MOD_ID);


    public static final RegistryObject<Block> CROPSY_BLOCK = BLOCKS.register("cropsy_block",
            () -> new CropsyBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT).randomTicks()));

    /*
	public static final RegistryObject<Block> WHEAT_POPPY = BLOCKS.register("wheat_poppy",
            () -> new CropsyBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT).randomTicks()));
	
	public static final RegistryObject<Block> WHEAT_POPPY_1 = BLOCKS.register("wheat_poppy_1",
            () -> new CropsyBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT).randomTicks()));
	
	public static final RegistryObject<Block> CARROTS_1 = BLOCKS.register("carrots_1",
			() -> new CropsyBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT).randomTicks()));
	
	public static final RegistryObject<Block> POTATO_1 = BLOCKS.register("potato_1",
            () -> new CropsyBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT).randomTicks()));


     */
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }

}
