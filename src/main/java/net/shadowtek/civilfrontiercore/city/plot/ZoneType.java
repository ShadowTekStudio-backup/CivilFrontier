package net.shadowtek.civilfrontiercore.city.plot;

import net.minecraft.util.StringRepresentable;

public enum ZoneType implements StringRepresentable {
    RESIDENTIAL("residential"),
    COMMERCIAL("commercial"),
    INDUSTRIAL("industrial");
    private final String zoneType;
    ZoneType(String name) {
        this.zoneType = name;
    }

    @Override
    public String getSerializedName() {
        return zoneType;
    }
}
