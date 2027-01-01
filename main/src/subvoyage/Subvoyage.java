package subvoyage;

import arc.Core;
import arc.Events;
import arc.struct.Seq;
import mindustry.ctype.Content;
import mindustry.ctype.MappableContent;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.game.EventType.FileTreeInitEvent;
import mindustry.mod.Mod;
import subvoyage.annotations.Annotations.EnsureLoad;
import subvoyage.annotations.Annotations.LoadRegs;
import subvoyage.content.atlacian.*;
import subvoyage.core.SvPal;
import subvoyage.core.graphics.mesh.AuroraMesh;
import subvoyage.feature.Feature;
import subvoyage.feature.ui.drawables.Drawables;
import subvoyage.feature.ui.fonticons.FontIcons;
import subvoyage.feature.ui.modcard.ModCard;
import subvoyage.feature.ui.modsettings.ModSettings;
import subvoyage.gen.Regions;
import subvoyage.gen.SvContentRegionRegistry;
import subvoyage.gen.SvEntityMapping;
import subvoyage.gen.SvSounds;

import java.util.Objects;

import static mindustry.Vars.content;
import static mindustry.Vars.headless;

/**
 * The mod's main mod class. Contains static references to other modules.
 * @author Avant Team
 */
@LoadRegs("error")
@EnsureLoad
public class Subvoyage extends Mod{
    public static boolean tools = false;
    public static final String ID = "subvoyage";

    public Subvoyage(){
        this(false);
    }

    public Subvoyage(boolean tools){
        Subvoyage.tools = tools;

        Seq.<Feature>with().each(Feature::init);

        if(headless) return;

        Seq.with(
                new FontIcons(ID),
                new ModCard(ID),
                new ModSettings(),
                new Drawables(ID, "atlacian")
        ).each(Feature::init);

        Events.on(FileTreeInitEvent.class, e -> {
            Core.app.post(SvSounds::load);
            Core.app.post(AtlShaders::load);
        });
        Events.on(ContentInitEvent.class, e -> {
            Regions.load();

            content.each(content -> {
                if(!isSubvoyage(content)) return;
                if(!(content instanceof MappableContent mappable)) return;

                SvContentRegionRegistry.load(mappable);
            });
        });
    }

    @Override
    public void init(){
        SvPal.init();
    }

    @Override
    public void loadContent(){
        AtlTeam.load();

        AtlItems.load();
        AtlBlocks.load();
        AtlPlanets.load();

        AtlLoadouts.load();

        SvEntityMapping.init();

        AuroraMesh.load();
    }

    public static boolean isSubvoyage(Content content){
        var mod = content.minfo.mod;
        return mod != null && mod.name.equals(ID);
    }

    public static boolean isDevelopment() {
        return System.getenv("DEVELOPMENT") != null || !Objects.equals(System.getenv("DEVELOPMENT"), "false");
    }
}