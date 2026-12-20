package subvoyage.tools.proc;

import arc.graphics.*;
import arc.util.*;

import subvoyage.*;
import subvoyage.tools.GenAtlas.*;
import subvoyage.tools.*;

import java.util.concurrent.*;

import static mindustry.Vars.*;
import static subvoyage.tools.Tools.*;

/**
 * Mirrors the logic from mindustry.tools.Generators#generate("item-icons") for items, liquids and status effects.
 * @author stabu_
 */
public class ItemProcessor implements Processor{
    @Override
    public void process(ExecutorService exec){
        // Items
        content.items().each(Subvoyage::isSubvoyage, item -> submit(exec, item.name + "-ui", () -> {
            GenRegion baseRegion = atlas.find(item.name);
            if(!baseRegion.found()) return;

            String uiIconName = item.name + "-ui";
            if(atlas.has(uiIconName)) return;

            GenRegion uiRegion = new GenRegion(uiIconName, baseRegion.pixmap().copy());
            uiRegion.relativePath = "ui";
            uiRegion.save(true);
        }));

        // Liquids
        content.liquids().each(Subvoyage::isSubvoyage, liquid -> submit(exec, liquid.name + "-ui", () -> {
            GenRegion baseRegion = atlas.find(liquid.name);
            if(!baseRegion.found()) return;

            String uiIconName = liquid.name + "-ui";
            if(atlas.has(uiIconName)) return;

            GenRegion uiRegion = new GenRegion(uiIconName, baseRegion.pixmap().copy());
            uiRegion.relativePath = "ui";
            uiRegion.save(true);
        }));

        // Status Effects
        content.statusEffects().each(Subvoyage::isSubvoyage, effect -> submit(exec, effect.name + "-ui", () -> {
            GenRegion baseRegion = atlas.find(effect.name);
            if(!baseRegion.found()){
                Log.warn("Base region not found for status effect '@'. Skipping.", effect.name);
                return;
            }

            Pixmap tinted = baseRegion.pixmap().copy();
            tinted.each((x, y) -> tinted.setRaw(x, y, Color.muli(tinted.getRaw(x, y), effect.color.rgba())));

            GenRegion mainRegion = new GenRegion(baseRegion.name, tinted);
            mainRegion.relativePath = baseRegion.relativePath;
            mainRegion.save(false);

            String uiIconName = effect.name + "-ui";
            if(!atlas.has(uiIconName)){
                GenRegion uiRegion = new GenRegion(uiIconName, tinted.copy());
                uiRegion.relativePath = "ui";
                uiRegion.save(true);
            }

            tinted.dispose();
        }));
    }
}
