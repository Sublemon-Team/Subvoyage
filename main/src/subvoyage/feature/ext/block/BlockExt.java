package subvoyage.feature.ext.block;

import arc.func.Prov;
import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import mindustry.Vars;
import mindustry.content.Planets;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.Env;
import subvoyage.content.atlacian.AtlPlanets;

@RequiredArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BlockExt<T extends Block, B extends Building> {
    public static BuildVisibility atl(BuildVisibility v){
        return new BuildVisibility(() -> {
            if(Vars.state == null || Vars.state.isMenu()) return true;
            if(!v.visible()) return false;

            var rules = Vars.state.rules;
            return rules.planet == AtlPlanets.atlacian
                    || rules.planet == Planets.sun
                    || rules.env == Env.any;
        });
    }

    public static BuildVisibility atl(){
        return atl(BuildVisibility.shown);
    }

    public final T block;
    public final Seq<BlockComponent<T, B>> components = Seq.with();

    public TextureRegion[] icons(Prov<TextureRegion[]> fallback) {
        for(var c : components) {
            var icons = c.icons(block);
            if (icons != null) return icons;
        }
        return fallback.get();
    }
}
