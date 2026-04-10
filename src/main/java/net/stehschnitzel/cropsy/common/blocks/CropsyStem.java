package net.stehschnitzel.cropsy.common.blocks;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.stehschnitzel.cropsy.common.blocks.properties.CropsySide;

import java.util.List;

public class CropsyStem extends CropsyBlock {
    public int MAX_AGE = 4;

    public CropsyStem(Properties pProperties) {
        super(pProperties);

        this.registerDefaultState(defaultBlockState()
                .setValue(AGE, 0)
                .setValue(NORTH, CropsySide.NONE)
                .setValue(EAST, CropsySide.NONE)
                .setValue(WEST, CropsySide.NONE)
                .setValue(SOUTH, CropsySide.NONE));
    }

    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        return super.isRandomlyTicking(pState) || !this.isFullyExtended(pState, 1);
    }

    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        if (!pLevel.isAreaLoaded(pPos, 1)) return; // Forge: prevent loading unloaded chunks when checking neighbor's light
        if (pLevel.getRawBrightness(pPos, 0) >= 9) {
            int i = this.getAge(pState);
            if (i <= this.getMaxAge()) {
                float f = getGrowthSpeed(this, pLevel, pPos);
                if (net.minecraftforge.common.ForgeHooks.onCropsGrowPre(pLevel, pPos, pState, pRandom.nextInt((int)(25.0F / f) + 1) == 0)) {
                    if (i + 1 >= this.getMaxAge()) {
                        Direction randomDir = Util.getRandom(
                                List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST), pRandom);

                        Boolean isAbove = this.setNewCropsyVein(pLevel, pPos, randomDir, CropsyVein.getMaxConnected(pRandom));

                        if (isAbove != null) {
                            pLevel.setBlock(pPos, pState
                                    .setValue(getCropsySide(randomDir), isAbove ? CropsySide.UP : CropsySide.FLAT)
                                    .setValue(AGE, MAX_AGE), 2);
                        }
                    } else {
                        pLevel.setBlock(pPos, this.getStateForAge(i + 1), 2);
                    }
                    net.minecraftforge.common.ForgeHooks.onCropsGrowPost(pLevel, pPos, pState);
                }
            }
        }
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
        super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
        Direction[] directions = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

        for (Direction direction : directions) {
            BlockPos sidePos = pPos.relative(direction);

            if (pLevel.getBlockState(sidePos).getBlock() instanceof CropsyVein) {
                pLevel.setBlock(sidePos, pLevel.getBlockState(sidePos)
                        .setValue(getCropsySide(direction), CropsySide.NONE)
                        .setValue(CropsyVein.IS_CONNECTED, false), 2);
            }
        }
    }

    @Override
    public void destroy(LevelAccessor pLevel, BlockPos pPos, BlockState pState) {

    }

    @Override
    public boolean canBeHydrated(BlockState state, BlockGetter getter, BlockPos pos, FluidState fluid, BlockPos fluidPos) {
        return super.canBeHydrated();
    }


    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(AGE, NORTH, EAST, SOUTH, WEST);
    }
}