package subvoyage.content.atlacian;

import arc.graphics.gl.Shader;
import arc.struct.Seq;
import subvoyage.content.common.type.shader.PlanetShader;

public class AtlShaders {
    public static PlanetShader planet;

    public static void load() {
        planet = new PlanetShader();
    }
    public static void dispose() {
        Seq.with(
                planet
        ).forEach(Shader::dispose);
    }
}
