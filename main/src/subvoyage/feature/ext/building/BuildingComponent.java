package subvoyage.feature.ext.building;

import mindustry.gen.Building;

public interface BuildingComponent<B extends Building> {
    default void attach(B build) {}
    default void update(B build) {}
    default void draw(B build) {}
}