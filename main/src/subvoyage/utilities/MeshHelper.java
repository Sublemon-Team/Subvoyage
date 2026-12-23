package subvoyage.utilities;

import arc.graphics.Mesh;
import arc.graphics.VertexAttribute;
import arc.math.geom.Vec2;
import arc.math.geom.Vec3;

public class MeshHelper {
    private final Vec3
            v1 = new Vec3(),
            v2 = new Vec3(),
            v3 = new Vec3(),
            v4 = new Vec3();

    private final float[] floats = new float[8]; // 3 + 3 + 2
    private Mesh mesh;

    public void begin(int count) {
        if (mesh != null) {
            throw new IllegalStateException("MeshHelper.end() must be called before begin()");
        }

        mesh = new Mesh(true, count, 0,
                VertexAttribute.position3,
                VertexAttribute.normal,
                VertexAttribute.texCoords
        );

        mesh.getVerticesBuffer().limit(mesh.getMaxVertices());
        mesh.getVerticesBuffer().position(0);
    }

    public Mesh end() {
        if (mesh == null) {
            throw new IllegalStateException("MeshHelper.begin() must be called before end()");
        }

        Mesh last = mesh;
        last.getVerticesBuffer().limit(last.getVerticesBuffer().position());
        mesh = null;
        return last;
    }

    public Vec3 normal(Vec3 a, Vec3 b, Vec3 c) {
        return v4.set(b).sub(a).crs(
                c.x - a.x,
                c.y - a.y,
                c.z - a.z
        ).nor();
    }

    public void verts(Vec3 a, Vec3 b, Vec3 c, Vec3 normal, Vec2 texCoords) {
        vert(a, normal, texCoords);
        vert(b, normal, texCoords);
        vert(c, normal, texCoords);
    }

    public void vert(Vec3 a, Vec3 normal, Vec2 texCoords) {
        if (mesh == null) {
            throw new IllegalStateException("MeshHelper.begin() must be called before vert()");
        }

        floats[0] = a.x;
        floats[1] = a.y;
        floats[2] = a.z;

        floats[3] = normal.x;
        floats[4] = normal.y;
        floats[5] = normal.z;

        floats[6] = texCoords.x;
        floats[7] = texCoords.y;

        mesh.getVerticesBuffer().put(floats);
    }
}