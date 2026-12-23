package net.shadowtek.civilfrontiercore.neoforge.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;

import java.util.HashSet;
import java.util.Set;

public class RoadBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final IntegerProperty CONNECTIONS = IntegerProperty.create("connections", 0, 15);
    private static final BooleanProperty HIDDEN = BooleanProperty.create("hidden");

    public RoadBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Z)
                .setValue(CONNECTIONS, 0).setValue(HIDDEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, CONNECTIONS, HIDDEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction.Axis axis = context.getHorizontalDirection().getAxis();
        if (!canPlaceRoads(context.getLevel(), Set.of(pos), axis)) return null;
        return defaultBlockState().setValue(AXIS, axis);
    }

    RoadLayout layout(LevelReader level, int y, Set<BlockPos> planned, Direction.Axis axis) {
        return new RoadLayout((x, z) -> {
            BlockPos pos = new BlockPos(x, y, z);
            Direction.Axis direction = axis;
            if (!planned.contains(pos)) {
                BlockState state = level.getBlockState(pos);
                if (!state.is(this)) return null;
                direction = state.getValue(AXIS);
            }
            return direction == Direction.Axis.X ? RoadLayout.Axis.X : RoadLayout.Axis.Z;
        });
    }

    public boolean canPlaceRoads(Level level, Set<BlockPos> planned, Direction.Axis axis) {
        if (planned.isEmpty()) return true;
        RoadLayout layout = layout(level, planned.iterator().next().getY(), planned, axis);
        return planned.stream().allMatch(pos -> layout.validAround(pos.getX(), pos.getZ())
                && obstacles(level, layout, pos).isEmpty());
    }

    Set<BlockPos> obstacles(Level level, RoadLayout layout, BlockPos pos) {
        Set<BlockPos> blocked = new HashSet<>();
        // A new connection can widen the adjacent tile into a junction.
        for (BlockPos cell : affected(pos)) {
            RoadLayout.Cell owner = layout.owner(cell.getX(), cell.getZ());
            if (!affectedOwner(pos, owner)) continue;
            if (level.isOutsideBuildHeight(cell) || !level.getWorldBorder().isWithinBounds(cell)) {
                blocked.add(cell.immutable());
                continue;
            }
            BlockState state = level.getBlockState(cell);
            if (state.is(this) || state.is(BlockInit.ROAD_COLLISION.get())) continue;
            if (!state.canBeReplaced() || !level.isUnobstructed(
                    BlockInit.ROAD_COLLISION.get().defaultBlockState(), cell, CollisionContext.empty())) {
                blocked.add(cell.immutable());
            }
        }
        return blocked;
    }

    static Iterable<BlockPos> affected(BlockPos pos) {
        return BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 0, 2));
    }

    private static boolean affectedOwner(BlockPos pos, RoadLayout.Cell owner) {
        return owner != null && Math.abs(owner.x() - pos.getX()) + Math.abs(owner.z() - pos.getZ()) <= 1;
    }

    public BlockPos resolveClick(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(BlockInit.ROAD_COLLISION.get())) return pos;
        return surfaceOwner(level, pos);
    }

    private BlockPos surfaceOwner(Level level, BlockPos pos) {
        RoadLayout.Cell owner = layout(level, pos.getY(), Set.of(), Direction.Axis.Z)
                .owner(pos.getX(), pos.getZ());
        return owner == null ? pos : new BlockPos(owner.x(), pos.getY(), owner.z());
    }

    void scheduleRepair(Level level, BlockPos pos) {
        BlockPos owner = surfaceOwner(level, pos);
        if (level.getBlockState(owner).is(this)) level.scheduleTick(owner, this, 1);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RoadCollisionBlock.SURFACE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) syncSurface(level, Set.of(pos));
    }

    // Apply only the finished route, never the temporary ends of a partially built line.
    public void syncSurface(Level level, Set<BlockPos> changed) {
        if (changed.isEmpty()) return;
        RoadLayout layout = layout(level, changed.iterator().next().getY(), Set.of(), Direction.Axis.Z);
        Block surface = BlockInit.ROAD_COLLISION.get();
        for (BlockPos origin : changed) {
            for (BlockPos cell : affected(origin)) {
                BlockState current = level.getBlockState(cell);
                if (current.is(this)) continue;
                RoadLayout.Cell owner = layout.owner(cell.getX(), cell.getZ());
                if (owner == null && current.is(surface)) {
                    level.removeBlock(cell.immutable(), false);
                } else if (affectedOwner(origin, owner) && current.canBeReplaced()) {
                    // During onRemove the original cell is still being written by LevelChunk.
                    if (cell.equals(origin)) {
                        scheduleRepair(level, origin);
                        continue;
                    }
                    level.setBlock(cell.immutable(), surface.defaultBlockState(), UPDATE_ALL);
                }
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        syncSurface(level, Set.of(pos));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(HIDDEN) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide() && !old.is(this)) refresh(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (!level.isClientSide() && !next.is(this)) {
            refresh(level, pos);
            syncSurface(level, Set.of(pos));
        }
    }

    BlockState predictedState(RoadLayout layout, BlockPos pos) {
        int x = pos.getX(), z = pos.getZ();
        RoadLayout.Tile tile = layout.tile(x, z);
        if (tile == null) return null;
        return defaultBlockState().setValue(CONNECTIONS, tile.connections())
                .setValue(AXIS, tile.axis() == RoadLayout.Axis.X ? Direction.Axis.X : Direction.Axis.Z)
                .setValue(HIDDEN, !tile.junction() && layout.hidden(x, z));
    }

    private void refresh(Level level, BlockPos origin) {
        RoadLayout layout = layout(level, origin.getY(), Set.of(), Direction.Axis.Z);
        for (BlockPos pos : affected(origin)) {
            BlockState updated = predictedState(layout, pos);
            if (updated != null && level.getBlockState(pos) != updated) {
                level.setBlock(pos.immutable(), updated, UPDATE_CLIENTS);
            }
        }
    }
}
