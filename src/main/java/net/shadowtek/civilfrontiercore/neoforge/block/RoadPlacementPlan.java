package net.shadowtek.civilfrontiercore.neoforge.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public record RoadPlacementPlan(Status status, int length, Direction.Axis axis, Set<BlockPos> planned,
                                Set<BlockPos> blocked, Map<BlockPos, BlockState> models, Set<BlockPos> surface) {
    public enum Status { READY, MISSING_START, ALIGN, HEIGHT, SELECT_END, BLOCKED, OVERLAP, SHORTAGE, UNLOADED }

    private static RoadPlacementPlan empty(Status status) {
        return new RoadPlacementPlan(status, 0, Direction.Axis.Z, Set.of(), Set.of(), Map.of(), Set.of());
    }

    // Both the cursor and the actual click supply the raw hit, including invisible road edges.
    public static RoadPlacementPlan create(Level level, RoadBlock road, BlockPos start, BlockPos hit,
                                           Direction face, int available, boolean creative) {
        if (level.isClientSide() && !level.hasChunkAt(start)) return empty(Status.UNLOADED);
        if (!level.getBlockState(start).is(road)) return empty(Status.MISSING_START);
        BlockPos clicked = road.resolveClick(level, hit);
        BlockPos end = level.getBlockState(clicked).is(road) ? clicked : clicked.relative(face);
        if (start.getY() != end.getY()) return empty(Status.HEIGHT);
        int dx = Integer.compare(end.getX(), start.getX());
        int dz = Integer.compare(end.getZ(), start.getZ());
        if (dx != 0 && dz != 0) return empty(Status.ALIGN);
        if (dx == 0 && dz == 0) return empty(Status.SELECT_END);

        int length = start.distManhattan(end);
        Direction.Axis axis = dx != 0 ? Direction.Axis.X : Direction.Axis.Z;
        Set<BlockPos> planned = new LinkedHashSet<>();
        Set<BlockPos> blocked = new HashSet<>();
        for (int i = 1; i <= length; i++) {
            BlockPos pos = start.offset(dx * i, 0, dz * i);
            if (level.isClientSide() && !level.hasChunkAt(pos)) return empty(Status.UNLOADED);
            BlockState state = level.getBlockState(pos);
            if (state.is(road)) continue;
            planned.add(pos);
            if (!state.is(BlockInit.ROAD_COLLISION.get()) && !state.canBeReplaced()) blocked.add(pos);
        }

        RoadLayout layout = road.layout(level, start.getY(), planned, axis);
        Map<BlockPos, BlockState> models = new HashMap<>();
        boolean overlap = false;
        for (BlockPos pos : planned) {
            if (!layout.validAround(pos.getX(), pos.getZ())) overlap = true;
            blocked.addAll(road.obstacles(level, layout, pos));
            if (!level.isClientSide()) continue;
            for (BlockPos cell : RoadBlock.affected(pos)) {
                BlockState predicted = road.predictedState(layout, cell);
                if (predicted != null && predicted.getRenderShape() == RenderShape.MODEL
                        && predicted != level.getBlockState(cell)) {
                    models.put(cell.immutable(), predicted);
                }
            }
        }
        Status status = !blocked.isEmpty() ? Status.BLOCKED : overlap ? Status.OVERLAP
                : !creative && planned.size() > available ? Status.SHORTAGE : Status.READY;
        Set<BlockPos> surface = new HashSet<>();
        for (BlockPos pos : models.keySet()) {
            RoadLayout.Tile tile = layout.tile(pos.getX(), pos.getZ());
            int x = tile.radiusX(), z = tile.radiusZ();
            for (BlockPos cell : BlockPos.betweenClosed(pos.offset(-x, 0, -z), pos.offset(x, 0, z))) {
                surface.add(cell.immutable());
            }
        }
        return new RoadPlacementPlan(status, length, axis, planned, blocked, models, surface);
    }
}
