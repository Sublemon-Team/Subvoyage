package subvoyage.feature.ui.fonticons;

import arc.Core;
import arc.Events;
import arc.files.Fi;
import arc.graphics.g2d.Font;
import arc.math.geom.Vec2;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Nullable;
import arc.util.Scaling;
import arc.util.io.PropertiesUtils;
import lombok.RequiredArgsConstructor;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.ui.Fonts;
import subvoyage.feature.Feature;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class FontIcons implements Feature {
    private static int lastAvailable = 128;

    private static final String ICONS_DIRECTORY = "icons";
    private static final String ICONS_FILE_SUFFIX = ".icons.properties";
    private static final Pattern ICON_PATTERN = Pattern.compile("fi\\[([^\\]]+)]");

    private final String mod;

    private ObjectMap<String,Integer> icons = new ObjectMap<>();

    @Override
    public void init() {
        Events.on(EventType.ClientLoadEvent.class, e -> onClientLoad());
    }

    private void onClientLoad() {
        var iconsFi = getIconsFi();
        if(iconsFi == null) {
            Log.warn("[@:FontIcons] Icons file doesn't exist.", mod);
            return;
        }

        var iconsData = read(iconsFi);
        updateGlyphs(iconsData);
        updateBundles();
    }

    private void updateGlyphs(ObjectMap<String, FontIconData> iconsData) {
        var fonts = Seq.with(Fonts.def, Fonts.outline);
        var uitex = Core.atlas.find("logo").texture;
        int size = (int)(Fonts.def.getData().lineHeight/Fonts.def.getData().scaleY);

        for (FontIconData icon : iconsData.values()) {
            var region = Core.atlas.find(icon.getTexture());
            if(!region.found()) {
                Log.warn("[@:FontIcons] Texture not found for icon: @", mod, icon.getId());
                continue;
            }
            if(region.texture != uitex && region.found()) {
                Log.warn("[@:FontIcons] Texture is not in UI atlas for icon: @", mod, icon.getId());
                continue;
            }
            var id = lastAvailable();
            int wsize = (int) (size * icon.width);
            int hsize = (int) (size * icon.height);
            Vec2 out = Scaling.fit.apply(region.width, region.height, wsize, hsize);
            Font.Glyph glyph = new Font.Glyph();
            glyph.id = id;
            glyph.srcX = 0;
            glyph.srcY = 0;
            glyph.width = (int) out.x;
            glyph.height = (int) out.y;
            glyph.u = region.u;
            glyph.v = region.v2;
            glyph.u2 = region.u2;
            glyph.v2 = region.v;
            glyph.xoffset = 0;
            glyph.yoffset = -hsize;
            glyph.xadvance = wsize + icon.advance;
            glyph.kerning = null;
            glyph.fixedWidth = true;
            glyph.page = 0;

            fonts.each(f -> f.getData().setGlyph(id, glyph));
            icons.put(icon.getId(), id);

            Log.debug("[@:FontIcons] Loaded glyph with id @ for icon: @", mod, id, icon.getId());
        }
    }

    private void updateBundles() {
        Log.info("[@:FontIcons] Updating bundles", mod);
        String prefix = mod + "-";
        var bundle = Core.bundle;

        while (bundle != null) {
            var props = bundle.getProperties();
            props.each((k, v) -> {
                if (!v.contains("fi[")) return;

                var matcher = ICON_PATTERN.matcher(v);
                var sb = new StringBuilder();
                boolean changed = false;

                while (matcher.find()) {
                    var full = matcher.group(1);

                    if (!full.startsWith(prefix)) {
                        matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                        continue;
                    }

                    var name = full.substring(prefix.length());
                    var ch = icons.get(name);
                    if (ch != null) {
                        matcher.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf((char) ch.intValue())));
                        changed = true;
                    } else {
                        Log.warn("[@:FontIcons] Unknown icon '@' in bundle key '@'", mod, full, k);
                        matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                    }
                }

                if (changed) {
                    matcher.appendTail(sb);
                    props.put(k, sb.toString());
                }
            });
            bundle = bundle.getParent();
        }
    }

    @Nullable
    private Fi getIconsFi() {
        var modRoot = Vars.mods.getMod(mod).root;
        var iconsFolder = modRoot.child(ICONS_DIRECTORY);
        if(!iconsFolder.exists()) {
            Log.warn("[FontIcons] Icons folder doesn't exist for mod: %s", mod);
            return null;
        }

        return iconsFolder.child(mod+ICONS_FILE_SUFFIX);
    }

    private ObjectMap<String, FontIconData> read(Fi iconsFi) {
        var lines = new ObjectMap<String, String>();
        PropertiesUtils.load(lines, iconsFi.reader());

        var result = new ObjectMap<String, FontIconData>();

        var lastData = new FontIconData();
        for (ObjectMap.Entry<String, String> line : lines) {
            var key = line.key.split("\\.", 2);
            var id = key[0];

            // new entry
            if(!Objects.equals(lastData.getId(), id)) {
                if(lastData.getId() != null)
                    result.put(lastData.getId(), lastData);
                lastData = new FontIconData();
                lastData.setId(id);
            }

            var setting = key.length > 1 ? key[1] : "texture";
            var val = line.value;

            switch (setting) {
                case "texture":
                    lastData.setTexture(val);
                    break;
                case "width":
                    float w = Float.parseFloat(val);
                    lastData.setWidth(w);
                    break;
                case "height":
                    float h = Float.parseFloat(val);
                    lastData.setHeight(h);
                    break;
                case "advance":
                    int adv = Integer.parseInt(val);
                    lastData.setAdvance(adv);
                    break;
            }
        }

        if(lastData.getId() != null)
            result.put(lastData.getId(), lastData);

        return result;
    }

    private int lastAvailable() {
        for (int i = lastAvailable; i < 65536; i++) {
            if(isAvailable(i)) {
                lastAvailable = i;
                break;
            }
        }
        return lastAvailable;
    }

    private boolean isAvailable(int glyph) {
        return font().getGlyph((char) glyph) == null || font().getGlyph((char) glyph) == font().missingGlyph || !font().hasGlyph((char) glyph);
    }

    private Font.FontData font() {
        return Fonts.def.getData();
    }
}
