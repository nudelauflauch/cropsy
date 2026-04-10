package net.stehschnitzel.cropsy.common.blocks;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.stehschnitzel.cropsy.common.blocks.properties.CropsySide;

import java.util.List;

public class CropsyVein extends CropsyBlock {
    public static final BooleanProperty IS_CONNECTED = BooleanProperty.create("is_connected");
    public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
    public static final IntegerProperty MAX_GROW_STATE = IntegerProperty.create("max_grow_state", 1, 4);

    public final int MAX_AGE = 4;

    public CropsyVein(Properties properties) {
        super(properties);

        this.registerDefaultState(this.defaultBlockState()
                .setValue(NORTH, CropsySide.NONE)
                .setValue(WEST, CropsySide.NONE)
                .setValue(SOUTH, CropsySide.NONE)
                .setValue(EAST, CropsySide.NONE)
                .setValue(IS_CONNECTED, true)
                .setValue(AGE, 0)
                .setValue(MAX_GROW_STATE, 1));
    }

    @Override
    public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pNeighborBlock, BlockPos pNeighborPos, boolean pMovedByPiston) {
        BlockState neighborState = pLevel.getBlockState(pNeighborPos);
        pState = setSides(pLevel, pState, pPos, pNeighborPos);

        if (pLevel.getBlockState(pNeighborPos).getBlock() instanceof CropsyStem) {
            pState = pState.setValue(IS_CONNECTED, true);
        }

        if (pLevel.getBlockState(pNeighborPos).getBlock() instanceof CropsyVein) {
            pState = pState.setValue(IS_CONNECTED, neighborState.getValue(IS_CONNECTED));
        }

        pLevel.setBlock(pPos, pState, 3);

        super.neighborChanged(pState, pLevel, pPos, pNeighborBlock, pNeighborPos, pMovedByPiston);
    }

    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        return super.isRandomlyTicking(pState) ||
                !this.isFullyExtended(pState, pState.getValue(MAX_GROW_STATE)) ||
                !pState.getValue(IS_CONNECTED);
    }

    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        if (!pState.getValue(IS_CONNECTED)) {
            pLevel.removeBlock(pPos, false);
            return;
        }

        if (pState.getValue(AGE) < getMaxAge()) {
            pLevel.setBlockAndUpdate(pPos, pState.setValue(AGE, pState.getValue(AGE) +1));
        } else /* if (pRandom.nextDouble() < 0.2) */{
            Direction randomDir = Util.getRandom(
                    List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST), pRandom);

            Boolean isAbove = setNewCropsyVein(pLevel, pPos, randomDir, getMaxConnected(pRandom));

            //set existing block to connect
            if (isAbove != null) {
                pLevel.setBlockAndUpdate(pPos, pState
                        .setValue(getCropsySide(randomDir), isAbove ? CropsySide.UP : CropsySide.FLAT));
            }
        }
    }

    public static int getMaxConnected(RandomSource random) {
        int maxConnected;
        double rand = random.nextDouble();
        if (rand < 0.1) {
            maxConnected = 1;
        } else if (rand < 0.6) {
            maxConnected = 2;
        } else if (rand < 0.95) {
            maxConnected = 3;
        } else {
            maxConnected = 4;
        }
        return maxConnected;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(NORTH, EAST, SOUTH, WEST, IS_CONNECTED, AGE, MAX_GROW_STATE);
    }
}