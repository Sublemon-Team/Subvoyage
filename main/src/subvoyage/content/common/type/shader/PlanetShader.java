package subvoyage.content.common.type.shader;

public class PlanetShader extends SvShader {
    public float alpha = 1f;

    public PlanetShader(){
        super("planet", "planet");
    }

    @Override
    public void apply(){
        setUniformf("u_alpha", alpha);
    }
}
