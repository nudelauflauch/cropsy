package net.stehschnitzel.cropsy.common.blocks;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.stehschnitzel.cropsy.common.blocks.properties.CropsySide;
import net.stehschnitzel.cropsy.init.BlockInit;

import java.util.List;

public class CropsyBlock extends CropBlock {
    public static final EnumProperty<CropsySide> NORTH = EnumProperty.create("north", CropsySide.class);
    public static final EnumProperty<CropsySide> WEST = EnumProperty.create("west", CropsySide.class);
    public static final EnumProperty<CropsySide> SOUTH = EnumProperty.create("south", CropsySide.class);
    public static final EnumProperty<CropsySide> EAST = EnumProperty.create("east", CropsySide.class);

    public static final BooleanProperty IS_CONNECTED = BooleanProperty.create("is_connected");
    public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
    public static final IntegerProperty MAX_GROW_STATE = IntegerProperty.create("max_grow_state", 1, 4);

    public final int MAX_AGE = 4;

    public CropsyBlock(Properties properties) {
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

        if (pNeighborBlock instanceof CropsyBlock) {
            pState.setValue(IS_CONNECTED, neighborState.getValue(IS_CONNECTED));
        }

        pLevel.setBlockAndUpdate(pPos, pState);

        super.neighborChanged(pState, pLevel, pPos, pNeighborBlock, pNeighborPos, pMovedByPiston);
    }

    private BlockState setSides(Level level, BlockState state, BlockPos pos1, BlockPos pos2) {
        Direction neighbourDirection = getHorizontalDirection(pos1, pos2);
        Direction neighbourAbove = getVerticalDirection(pos1, pos2);
        CropsySide side = CropsySide.NONE;

        if (level.getBlockState(pos1).getBlock() instanceof CropsyBlock) {
            if (neighbourAbove == null || neighbourAbove == Direction.DOWN) {
                side = CropsySide.FLAT;
            } else {
                side = CropsySide.UP;
            }
        }

        switch (neighbourDirection) {
            case NORTH -> state.setValue(NORTH, side);
            case EAST -> state.setValue(EAST, side);
            case SOUTH -> state.setValue(SOUTH, side);
            case WEST -> state.setValue(WEST, side);
        }
        return state;
    }

    //returns if the second pos is on a horizontal plane with the first pos
    public static Direction getHorizontalDirection(BlockPos pos1, BlockPos pos2) {
        int dx = pos2.getX() - pos1.getX();
        int dz = pos2.getZ() - pos1.getZ();

        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? Direction.EAST : Direction.WEST;
        } else {
            return dz > 0 ? Direction.SOUTH : Direction.NORTH;
        }
    }

    public static Direction getVerticalDirection(BlockPos pos1, BlockPos pos2) {
        int dy = pos2.getY() - pos1.getY();

        if (dy == 0) {
            return null;
        }

        return dy > 0 ? Direction.UP : Direction.DOWN;
    }

    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        return !isFullyGrown(pState);
    }

    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        if (!pState.getValue(IS_CONNECTED)) {
            pLevel.destroyBlock(pPos, false);
        }

        if (pState.getValue(AGE) < MAX_AGE) {
            pState.setValue(AGE, pState.getValue(AGE) +1);
        } else /* if (pRandom.nextDouble() < 0.2) */{
            Direction randomDir = Util.getRandom(
                    List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST), pRandom);

            setNewCropsyBlock(pLevel, pState, pPos, randomDir, pRandom);
        }
    }

    private void setNewCropsyBlock(Level level, BlockState state, BlockPos pos, Direction direction, RandomSource random) {
        BlockPos newPos = pos.relative(direction);
        boolean isBelow = false;
        boolean isAbove = false;

        if (!level.getBlockState(newPos).canBeReplaced()) {
            newPos = newPos.above();
            isAbove = true;
            if (!level.getBlockState(newPos).canBeReplaced()) return;
        }

        if (level.getBlockState(newPos.below()).canBeReplaced()) {
            newPos = newPos.below();
            isBelow = true;
            if (!level.getBlockState(newPos.below()).isAir()) return;
        }

        int max_grow;
        double rand = random.nextDouble();
        if (rand < 0.2) {
            max_grow = 1;
        } else if (rand < 0.5) {
            max_grow = 2;
        } else if (rand < 0.9) {
            max_grow = 3;
        } else {
            max_grow = 4;
        }

        //sets a new block
        BlockState newBlockState = BlockInit.CROPSY_BLOCK.get().defaultBlockState()
                        .setValue(NORTH, CropsySide.FLAT)
                        .setValue(EAST, CropsySide.FLAT)
                        .setValue(SOUTH, CropsySide.FLAT)
                        .setValue(WEST, CropsySide.FLAT);

        level.setBlockAndUpdate(newPos, newBlockState
                .setValue(getCropsySide(direction.getOpposite()),
                       isBelow ? CropsySide.UP : CropsySide.FLAT)
                .setValue(AGE, 0)
                .setValue(MAX_GROW_STATE, max_grow)
                .setValue(IS_CONNECTED, true));

        //set existing block to connect
        level.setBlockAndUpdate(pos, state
                .setValue(getCropsySide(direction), isAbove ? CropsySide.UP : CropsySide.FLAT));
    }

    private boolean isFullyGrown(BlockState state) {
        int i = 0;
        if (state.getValue(NORTH) == CropsySide.NONE) i++;
        if (state.getValue(EAST) == CropsySide.NONE) i++;
        if (state.getValue(SOUTH) == CropsySide.NONE) i++;
        if (state.getValue(WEST) == CropsySide.NONE) i++;

        return i == state.getValue(MAX_GROW_STATE);
    }

    private EnumProperty<CropsySide> getCropsySide(Direction direction) {
        switch (direction) {
            case NORTH -> {
                return NORTH;
            } case EAST -> {
                return EAST;
            } case SOUTH -> {
                return SOUTH;
            } default -> {
                return WEST;
            }
        }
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