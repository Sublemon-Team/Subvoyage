package subvoyage.content;

import arc.graphics.gl.Shader;
import arc.struct.Seq;
import subvoyage.content.type.shader.PlanetShader;

public class SvShaders {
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
