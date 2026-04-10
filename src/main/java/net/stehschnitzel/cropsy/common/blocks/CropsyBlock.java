package net.stehschnitzel.cropsy.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.stehschnitzel.cropsy.common.blocks.properties.CropsySide;
import net.stehschnitzel.cropsy.init.CroBlockInit;

//this is the default cropsy block that the cropsy veins, stem and flower use as default block
public abstract class CropsyBlock extends CropBlock {

    public static final EnumProperty<CropsySide> NORTH = EnumProperty.create("north", CropsySide.class);
    public static final EnumProperty<CropsySide> WEST = EnumProperty.create("west", CropsySide.class);
    public static final EnumProperty<CropsySide> SOUTH = EnumProperty.create("south", CropsySide.class);
    public static final EnumProperty<CropsySide> EAST = EnumProperty.create("east", CropsySide.class);

    public static final IntegerProperty MAX_GROW_STATE = IntegerProperty.create("max_grow_state", 1, 4);

    public static final IntegerProperty AGE = BlockStateProperties.AGE_4;

    public CropsyBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return pState.is(BlockTags.DIRT) || pState.is(Blocks.FARMLAND);
    }

    //places a new cropsy block
    // returns if the new cropsy block is above the old one
    // returns none if no new Block is being placed
    public Boolean setNewCropsyVein(Level level, BlockPos pos, Direction direction, int maxGrow) {
        BlockPos newPos = pos.relative(direction);
        boolean isBelow = false;
        boolean isAbove = false;


        if (!level.getBlockState(newPos).canBeReplaced()) {
            newPos = newPos.above();
            isAbove = true;
            if (!this.mayPlaceOn(level.getBlockState(newPos.below()), level, newPos.below())) {
                return null;
            }
        }

        if (level.getBlockState(newPos.below()).canBeReplaced()) {
            newPos = newPos.below();
            isBelow = true;
            if (!this.mayPlaceOn(level.getBlockState(newPos.below()), level, newPos.below())) {
                return null;
            }
        }

        if (level.getBlockState(newPos).getBlock() instanceof LiquidBlock) {
            return null;
        }

        //sets a new block
        BlockState newBlockState = CroBlockInit.CROPSY_VEIN.get().defaultBlockState()
                .setValue(NORTH, CropsySide.NONE)
                .setValue(EAST, CropsySide.NONE)
                .setValue(SOUTH, CropsySide.NONE)
                .setValue(WEST, CropsySide.NONE);

        level.setBlockAndUpdate(newPos, newBlockState
                .setValue(getCropsySide(direction.getOpposite()),
                        isBelow ? CropsySide.UP : CropsySide.FLAT)
                .setValue(AGE, 0)
                .setValue(MAX_GROW_STATE, maxGrow)
                .setValue(CropsyVein.IS_CONNECTED, true));
        return isAbove;
    }

    //returns a blockstate that has the sides connected to the neighbours
    public BlockState setSides(Level level, BlockState state, BlockPos pos1, BlockPos pos2) {
        Direction neighbourDirection = getHorizontalDirection(pos1, pos2);
        Direction neighbourAbove = getVerticalDirection(pos1, pos2);
        CropsySide side = CropsySide.NONE;

        if (level.getBlockState(pos2).getBlock() instanceof CropsyBlock) {
            if (neighbourAbove == null || neighbourAbove == Direction.DOWN) {
                side = CropsySide.FLAT;
            } else {
                side = CropsySide.UP;
            }
        }

        switch (neighbourDirection) {
            case NORTH -> state = state.setValue(NORTH, side);
            case EAST -> state = state.setValue(EAST, side);
            case SOUTH -> state = state.setValue(SOUTH, side);
            case WEST -> state = state.setValue(WEST, side);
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

    //returns if the second pos is in the vertical plane with the second one
    public static Direction getVerticalDirection(BlockPos pos1, BlockPos pos2) {
        int dy = pos2.getY() - pos1.getY();

        if (dy == 0) {
            return null;
        }

        return dy > 0 ? Direction.UP : Direction.DOWN;
    }

    public boolean isFullyExtended(BlockState state, int maxGrow) {
        int i = 0;
        if (state.getValue(NORTH) != CropsySide.NONE) i++;
        if (state.getValue(EAST) != CropsySide.NONE) i++;
        if (state.getValue(SOUTH) != CropsySide.NONE) i++;
        if (state.getValue(WEST) != CropsySide.NONE) i++;

        return i >= maxGrow;
    }

    public static EnumProperty<CropsySide> getCropsySide(Direction direction) {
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
}