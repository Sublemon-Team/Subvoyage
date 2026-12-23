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
import mindustry.graphics.Shaders;
import mindustry.graphics.g3d.PlanetMesh;
import mindustry.graphics.g3d.PlanetParams;
import mindustry.type.Planet;
import subvoyage.utilities.MeshHelper;

import static mindustry.Vars.tree;

public class AuroraMesh extends PlanetMesh {
    private static final Mat3D mat = new Mat3D();
    private static final int[] ORDER = {0, 1, 2, 2, 3, 0};
    private static final Vec2[] UVS = {
            new Vec2(0, 0),
            new Vec2(1, 0),
            new Vec2(1, 1),
            new Vec2(0, 1)
    };

    private static final float BASE_LEN = 0.12f;
    private static final float LEN_MULT = 1.2f;

    public final Mesh mesh;
    public Texture texture;
    public Color color = Color.white.cpy();
    private final float speed;

    private static Texture auroraTexture;

    private MeshHelper meshHelper = new MeshHelper();

    public AuroraMesh(Planet planet, int sides, float radiusIn, float off, float speed, Vec3 axis) {
        this.planet = planet;
        this.speed = speed;

        meshHelper.begin(sides * 6 * (3 + 3 + 2) * 2);

        Vec3[] pos = {new Vec3(), new Vec3(), new Vec3(), new Vec3()};
        Vec3 inv = axis.cpy().unaryMinus();
        Vec3 plane = new Vec3(1, 0, 0)
                .rotate(Vec3.X, 90)
                .rotate(Vec3.X, axis.angle(Vec3.X) + 1)
                .rotate(Vec3.Y, axis.angle(Vec3.Y) + 1)
                .rotate(Vec3.Z, axis.angle(Vec3.Z) + 1)
                .crs(axis)
                .add(0, 0.3f, 0);

        float outerLen = BASE_LEN * LEN_MULT;
        float freq = Mathf.randomSeed(sides, 5, 10);

        for (int i = 0; i < sides; i++) {
            float t = (float) i / sides;
            float angle0 = t * 360f;
            float angle1 = (float) (i + 1) / sides * 360f;

            float offsetY = 1f + Mathf.sin(t * Mathf.pi, 1f, 0.05f) + Mathf.random(0f, 0.01f) + off;
            float offXZ = 1f + Mathf.sin(t * Mathf.pi * 100f, freq, 0.15f);

            pos[0].set(plane).rotate(axis, angle0).setLength2(BASE_LEN).scl(offXZ, offsetY, offXZ).scl(radiusIn);
            pos[1].set(plane).rotate(axis, angle0).setLength2(outerLen).scl(radiusIn);
            pos[2].set(plane).rotate(axis, angle1).setLength2(outerLen).scl(radiusIn);
            pos[3].set(plane).rotate(axis, angle1).setLength2(BASE_LEN).scl(offXZ, offsetY, offXZ).scl(radiusIn);

            for (int j : ORDER) {
                meshHelper.vert(pos[j], axis, UVS[j]);
            }
            for (int j = ORDER.length - 1; j >= 0; j--) {
                int idx = ORDER[j];
                meshHelper.vert(pos[idx], inv, UVS[idx]);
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
        texture.setWrap(Texture.TextureWrap.repeat);

        Blending.additive.apply();

        Shader shader = shader();
        shader.bind();
        shader.setUniformMatrix4("u_proj", projection.val);
        shader.setUniformMatrix4("u_trans", mat.setToTranslation(planet.position).rotate(Vec3.Y, planet.getRotation() + relRot()).val);
        shader.setUniformf("u_color", Tmp.c1.set(color).hue((Time.globalTime / 40f) % 1f));
        setPlanetInfo(shader, "u_sun_info", planet.solarSystem);
        setPlanetInfo(shader, "u_planet_info", planet);

        texture.bind(0);
        shader.setUniformi("u_texture", 0);
        shader.apply();

        Gl.disable(Gl.cullFace);
        mesh.render(shader, Gl.triangles);
        Gl.enable(Gl.cullFace);

        Blending.normal.apply();
    }

    @Override
    public void preRender(PlanetParams params) {
        var s = Shaders.planet;
        s.planet = planet;
        s.lightDir
                .set(planet.solarSystem.position)
                .sub(planet.position)
                .rotate(Vec3.Y, planet.getRotation())
                .nor();
        s.ambientColor.set(planet.solarSystem.lightColor);
    }

    private void setPlanetInfo(Shader shader, String name, Planet target) {
        Vec3 p = target.position;
        shader.setUniformf(name, p.x, p.y, p.z, target.radius);
    }

    private static Shader shader() {
        return Shaders.planet;
    }
}
