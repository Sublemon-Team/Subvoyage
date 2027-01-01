package subvoyage.feature.ext.block;

import arc.graphics.g2d.TextureRegion;
import arc.util.Nullable;
import mindustry.gen.Building;
import mindustry.world.Block;
import subvoyage.feature.ext.building.BuildingExtAccessor;

public interface BlockComponent<T extends Block, B extends Building> {
    default void attach(Block block) {}
    default void onBuilding(BuildingExtAccessor<B> acc) {}

    default @Nullable TextureRegion[] icons(T block) { return null; }
}
