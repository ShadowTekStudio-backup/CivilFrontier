package net.shadowtek.civilfrontiercore.city.zoning;

import net.shadowtek.civilfrontiercore.city.model.GridPos;

public record Plot(GridPos corner1, GridPos corner2, GridPos corner3, GridPos corner4) {
    public Plot(GridPos corner1, GridPos corner2, GridPos corner3, GridPos corner4) {
        this.corner1 = corner1;
        this.corner2 = corner2;
        this.corner3 = corner3;
        this.corner4 = corner4;
    }
}
