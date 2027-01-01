package subvoyage.feature.ext.block;

import arc.func.Func;
import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import mindustry.Vars;
import mindustry.content.Planets;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.Env;
import subvoyage.content.SvPlanets;
import subvoyage.feature.ext.building.BuildingExtAccessor;

import java.util.function.Consumer;

@RequiredArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlockExt<T extends Block> {
    public static BuildVisibility atl(BuildVisibility v){
        return new BuildVisibility(() -> {
            if(Vars.state == null || Vars.state.isMenu()) return true;
            if(!v.visible()) return false;

            var rules = Vars.state.rules;
            return rules.planet == SvPlanets.atlacian
                    || rules.planet == Planets.sun
                    || rules.env == Env.any;
        });
    }

    public static BuildVisibility atl(){
        return atl(BuildVisibility.shown);
    }

    public static <K extends Block> void overrideIcons(BlockExtAccessor<K> acc, Func<K, TextureRegion[]> icons) {
        var ext = acc.getExt();
        ext.setIcons(icons);
    }



    public final T block;

    Func<T, TextureRegion[]> icons = null;
    Seq<Consumer<BuildingExtAccessor<?>>> onBuilding = Seq.with();
}
