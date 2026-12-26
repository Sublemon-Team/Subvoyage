attribute vec4 a_position;
attribute vec4 a_color;
attribute vec2 a_texCoord0;

uniform mat4 u_proj;
uniform mat4 u_trans;
uniform float u_alpha;

varying vec4 v_col;
varying vec2 v_texCoords;

void main(){
    v_texCoords = a_texCoord0;
    v_col = vec4(u_alpha);
    gl_Position = u_proj * u_trans * a_position;
}