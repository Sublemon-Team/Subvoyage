package subvoyage.content.common.type.block.core;

import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import lombok.Getter;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.type.Item;
import mindustry.world.blocks.storage.CoreBlock;
import subvoyage.feature.ext.block.BlockExt;
import subvoyage.feature.ext.block.BlockExtAccessor;
import subvoyage.feature.ext.building.BuildingExt;
import subvoyage.feature.ext.building.BuildingExtAccessor;

public class SvCoreBlock extends CoreBlock implements BlockExtAccessor<SvCoreBlock, SvCoreBlock.SvCoreBuild> {
    @Getter
    private final BlockExt<SvCoreBlock, SvCoreBuild> ext = new BlockExt<>(this);

    public Seq<Item> incineratedItems = new Seq<>();

    public SvCoreBlock(String name) {
        super(name);
    }

    @Override
    protected TextureRegion[] icons() {
        return ext.icons(super::icons);
    }

    public class SvCoreBuild extends CoreBuild implements BuildingExtAccessor<SvCoreBuild> {
        @Getter
        private final BuildingExt<SvCoreBuild> ext = new BuildingExt<>(this);

        @Override
        public void handleItem(Building source, Item item) {
            if(incineratedItems.contains(item)) {
                incinerateEffect(this, source);
                return;
            }
            super.handleItem(source, item);
        }

        @Override
        public void handleStack(Item item, int amount, Teamc source) {
            if(incineratedItems.contains(item)) {
                incinerateEffect(this, this);
                return;
            }
            super.handleStack(item, amount, source);
        }

        @Override
        public void update() {
            super.update();
            incineratedItems.each(i -> items.remove(i, 1000));
        }
    }
}
