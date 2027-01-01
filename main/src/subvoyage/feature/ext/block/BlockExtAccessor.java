package subvoyage.feature.ext.block;

import mindustry.world.Block;

public interface BlockExtAccessor<T extends Block> {
    BlockExt<T> getExt();
}
