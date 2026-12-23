package subvoyage.feature.ui.drawables;

import arc.Events;
import arc.scene.style.TextureRegionDrawable;
import mindustry.game.EventType;
import subvoyage.feature.Feature;

import static arc.Core.atlas;
import static mindustry.gen.Icon.icons;

public class Drawables implements Feature {
    private final String mod;
    private final String[] drawableNames;

    public Drawables(String mod, String...drawableNames) {
        this.mod = mod;
        this.drawableNames = drawableNames;
    }

    @Override
    public void init() {
        Events.on(EventType.ClientLoadEvent.class, e -> {
            for (String drawableName : drawableNames) {
                var name = mod + "-" + drawableName;
                var drawable = atlas.getDrawable(name);
                icons.put(name, (TextureRegionDrawable) drawable);
            }
        });
    }
}
