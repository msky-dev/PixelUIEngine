// BEGIN VERTEX

void main(){
}

// END VERTEX

// BEGIN FRAGMENT

void main(){
    vec2 pix = v_texCoord * u_textureSize;

    pix = floor(pix)
    + min(fract(pix) / max(fwidth(pix), vec2(1.0e-6)), vec2(1.0))
    - 0.5;

    vec2 uv = pix / u_textureSize;
    uv = clamp(uv, 0.5 / u_textureSize, 1.0 - 0.5 / u_textureSize);

    fragColor = texture(u_texture, uv);
}

// END FRAGMENT