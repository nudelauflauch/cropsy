package net.stehschnitzel.cropsy.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.stehschnitzel.cropsy.Cropsy;
import net.stehschnitzel.cropsy.common.blocks.entity.CropsyVeinBlockEntity;

public class CroBlockEntityInit {


    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Cropsy.MOD_ID);

    public static final RegistryObject<BlockEntityType<CropsyVeinBlockEntity>> CROPSY_VEIN_BE =
            BLOCK_ENTITIES.register("cropsy_vein_be", () ->
                    BlockEntityType.Builder.of(CropsyVeinBlockEntity::new,
                            CroBlockInit.CROPSY_VEIN.get()).build(null));

    public static void register(IEventBus bus) {
        bus.register(BLOCK_ENTITIES);
    }

}
