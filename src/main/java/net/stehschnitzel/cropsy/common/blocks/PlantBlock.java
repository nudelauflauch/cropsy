package net.stehschnitzel.cropsy.common.blocks;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.Optional;

public class PlantBlock extends BushBlock implements BonemealableBlock {

    public static final MapCodec<PlantBlock> CODEC = RecordCodecBuilder.mapCodec(
            pumkinPlantInstance -> pumkinPlantInstance.group(
                    ResourceKey.codec(Registries.BLOCK).fieldOf("fruit").forGetter(plant -> plant.fruit),
                    ResourceKey.codec(Registries.BLOCK).fieldOf("attached_stem").forGetter(plant -> plant.attachedStem),
                    ResourceKey.codec(Registries.ITEM).fieldOf("seed").forGetter(plant -> plant.seed),
                    propertiesCodec()
            )
                    .apply(pumkinPlantInstance, PlantBlock::new)
    );

    private final ResourceKey<Block> fruit;
    private final ResourceKey<Block> attachedStem;
    private final ResourceKey<Item> seed;

    public static final int MAX_AGE = 5;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_5;

    protected PlantBlock(ResourceKey<Block> fruit, ResourceKey<Block> attachedStem, ResourceKey<Item> seed, BlockBehaviour.Properties properties) {
        super(properties);
        this.fruit = fruit;
        this.attachedStem = attachedStem;
        this.seed = seed;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return pState.is(Blocks.FARMLAND) || pState.is(BlockTags.DIRT);
    }

    @Override
    protected void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        if (!pLevel.isAreaLoaded(pPos, 1)) return; // Forge: prevent loading unloaded chunks when checking neighbor's light
        if (pLevel.getRawBrightness(pPos, 0) >= 9) {
            int i = pState.getValue(AGE);

            if (i < 7) {
                pState = pState.setValue(AGE, Integer.valueOf(i + 1));
                pLevel.setBlock(pPos, pState, 2);
            } else {
                Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(pRandom);
                BlockPos blockpos = pPos.relative(direction);
                BlockState blockstate = pLevel.getBlockState(blockpos.below());
                if (pLevel.getBlockState(blockpos).isAir() && (blockstate.is(Blocks.FARMLAND) || blockstate.is(BlockTags.DIRT))) {
                    Registry<Block> registry = pLevel.registryAccess().registryOrThrow(Registries.BLOCK);
                    Optional<Block> fruit = registry.getOptional(this.fruit);
                    Optional<Block> atttachedStem = registry.getOptional(this.attachedStem);
                    if (fruit.isPresent() && atttachedStem.isPresent()) {
                        pLevel.setBlockAndUpdate(blockpos, fruit.get().defaultBlockState());
                        pLevel.setBlockAndUpdate(pPos, atttachedStem.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction));
                    }
                }
            }
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader pLevel, BlockPos pPos, BlockState pState) {
        return new ItemStack(DataFixUtils.orElse(pLevel.registryAccess().registryOrThrow(Registries.ITEM).getOptional(this.seed), this));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState pState) {
        return pState.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader pLevel, BlockPos pPos, BlockState pState) {
        return pState.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level pLevel, RandomSource pRandom, BlockPos pPos, BlockState pState) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel pLevel, RandomSource pRandom, BlockPos pPos, BlockState pState) {
        int i = Math.min(7, pState.getValue(AGE) + Mth.nextInt(pLevel.random, 2, 5));
        BlockState blockstate = pState.setValue(AGE, Integer.valueOf(i));
        pLevel.setBlock(pPos, blockstate, 2);
        if (i == 7) {
            blockstate.randomTick(pLevel, pPos, pLevel.random);
        }
    }
}
