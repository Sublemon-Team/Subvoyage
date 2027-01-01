package subvoyage.content.common.type.shader;

import arc.graphics.g2d.Draw;
import arc.graphics.gl.Shader;
import mindustry.graphics.Shaders;

public class SvShader extends Shader {
    public SvShader(String fragment, String vertex){
        super(
                Shaders.getShaderFi(vertex + ".vert"),
                Shaders.getShaderFi(fragment + ".frag")
        );
    }

    public void set(){
        Draw.shader(this);
    }

    @Override
    public void apply(){
        super.apply();

        setUniformf("u_time_millis", System.currentTimeMillis() / 1000f * 60f);
    }
}
