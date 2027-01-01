package subvoyage.core.graphics.mesh;

import arc.graphics.*;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import arc.math.geom.Mat3D;
import arc.math.geom.Vec2;
import arc.math.geom.Vec3;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.graphics.g3d.PlanetMesh;
import mindustry.graphics.g3d.PlanetParams;
import mindustry.type.Planet;
import subvoyage.content.atlacian.AtlShaders;
import subvoyage.utilities.MeshHelper;

import static mindustry.Vars.tree;

public class AuroraMesh extends PlanetMesh {
    private static final Mat3D mat = new Mat3D();
    private static final int[] ORDER = {0, 1, 2, 2, 3, 0};

    private static final float BASE_LEN = 0.12f;
    private static final float LEN_MULT = 1.3f;
    private static final float UV_REPEAT = 6f;

    public final Mesh mesh;
    public Texture texture;
    public Color color = Color.white.cpy();
    public float alpha = 0.65f;
    private final float speed;

    private static Texture auroraTexture;

    public AuroraMesh(Planet planet, int sides, float radiusIn, float off, float speed, Vec3 axis) {
        this.planet = planet;
        this.speed = speed;

        MeshHelper meshHelper = new MeshHelper();
        meshHelper.begin(sides * 6 * (3 + 3 + 2));

        Vec3[] pos = {new Vec3(), new Vec3(), new Vec3(), new Vec3()};
        Vec2[] uvs = {new Vec2(), new Vec2(), new Vec2(), new Vec2()};

        Vec3 plane = new Vec3(1, 0, 0)
                .rotate(Vec3.X, 90)
                .rotate(Vec3.X, axis.angle(Vec3.X) + 1)
                .rotate(Vec3.Y, axis.angle(Vec3.Y) + 1)
                .rotate(Vec3.Z, axis.angle(Vec3.Z) + 1)
                .crs(axis)
                .add(0, 0.3f, 0);

        float outerLen = BASE_LEN * LEN_MULT;
        float freq = Mathf.randomSeed(sides, 5, 10);
        float phase = Mathf.randomSeed(sides * 31L, 0f, Mathf.pi * 2f);

        for (int i = 0; i < sides; i++) {
            float t0 = (float) i / sides;
            float t1 = (float) (i + 1) / sides;

            float angle0 = t0 * 360f;
            float angle1 = t1 * 360f;

            float offsetY0 = 1f + Mathf.sin(t0 * Mathf.pi * 4f + phase) * 0.05f + off;
            float offsetY1 = 1f + Mathf.sin(t1 * Mathf.pi * 4f + phase) * 0.05f + off;

            float offXZ0 = 1f + Mathf.sin(t0 * Mathf.pi * 2f * freq + phase) * 0.15f;
            float offXZ1 = 1f + Mathf.sin(t1 * Mathf.pi * 2f * freq + phase) * 0.15f;

            pos[0].set(plane).rotate(axis, angle0).setLength2(BASE_LEN).scl(offXZ0, offsetY0, offXZ0).scl(radiusIn);
            pos[1].set(plane).rotate(axis, angle0).setLength2(outerLen).scl(radiusIn);
            pos[2].set(plane).rotate(axis, angle1).setLength2(outerLen).scl(radiusIn);
            pos[3].set(plane).rotate(axis, angle1).setLength2(BASE_LEN).scl(offXZ1, offsetY1, offXZ1).scl(radiusIn);

            float v0 = t0 * UV_REPEAT;
            float v1 = t1 * UV_REPEAT;
            uvs[0].set(0f, v0);
            uvs[1].set(1f, v0);
            uvs[2].set(1f, v1);
            uvs[3].set(0f, v1);

            for (int j : ORDER) {
                meshHelper.vert(pos[j], axis, uvs[j]);
            }
        }

        mesh = meshHelper.end();
    }

    public static void load() {
        if (Vars.headless || auroraTexture != null) return;
        auroraTexture = new Texture(tree.get("sprites-raw/aurora.png"));
        auroraTexture.setWrap(Texture.TextureWrap.repeat);
    }

    public float relRot() {
        return Time.globalTime * speed / 40f;
    }

    @Override
    public void render(PlanetParams params, Mat3D projection, Mat3D transform) {
        preRender(params);

        if (texture == null) {
            texture = auroraTexture;
            if (texture == null) return;
        }

        Gl.depthMask(false);
        Blending.additive.apply();

        Shader shader = AtlShaders.planet;
        shader.bind();
        shader.setUniformMatrix4("u_proj", projection.val);
        shader.setUniformMatrix4("u_trans", mat.setToTranslation(planet.position)
                .rotate(Vec3.Y, planet.getRotation() + relRot()).val);
        shader.setUniformf("u_color", Tmp.c1.set(color).hue((Time.globalTime / 40f) % 1f).a(alpha));
        setPlanetInfo(shader, "u_sun_info", planet.solarSystem);
        setPlanetInfo(shader, "u_planet_info", planet);

        texture.bind(0);
        shader.setUniformi("u_texture", 0);
        shader.apply();

        Gl.disable(Gl.cullFace);
        mesh.render(shader, Gl.triangles);
        Gl.enable(Gl.cullFace);

        Blending.normal.apply();
        Gl.depthMask(true);
    }

    private void setPlanetInfo(Shader shader, String name, Planet target) {
        if (target == null) return;
        Vec3 p = target.position;
        shader.setUniformf(name, p.x, p.y, p.z, target.radius);
    }
}