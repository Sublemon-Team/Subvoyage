package subvoyage.content.atlacian;

import subvoyage.content.atlacian.block.AtlEnvironment;
import subvoyage.content.atlacian.block.AtlStorage;

public class AtlBlocks {
    public static void load() {
        AtlEnvironment.load();
        AtlStorage.load();
    }
}
