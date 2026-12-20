package subvoyage;

import arc.*;
import arc.graphics.g2d.TextureRegion;
import arc.scene.Element;
import arc.scene.Group;
import arc.scene.ui.Button;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Table;
import arc.util.*;
import mindustry.Vars;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.gen.Icon;
import mindustry.mod.*;
import mindustry.ui.BorderImage;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.*;
import subvoyage.annotations.Annotations.*;
import subvoyage.gen.*;

import static mindustry.Vars.*;

/**
 * The mod's main mod class. Contains static references to other modules.
 * @author Avant Team
 */
@LoadRegs("error")
@EnsureLoad
public class Subvoyage extends Mod{
    public static boolean tools = false;

    public Subvoyage(){
        this(false);
    }

    public Subvoyage(boolean tools){
        Subvoyage.tools = tools;

        if(!headless){
            Events.on(FileTreeInitEvent.class, e -> Core.app.post(SvSounds::load));
            Events.on(ClientLoadEvent.class, e -> {});
        }

        Events.on(ContentInitEvent.class, e -> {
            if(!headless){
                Regions.load();
                content.each(content -> {
                    if(isSubvoyage(content) && content instanceof MappableContent mContent){
                        SvContentRegionRegistry.load(mContent);
                    }
                });
            }
        });
    }

    @Override
    public void init(){
    }

    @Override
    public void loadContent(){
        SvEntityMapping.init();
    }

    public static boolean isSubvoyage(Content content){
        return content.minfo.mod != null && content.minfo.mod.name.equals("subvoyage");
    }
}