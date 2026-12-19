package com.aistudio.aethelgard.kxrqzp.ui.arena3d

import android.opengl.GLES20
import android.util.Log

class ArenaShader {
    val programId: Int
    val uMvpMatrix: Int
    val uModelMatrix: Int
    val uBaseColor: Int
    val uEmissive: Int
    val uHitFlash: Int
    val uLightDir: Int
    val uCameraPos: Int
    val uAlpha: Int
    val aPosition: Int
    val aNormal: Int

    init {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        programId = GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
            if (linkStatus[0] == 0) {
                Log.e("ArenaShader", "Program link failed: ${GLES20.glGetProgramInfoLog(prog)}")
            }
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uBaseColor = GLES20.glGetUniformLocation(programId, "uBaseColor")
        uEmissive = GLES20.glGetUniformLocation(programId, "uEmissive")
        uHitFlash = GLES20.glGetUniformLocation(programId, "uHitFlash")
        uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
        uCameraPos = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uAlpha = GLES20.glGetUniformLocation(programId, "uAlpha")
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("ArenaShader", "Shader compile failed: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;

            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                mat3 normalMat = mat3(
                    uModelMatrix[0].xyz,
                    uModelMatrix[1].xyz,
                    uModelMatrix[2].xyz
                );
                vWorldNormal = normalize(normalMat * aNormal);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uBaseColor;
            uniform float uEmissive;
            uniform float uHitFlash;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform float uAlpha;

            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;

            void main() {
                vec3 N = normalize(vWorldNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);

                float diff = max(dot(N, L), 0.0);
                vec3 H = normalize(L + V);
                float spec = pow(max(dot(N, H), 0.0), 24.0) * 0.45;
                float rim = pow(1.0 - max(dot(N, V), 0.0), 2.5) * 0.45;

                vec3 ambient = uBaseColor * 0.34;
                vec3 lit = ambient + uBaseColor * (diff * 0.85 + uEmissive) + vec3(1.0, 0.92, 0.72) * spec + uBaseColor * rim;
                vec3 flashed = mix(lit, vec3(1.0, 0.95, 0.92), clamp(uHitFlash, 0.0, 1.0));

                // Atmospheric obsidian depth fog
                float dist = length(uCameraPos - vWorldPos);
                float fogFactor = clamp((dist - 10.0) / 18.0, 0.0, 0.85);
                vec3 fogColor = vec3(0.043, 0.051, 0.090);
                vec3 finalColor = mix(flashed, fogColor, fogFactor);

                gl_FragColor = vec4(finalColor, uAlpha);
            }
        """
    }
}
