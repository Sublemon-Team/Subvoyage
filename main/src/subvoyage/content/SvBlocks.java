package subvoyage.content;

import subvoyage.content.block.SvEnvironment;
import subvoyage.content.block.SvStorage;

public class SvBlocks {
    public static void load() {
        SvEnvironment.load();
        SvStorage.load();
    }
}
