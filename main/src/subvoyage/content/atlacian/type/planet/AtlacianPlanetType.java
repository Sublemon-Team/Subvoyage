package subvoyage.content.atlacian.type.planet;

import arc.func.Prov;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Mesh;
import arc.graphics.g3d.Camera3D;
import arc.graphics.g3d.VertexBatch3D;
import arc.math.Mathf;
import arc.math.geom.Mat3D;
import arc.math.geom.Vec3;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.graphics.Shaders;
import mindustry.graphics.g3d.GenericMesh;
import mindustry.graphics.g3d.PlanetGrid;
import mindustry.graphics.g3d.PlanetParams;
import mindustry.graphics.g3d.PlanetRenderer;
import mindustry.type.Planet;
import mindustry.type.Sector;

public class AtlacianPlanetType extends Planet {
    @Nullable
    public Prov<GenericMesh> atmosphereMesh;

    @Nullable
    private GenericMesh atmMesh;

    private final Mat3D mat = new Mat3D();
    @Nullable
    private PlanetParams params;

    public AtlacianPlanetType(String name, Planet parent, float radius, int i) {
        super(name, parent, radius, i);
    }

    @Override
    public void load() {
        super.load();
        if (Vars.headless) return;
        if (atmosphereMesh != null) atmMesh = atmosphereMesh.get();
    }

    @Override
    public void updateBaseCoverage() {
        for(Sector sector : sectors){
            float sum = 1f;
            for(Sector other : sector.near()){
                if(other.generateEnemyBase || other.info.attack){
                    sum += 0.9f;
                }
            }

            if(sector.hasEnemyBase() || sector.info.attack){
                sum += 0.88f;
            }

            sector.threat = sector.preset == null ? Math.min(sum / 5f, 1.2f) : Mathf.clamp(sector.preset.difficulty / 10f);
        }
    }

    @Override
    public void draw(PlanetParams params, Mat3D projection, Mat3D transform) {
        this.params = params;
        super.draw(params, projection, transform);
    }

    @Override
    public void drawClouds(PlanetParams params, Mat3D projection, Mat3D transform) {
        Gl.depthMask(false);
        Blending.additive.apply();
        super.drawClouds(params, projection, transform);
        Blending.normal.apply();
        Gl.depthMask(true);
    }

    @Override
    public void drawAtmosphere(Mesh atmosphere, Camera3D cam) {
        Gl.depthMask(false);
        Blending.additive.apply();

        Shaders.atmosphere.camera = cam;
        Shaders.atmosphere.planet = this;
        Shaders.atmosphere.bind();
        Shaders.atmosphere.apply();
        atmosphere.render(Shaders.atmosphere, Gl.triangles);

        if (atmMesh != null && params != null) {
            atmMesh.render(params, cam.combined, getTransform(mat));
        }

        Blending.normal.apply();
        Gl.depthMask(true);
    }
    @Override
    public void fill(VertexBatch3D batch, Sector sector, Color color, float offset) {
        float rr = PlanetRenderer.outlineRad * radius + offset;
        PlanetGrid.Corner[] corners = sector.tile.corners;
        int len = corners.length;

        Color fillColor = Tmp.c1.set(color).a(0.2f);
        Vec3 center = Tmp.v33.set(sector.tile.v).setLength(rr);

        for (int i = 0; i < len; i++) {
            PlanetGrid.Corner c = corners[i];
            PlanetGrid.Corner next = corners[(i + 1) % len];
            batch.tri(
                    Tmp.v31.set(c.v).setLength(rr),
                    Tmp.v32.set(next.v).setLength(rr),
                    center,
                    fillColor
            );
        }
    }
}
