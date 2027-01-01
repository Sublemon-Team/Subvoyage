package subvoyage.content.block;

import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;
import subvoyage.content.SvTeam;
import subvoyage.content.type.block.core.SvCoreBlock;

import static mindustry.content.Items.copper;
import static mindustry.type.ItemStack.with;
import static subvoyage.content.SvItems.*;
import static subvoyage.feature.ext.block.BlockExt.atl;
import static subvoyage.feature.ext.block.BlockExt.overrideIcons;

public class SvStorage {
    public static Block
        corePuffer;

    private static final BuildVisibility coreZone = new BuildVisibility(() -> {
        if(Vars.indexer.isBlockPresent(Blocks.coreZone)) return true;

        var rules = Vars.state == null ? null : Vars.state.rules;
        return rules != null
                && rules.objectiveFlags != null
                && rules.objectiveFlags.contains("coreZone");
    });

    public static void load() {
        corePuffer = new SvCoreBlock("core-puffer") {{
            requirements(Category.effect, atl(coreZone),
                    with(spaclanium, 400, corallite, 400, clay, 150));
            overrideIcons(this, block ->
                    new TextureRegion[]{region, teamRegions[SvTeam.melius.id]});

            //unitType = commute;
            unitCapModifier = 12;

            alwaysUnlocked = true;
            isFirstTier = true;
            requiresCoreZone = true;

            health = 4000;
            itemCapacity = 3000;
            size = 4;

            incinerateNonBuildable = true;
            incineratedItems = Seq.with(copper, crude);
            placeableLiquid = true;

            squareSprite = false;
        }};
    }
}
