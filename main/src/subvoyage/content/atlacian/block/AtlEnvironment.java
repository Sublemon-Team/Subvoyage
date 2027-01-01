package subvoyage.content.atlacian.block;

import arc.Core;
import arc.func.Cons;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.blocks.environment.*;
import mindustry.world.meta.Attribute;
import subvoyage.content.atlacian.AtlAttribute;
import subvoyage.content.atlacian.AtlItems;

public class AtlEnvironment {
    public static Block
    //floors
    legartyteStone, darkLegartyteStone, legarflaveStone, legarmuscStone, archalyteStone, darkArchalyteStone, agariteStone,
    sodaliteStone, darkSodaliteStone, hardWater, darkHardWater, crudesQuarry, sulfurSand, cracks,
    //ores
    oreSpaclanium,oreCorallite,oreSulfur,oreIridium,oreChromium,
    wallOreSpaclanium, wallOreCorallite, wallOreIridium, wallOreChromium,
    //walls
    legartyteWall, legarflaveWall, legarmuscWall, archalyteWall, agariteWall, sodaliteWall,
    //props
    legartyteBoulder, darkLegartyteBoulder, archalyteBoulder, archalyteSpikes, agariteBoulder, agariteBlocks, sodaliteBoulder,
    sodaliteBlocks, muscTree
    ;

    // legaryellowStone -> legarflaveStone
    // legargreenStone -> legarmuscStone
    // agaryte -> agarite
    // sodilate -> sodalite

    private static final Cons<Floor>
    NONE = f -> {},
    LEGARTYTE = f -> {},
    ARCHALYTE = f -> {},
    AGARITE = f -> {},
    SODALITE = f -> f.attributes.set(AtlAttribute.sodalite, 1f);

    public static void load() {
        legartyteStone = atlacianFloor("legartyte-stone", LEGARTYTE);
        darkLegartyteStone = atlacianFloor("dark-legartyte-stone", LEGARTYTE);
        legarflaveStone = atlacianFloor("legaryellow-stone", LEGARTYTE);
        legarmuscStone = atlacianFloor("legargreen-stone", LEGARTYTE);
        archalyteStone = atlacianFloor("archalyte-stone", ARCHALYTE);
        darkArchalyteStone = atlacianFloor("dark-archalyte-stone", ARCHALYTE);
        agariteStone = atlacianFloor("agaryte-stone", AGARITE);
        sodaliteStone = atlacianFloor("sodilate", SODALITE);
        darkSodaliteStone = atlacianFloor("dark-sodilate", SODALITE);
        hardWater = hardWaterFloor("hard-water", 0.5f);
        darkHardWater = hardWaterFloor("dark-hard-water", 0.45f);
        crudesQuarry = new SteamVent("crudes-quarry") {{
            parent = blendGroup = legartyteStone;
            attributes.set(AtlAttribute.crude, 1f);
            effect = Fx.none;
            variants = 2;
        }};
        sulfurSand = hydrocycloneFloor("sulfur-sand", AtlItems.sulfur, NONE);
        ((Floor) Blocks.water).supportsOverlay = true;

        oreSpaclanium = new OreBlock(AtlItems.spaclanium);
        oreCorallite = new OreBlock(AtlItems.corallite);
        oreSulfur = new OreBlock(AtlItems.sulfur);
        oreIridium = new OreBlock(AtlItems.iridium);
        oreChromium = new OreBlock(AtlItems.chrome);
        wallOreSpaclanium = oreWall(AtlItems.spaclanium);
        wallOreCorallite = oreWall(AtlItems.corallite);
        wallOreIridium = oreWall(AtlItems.iridium);
        wallOreChromium = oreWall(AtlItems.chrome);

        legartyteWall = wall("legartyte-wall", legartyteStone, darkLegartyteStone);
        legarflaveWall = wall("legaryellow-wall", legarflaveStone);
        legarmuscWall = wall("legargreen-wall", legarmuscStone);
        archalyteWall = wall("archalyte-wall", archalyteStone, darkArchalyteStone);
        agariteWall = wall("agaryte-wall", agariteStone);
        sodaliteWall = wall("sodilate-wall", sodaliteStone, darkSodaliteStone);

        legartyteBoulder = boulder("legartyte-boulder", 2, legartyteStone);
        darkLegartyteBoulder = boulder("dark-legartyte-boulder", 2, darkLegartyteStone);
        archalyteBoulder = boulder("archalyte-boulder", 3, archalyteStone, darkArchalyteStone);
        archalyteSpikes = blocks("archalyte-spikes", 2);
        agariteBoulder = boulder("agaryte-boulder", 2, agariteStone);
        agariteBlocks = blocks("agaryte-blocks", 2);
        sodaliteBoulder = boulder("sodilate-boulder", 2, sodaliteStone, darkSodaliteStone);
        sodaliteBlocks = blocks("sodilate-blocks", 3);

        // muscTree = ...
    }

    private static Floor atlacianFloor(String name, Cons<Floor> constructor) {
        return new Floor(name) {{
            attributes.set(Attribute.water, -1f);
            variants = 3;
            constructor.get(this);
        }};
    }

    private static Floor hydrocycloneFloor(String name, Item drop, Cons<Floor> constructor) {
        return atlacianFloor(name, f -> {
            f.itemDrop = drop;
            f.playerUnmineable = true;
            f.variants = 1;
        });
    }

    private static Floor hardWaterFloor(String name, float liqMultiplier) {
        return new Floor(name) {{
            speedMultiplier = 0.9f;
            variants = 0;
            status = StatusEffects.wet;
            statusDuration = 90f;
            liquidDrop = AtlItems.hardWater;
            liquidMultiplier = liqMultiplier;
            isLiquid = true;
            //cacheLayer = SvShaders.hardWaterLayer;
            albedo = 0.9f;
            supportsOverlay = true;
            hasShadow = false;
            blendGroup = Blocks.water;
            attributes.set(AtlAttribute.sodalite, 1f);
        }

        @Override
        public void load() {
            super.load();
            edgeRegion = Core.atlas.find(name + "-edge");
        }};
    }

    private static OreBlock oreWall(Item item) {
        return new OreBlock("ore-wall-"+item.name, item){{
            wallOre = true;
            needsSurface = false;
        }};
    }

    private static StaticWall wall(String name, Block...floors) {
        return new StaticWall(name){{
            for (Block block : floors) {
                block.asFloor().wall = this;
            }
            variants = 3;
        }};
    }

    private static Prop boulder(String name, int vars, Block...floors) {
        return new Prop(name){{
            variants = vars;
            for (Block block : floors) {
                block.asFloor().decoration = this;
            }
            forceDark = true;
        }};
    }

    private static TallBlock blocks(String name, int vars) {
        return new TallBlock(name){{
            variants = vars;
            clipSize = 128f;
            shadowAlpha = 0.5f;
            shadowOffset = -2.5f;
        }};
    }
}
