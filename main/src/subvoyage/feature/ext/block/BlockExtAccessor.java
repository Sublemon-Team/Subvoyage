package subvoyage.feature.ext.block;

import mindustry.gen.Building;
import mindustry.world.Block;

public interface BlockExtAccessor<T extends Block, B extends Building> {
    BlockExt<T, B> getExt();

    default void components(BlockComponent<T, B>... comps) {
        getExt().components.addAll(comps);
    }
}
