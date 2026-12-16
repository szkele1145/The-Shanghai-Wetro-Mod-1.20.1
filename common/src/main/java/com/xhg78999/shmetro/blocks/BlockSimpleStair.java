package com.xhg78999.shmetro.blocks;

import com.xhg78999.shmetro.Blocks;
import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockSimpleStair
extends BlockDirectionalMapper
implements IBlock {
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public BlockSimpleStair(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext context) {
        Direction facing = IBlock.getStatePropertySafe(state, FACING);
        return Shapes.or(
            IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 8, 16, facing),
            IBlock.getVoxelShapeByDirection(0, 8, 0, 16, 16, 8, facing)
        );
    }

    public VoxelShape getOcclusionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return Shapes.empty();
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection();
        if (facing == null || facing.getAxis() == Direction.Axis.Y) {
            facing = Direction.NORTH;
        }
        Level level = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockPos posRight = blockPos.relative(facing.getOpposite());
        BlockPos posLeft = blockPos.relative(facing.getClockWise());
        Block floorStair = Blocks.FLOOR_STAIR.get();
        boolean hasLeft = level.getBlockState(posLeft).getBlock() == floorStair;
        boolean hasRight = level.getBlockState(posRight).getBlock() == floorStair;
        return this.defaultBlockState()
            .setValue(FACING, facing)
            .setValue(LEFT, hasLeft)
            .setValue(RIGHT, hasRight);
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public BlockState updateShape(BlockState state, Direction dir, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        Direction facing = IBlock.getStatePropertySafe(state, FACING);
        if (facing == null || facing.getAxis() == Direction.Axis.Y) {
            facing = Direction.NORTH;
        }
        BlockPos posRight = pos.relative(facing.getOpposite());
        BlockPos posLeft = pos.relative(facing.getClockWise());
        Block floorStair = Blocks.FLOOR_STAIR.get();
        boolean hasLeft = world.getBlockState(posLeft).getBlock() == floorStair;
        boolean hasRight = world.getBlockState(posRight).getBlock() == floorStair;
        return state
            .setValue(FACING, facing)
            .setValue(LEFT, hasLeft)
            .setValue(RIGHT, hasRight);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT);
    }
}

