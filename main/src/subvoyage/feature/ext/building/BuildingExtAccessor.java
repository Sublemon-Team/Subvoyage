package subvoyage.feature.ext.building;

import mindustry.gen.Building;

public interface BuildingExtAccessor<T extends Building> {
    BuildingExt<T> getExt();

    default <E extends Building> BuildingExtAccessor<E> cast() {
        return (BuildingExtAccessor<E>) this;
    }
}
