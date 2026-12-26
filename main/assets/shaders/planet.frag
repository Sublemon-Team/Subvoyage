varying vec2 v_texCoords;
varying vec4 v_col;

uniform sampler2D u_texture;
uniform vec4 u_color;

void main(){
    gl_FragColor = texture2D(u_texture, v_texCoords) * u_color * v_col;
}