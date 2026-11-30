// BEGIN VERTEX

void main(){
}

// END VERTEX

// BEGIN FRAGMENT

void main(){
    vec2 texel = v_texCoord * u_textureSize;
    // Match an integer nearest upscale followed by linear filtering, per axis.
    vec2 scale = 1.0 / max(fwidth(texel), vec2(1.0e-6));
    vec2 footprint = 1.0 / ceil(max(scale, vec2(1.0)));
    vec2 edge = fract(texel);
    vec2 offset = clamp(edge / footprint, 0.0, 0.5)
                + clamp((edge - 1.0) / footprint + 0.5, 0.0, 0.5) - 0.5;
    vec2 uv = (floor(texel) + 0.5 + offset) / u_textureSize;
    uv = clamp(uv, 0.5 / u_textureSize, 1.0 - 0.5 / u_textureSize);
    fragColor = texture(u_texture, uv);
}

// END FRAGMENT
