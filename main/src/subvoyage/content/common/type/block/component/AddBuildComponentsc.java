package subvoyage.content.common.type.block.component;

import mindustry.gen.Building;
import mindustry.world.Block;
import subvoyage.feature.ext.block.BlockComponent;
import subvoyage.feature.ext.building.BuildingComponent;
import subvoyage.feature.ext.building.BuildingExtAccessor;

public class AddBuildComponentsc<T extends Block, B extends Building> implements BlockComponent<T, B> {
    private final BuildingComponent<B>[] components;

    public AddBuildComponentsc(BuildingComponent<B>... comps) {
        components = comps;
    }

    @Override
    public void onBuilding(BuildingExtAccessor<B> acc) {
        acc.components(components);
    }
}
