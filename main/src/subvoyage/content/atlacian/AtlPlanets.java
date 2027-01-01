package subvoyage.content.atlacian;

import arc.func.Cons;
import arc.graphics.Color;
import arc.math.Rand;
import arc.math.geom.Mat3D;
import arc.math.geom.Vec3;
import arc.struct.Seq;
import arc.util.Tmp;
import mindustry.content.Blocks;
import mindustry.content.Planets;
import mindustry.game.Team;
import mindustry.graphics.g3d.*;
import mindustry.maps.planet.AsteroidGenerator;
import mindustry.type.Planet;
import mindustry.type.Sector;
import mindustry.world.Block;
import mindustry.world.meta.Env;
import subvoyage.content.atlacian.block.AtlEnvironment;
import subvoyage.content.atlacian.block.AtlStorage;
import subvoyage.content.atlacian.type.planet.AtlacianPlanetGenerator;
import subvoyage.content.atlacian.type.planet.AtlacianPlanetType;
import subvoyage.core.SvPal;
import subvoyage.core.graphics.mesh.AuroraMesh;

public class AtlPlanets {
    public static Planet atlacian, thalia, mara;

    public static void load() {
        atlacian = new AtlacianPlanetType("atlacian", Planets.sun, 1f, 3) {{
            icon = "subvoyage-atlacian";
            generator = new AtlacianPlanetGenerator();

            Vec3 ringPos = new Vec3(0, -1f, 0).rotate(Vec3.X, 5);

            meshLoader = () -> new HexMesh(this, 6);
            atmosphereMesh = () -> new MultiMesh(
                    aurora(this, 360, 1.9f / 0.6f, 0.22f, -3f, ringPos),
                    aurora(this, 270, 1.2f / 0.6f, 1.13f, 1f, ringPos),
                    aurora(this, 360, -1.9f / 0.6f, 0.21f, -5f, ringPos),
                    aurora(this, 270, -1.2f / 0.6f, 1.11f, 3f, ringPos)
            );
            cloudMeshLoader = () -> new MultiMesh(
                    new HexSkyMesh(this, 2, 0.9f, 0.25f, 6, SvPal.atlacianAtmosphere.cpy().lerp(Color.white, 0.3f).a(0.1f), 3, 0.42f, 0.8f, 0.43f),
                    new HexSkyMesh(this, 3, 0.5f, 0.27f, 6, SvPal.atlacianAtmosphere.cpy().lerp(Color.white, 0.5f).a(0.2f), 3, 0.42f, 1.2f, 0.45f)
            );

            defaultCore = AtlStorage.corePuffer;
            unlockedOnLand.add(AtlStorage.corePuffer);
            defaultEnv = Env.terrestrial;

            alwaysUnlocked = true;
            clearSectorOnLose = true;
            prebuildBase = true;
            updateLighting = false;
            allowLaunchToNumbered = false;
            allowSectorInvasion = false;
            allowLaunchSchematics = false;
            allowLaunchLoadout = false;

            sectorSeed = 6;
            startSector = 221;
            enemyBuildSpeedMultiplier = 0.4f;
            minZoom = 0.2f;
            camRadius = 0.5f;

            iconColor = Color.white;
            lightColor = SvPal.tugSheetLightish.cpy().a(0.01f);
            atmosphereColor = SvPal.atlacianAtmosphere.cpy().value(0.5f);
            atmosphereRadIn = 0.12f;
            atmosphereRadOut = 0.5f;
            landCloudColor = SvPal.atlacianLandCloud;

            ruleSetter = r -> {
                r.waveTeam = Team.malis;
                r.defaultTeam = AtlTeam.melius;
                r.hideSpawns = false;
                r.fog = true;
                r.staticFog = true;
                r.lighting = false;
                r.coreIncinerates = true;
                r.onlyDepositCore = true;
            };

            campaignRuleDefaults.fog = true;
            campaignRuleDefaults.hideSpawns = false;
        }};

        mara = makeAsteroid("mara", atlacian, AtlEnvironment.sodaliteStone, Blocks.crystallineStone, 4, 0.3f, 3, 1f);
        thalia = makeAsteroid("thalia", atlacian, AtlEnvironment.darkLegartyteStone, AtlEnvironment.legarflaveStone, 8, 0.3f, 2, 1f);
    }

    private static AuroraMesh aurora(Planet planet, int count, float speed, float height, float angle, Vec3 ringPos) {
        return new AuroraMesh(planet, count, speed, height, angle, ringPos);
    }

    private static Planet makeAsteroid(String name, Planet parent, Block base, Block tint, int seed, float tintThresh, int pieces, float scale) {
        return makeAsteroid(name, parent, base, tint, seed, tintThresh, pieces, scale, gen -> {});
    }

    private static Planet makeAsteroid(String name, Planet parent, Block base, Block tint, int seed, float tintThresh, int pieces, float scale, Cons<AsteroidGenerator> cgen) {
        return new Planet(name, parent, 0.12f) {{
            hasAtmosphere = false;
            updateLighting = false;
            sectors.add(new Sector(this, PlanetGrid.Ptile.empty));
            camRadius = 0.68f * scale;
            minZoom = 0.6f;
            drawOrbit = false;
            accessible = false;
            clipRadius = 2f;
            defaultEnv = 2;
            icon = "commandRally";

            orbitRadius = 24f / pieces;

            generator = new AsteroidGenerator();
            cgen.get((AsteroidGenerator) generator);

            meshLoader = () -> {
                iconColor = tint.mapColor;
                Color tinted = tint.mapColor.cpy().a(1f - tint.mapColor.a);
                Color color = base.mapColor;
                Rand rand = new Rand(id + 2L);

                Seq<GenericMesh> meshes = new Seq<>();
                meshes.add(new NoiseMesh(this, seed, 3, radius, 2, 0.55f, 0.45f, 14f, color, tinted, 3, 0.6f, 0.38f, tintThresh));

                for (int j = 0; j < pieces; j++) {
                    meshes.add(new MatMesh(
                            new NoiseMesh(this, seed + j + 1, 2, 0.022f + rand.random(0.039f) * scale, 2, 0.6f, 0.38f, 20f, color, tinted, 3, 0.6f, 0.38f, tintThresh),
                            new Mat3D().setToTranslation(Tmp.v31.setToRandomDirection(rand).setLength(rand.random(0.44f, 1.4f) * scale))
                    ));
                }

                return new MultiMesh(meshes.toArray(GenericMesh.class));
            };
        }};
    }
}
