package net.shadowtek.civilfrontiercore.city.zoning;

import net.minecraft.core.Direction;
import net.shadowtek.civilfrontiercore.city.model.GridPos;
import net.shadowtek.civilfrontiercore.city.road.RoadSegment;
import javax.annotation.Nullable;

public class PlotPlanner {

    public @Nullable Plot createNewPlot(RoadSegment roadSegment, Direction direction) {

        if(roadSegment.getLength() > 6 ){
            int z1 = roadSegment.getStartPos().getZ();
            int z2 = roadSegment.getStartPos().getZ();
            int x1 = roadSegment.getStartPos().getX();
            int x2 = roadSegment.getEndPos().getX();

            switch (direction) {
                case NORTH: x1 = x1 + 1; x2 = x2 + 8; break;
                case SOUTH: x1 = x1 - 1; x2 = x2 - 8; break;
                case EAST: z1 = z1 + 1; z2 = z2 + 8; break;
                case WEST: z1 = z1 -1 ; z2 = z2 - 8; break;
                default: System.out.println("No valid direction found for placement!"); return null;
            }

            GridPos corner1 = new GridPos(x1,z1);
            GridPos corner2 = new GridPos(x1,z2);
            GridPos corner3 = new GridPos(x2,z2);
            GridPos corner4 = new GridPos(x2,z1);

            System.out.println("New plot sized: " + roadSegment.getLength() + "X7, created with corner 1 at: " + corner1.getCoords() + ", Corner 3 at: " + corner3.getCoords());
            return new Plot(corner1, corner2, corner3, corner4);
        }

        else{
            System.out.println("Road too short for minimum plot-size of 7x7");
            return null;
        }
    }

}
