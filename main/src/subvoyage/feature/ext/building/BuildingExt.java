package subvoyage.feature.ext.building;

import arc.struct.Seq;
import lombok.RequiredArgsConstructor;
import mindustry.gen.Building;

@RequiredArgsConstructor
public class BuildingExt<T extends Building> {
    public final T building;
    public final Seq<BuildingComponent<T>> components = Seq.with();
}
