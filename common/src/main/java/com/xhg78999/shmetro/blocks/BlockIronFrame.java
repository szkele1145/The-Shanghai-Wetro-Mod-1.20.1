package com.xhg78999.shmetro.blocks;

import com.xhg78999.shmetro.Blocks;
import com.xhg78999.shmetro.entity.BlockEntityIronFrame;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockIronFrame
extends FenceBlock
implements EntityBlock {
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public BlockIronFrame(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluidState = level.getFluidState(pos);
        BlockState state = super.getStateForPlacement(context);
        state = state.setValue(NORTH, connectsTo(level.getBlockState(pos.north()), Direction.SOUTH));
        state = state.setValue(EAST, connectsTo(level.getBlockState(pos.east()), Direction.WEST));
        state = state.setValue(SOUTH, connectsTo(level.getBlockState(pos.south()), Direction.NORTH));
        state = state.setValue(WEST, connectsTo(level.getBlockState(pos.west()), Direction.EAST));
        return state.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    public boolean connectsTo(BlockState state, Direction direction) {
        if (state.getBlock() != Blocks.IRON_FRAME.get()) {
            return false;
        }
        // 双方都同意连接：邻居对应反向属性也必须为 true
        return switch (direction) {
            case NORTH -> state.getValue(SOUTH);
            case EAST -> state.getValue(WEST);
            case SOUTH -> state.getValue(NORTH);
            case WEST -> state.getValue(EAST);
            default -> true;
        };
    }

    public boolean connectsTo(BlockState state, boolean isSideSolid, Direction direction) {
        return connectsTo(state, direction);
    }

    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (level.isClientSide()) {
            return;
        }
        BlockState ns = state;
        boolean changed = false;
        boolean n = connectsTo(level.getBlockState(pos.north()), Direction.SOUTH);
        boolean e = connectsTo(level.getBlockState(pos.east()), Direction.WEST);
        boolean s = connectsTo(level.getBlockState(pos.south()), Direction.NORTH);
        boolean w = connectsTo(level.getBlockState(pos.west()), Direction.EAST);
        if (state.getValue(NORTH) != n) { ns = ns.setValue(NORTH, n); changed = true; }
        if (state.getValue(EAST) != e) { ns = ns.setValue(EAST, e); changed = true; }
        if (state.getValue(SOUTH) != s) { ns = ns.setValue(SOUTH, s); changed = true; }
        if (state.getValue(WEST) != w) { ns = ns.setValue(WEST, w); changed = true; }
        if (changed) {
            level.setBlockAndUpdate(pos, ns);
        }
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlockEntityIronFrame(pos, state);
    }
}

