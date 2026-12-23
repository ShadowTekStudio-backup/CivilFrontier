package net.shadowtek.civilfrontiercore.neoforge.block;

import java.util.HashMap;
import java.util.Map;

/** A snapshot of one horizontal layer, including proposed placements. */
final class RoadLayout {
    enum Axis { X, Z }

    @FunctionalInterface
    interface Grid {
        // Null denotes a cell without a road.
        Axis at(int x, int z);
    }

    // The blockstate JSON uses the sum of the connected direction bits.
    static final int NORTH = 1, EAST = 2, SOUTH = 4, WEST = 8;
    private static final int NS = NORTH | SOUTH, EW = EAST | WEST;

    record Tile(int connections, Axis axis) {
        boolean junction() {
            return (connections & NS) != 0 && (connections & EW) != 0;
        }

        int radiusX() {
            return junction() || axis == Axis.Z ? 1 : 0;
        }

        int radiusZ() {
            return junction() || axis == Axis.X ? 1 : 0;
        }
    }

    record Cell(int x, int z) {}

    // Only visible models supply a footprint. Junctions cover their hidden arms.
    Cell owner(int x, int z) {
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = z - 1; j <= z + 1; j++) {
                Tile tile = tile(i, j);
                if (tile == null) continue;
                if (tile.junction()) return new Cell(i, j);
                if (Math.abs(i - x) <= tile.radiusX() && Math.abs(j - z) <= tile.radiusZ()
                        && !hidden(i, j)) return new Cell(i, j);
            }
        }
        return null;
    }

    private final Grid grid;
    private final Map<Cell, Tile> tiles = new HashMap<>();

    RoadLayout(Grid grid) {
        this.grid = grid;
    }

    Tile tile(int x, int z) {
        Cell cell = new Cell(x, z);
        if (tiles.containsKey(cell)) return tiles.get(cell);

        Axis axis = grid.at(x, z);
        Tile result = null;
        if (axis != null) {
            int mask = 0;
            if (grid.at(x, z - 1) != null) mask |= NORTH;
            if (grid.at(x + 1, z) != null) mask |= EAST;
            if (grid.at(x, z + 1) != null) mask |= SOUTH;
            if (grid.at(x - 1, z) != null) mask |= WEST;
            if (mask != 0 && (mask & EW) == 0) axis = Axis.Z;
            if (mask != 0 && (mask & NS) == 0) axis = Axis.X;
            result = new Tile(mask, axis);
        }
        tiles.put(cell, result);
        return result;
    }

    boolean hidden(int x, int z) {
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = z - 1; j <= z + 1; j++) {
                if (i == x && j == z) continue;
                Tile nearby = tile(i, j);
                if (nearby != null && nearby.junction()) return true;
            }
        }
        return false;
    }

    // A change affects adjacent connections and visibility one cell beyond them.
    boolean validAround(int x, int z) {
        for (int i = x - 2; i <= x + 2; i++) {
            for (int j = z - 2; j <= z + 2; j++) {
                Tile a = tile(i, j);
                if (a == null || (!a.junction() && hidden(i, j))) continue;
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (dx == 0 && dz == 0) continue;
                        Tile b = tile(i + dx, j + dz);
                        if (b == null) continue;
                        // Only the four arms may share a junction's footprint.
                        if (a.junction() && Math.abs(dx) == 1 && Math.abs(dz) == 1) return false;
                        if (Math.abs(dx) <= a.radiusX() + b.radiusX()
                                && Math.abs(dz) <= a.radiusZ() + b.radiusZ()
                                && (b.junction() || !hidden(i + dx, j + dz))) return false;
                    }
                }
            }
        }
        return true;
    }
}
