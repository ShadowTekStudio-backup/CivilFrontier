package net.shadowtek.civilfrontiercore.city.model;

public record GridPos(int x, int z) {

    public GridPos(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public int getX() {
        return x;
    }
    public int getZ() {
        return z;
    }
    public String getCoords() {
        return String.format("%d,%d", x, z);
    }

}
