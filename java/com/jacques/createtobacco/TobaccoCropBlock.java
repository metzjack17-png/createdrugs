package com.jacques.createtobacco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;

/** Two-block crop. The lower half grows and drops loot; the upper half appears at age 4. */
public class TobaccoCropBlock extends CropBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final int TALL_AGE = 4;

    public TobaccoCropBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return CreateTobacco.SEEDS.get();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND) || state.is(BlockTags.DIRT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER && getAge(below) >= TALL_AGE;
        }
        return mayPlaceOn(below, level, pos.below()) && level.getRawBrightness(pos, 0) >= 8;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && !isMaxAge(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && random.nextInt(8) == 0) {
            grow(level, pos, getAge(state) + 1);
        }
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        BlockPos base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState lower = level.getBlockState(base);
        if (lower.is(this)) {
            grow(level, base, Math.min(getMaxAge(), getAge(lower) + getBonemealAgeIncrease(level)));
        }
    }

    private void grow(Level level, BlockPos pos, int age) {
        BlockState above = level.getBlockState(pos.above());
        boolean room = above.isAir() || above.is(this);
        if (age >= TALL_AGE && !room) return;
        level.setBlock(pos, getStateForAge(age), 2);
        if (age >= TALL_AGE) {
            level.setBlock(pos.above(), getStateForAge(age).setValue(HALF, DoubleBlockHalf.UPPER), 3);
        }
    }
}
