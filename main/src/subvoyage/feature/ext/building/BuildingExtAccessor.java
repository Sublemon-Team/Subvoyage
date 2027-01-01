package subvoyage.feature.ext.building;

import mindustry.gen.Building;

public interface BuildingExtAccessor<T extends Building> {
    BuildingExt<T> getExt();

    default void components(BuildingComponent<T>[] components) {
        getExt().components.addAll(components);
    };
}
