package net.shadowtek.civilfrontiercore.city.road;

import net.shadowtek.civilfrontiercore.city.model.GridPos;

public record RoadSegment(GridPos startPos, GridPos endPos) {

    public RoadSegment(GridPos startPos, GridPos endPos) {
        this.startPos = startPos;
        this.endPos = endPos;
    }

    public int getLength() {
        return endPos.getX() - startPos.getX();
    }
    public GridPos getStartPos() {
        return startPos;
    }
    public GridPos getEndPos() {
        return endPos;
    }

}
