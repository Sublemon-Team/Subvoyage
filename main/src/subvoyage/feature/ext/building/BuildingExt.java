package subvoyage.feature.ext.building;

import lombok.RequiredArgsConstructor;
import mindustry.gen.Building;

@RequiredArgsConstructor
public class BuildingExt<T extends Building> {
    public final T building;
}
