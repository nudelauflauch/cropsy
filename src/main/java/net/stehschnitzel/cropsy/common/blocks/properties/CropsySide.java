package net.stehschnitzel.cropsy.common.blocks.properties;

import net.minecraft.util.StringRepresentable;

public enum CropsySide implements StringRepresentable {
    UP("up"),
    FLAT("flat"),
    NONE("none");

    private final String name;

    private CropsySide(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
