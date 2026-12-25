package net.shadowtek.civilfrontiercore.city.plot;

import net.minecraft.core.BlockPos;

public record Plot(
        BlockPos northWest,
        BlockPos northEast,
        BlockPos southWest,
        BlockPos southEast,
        ZoneType type
){
    public static final int SIZE = 7;
    public static final int RADIUS = 3;

    public static Plot fromCentre(BlockPos pos, ZoneType zone) {
        int midX = pos.getX();
        int midY = pos.getY();
        int midZ = pos.getZ();

        //corner 1
        int cX = midX + RADIUS;
        int cZ = midZ + RADIUS;
        BlockPos c1 = new BlockPos(cX, midY, cZ);
        //corner 2
        cX = midX + RADIUS;
        cZ = midZ - RADIUS;
        BlockPos c2 = new BlockPos(cX, midY, cZ);
        //corner 3
        cX = midX - RADIUS;
        cZ = midZ - RADIUS;
        BlockPos c3 = new BlockPos(cX, midY, cZ);
        //corner 4
        cX = midX - RADIUS;
        cZ = midZ + RADIUS;
        BlockPos c4 = new BlockPos(cX, midY, cZ);

        return new Plot(c1,c2,c3,c4,zone);
    }
    public BlockPos getCenter(){
        BlockPos pos = northWest;
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        int midX = x- RADIUS;
        int midZ = z- RADIUS;

        return new BlockPos(midX,y,midZ);
    }
    public Boolean contains(BlockPos pos){
        int minX = southWest.getX();
        int minZ = southWest.getZ();
        int maxX = northEast.getX();
        int maxZ = northEast.getZ();
        int x = pos.getX();
        int z = pos.getZ();

        boolean contains = x >= minX && x <= maxX
                && z >= minZ && z <= maxZ;

        return contains && pos.getY() == northEast.getY();
    }

    public Boolean intersects(Plot plot){
        return contains(plot.northEast) || contains(plot.northWest) || contains(plot.southWest) || contains(plot.southEast);
    }

    public Plot withZoneType(ZoneType zoneType){
        return new Plot(northWest,northEast,southWest,southEast,zoneType);
    }

    public Integer getArea(){
        return SIZE * SIZE;
    }
}
