package com.aistudio.aethelgard.kxrqzp.ui.arena3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight 3D mesh container storing interleaved (x, y, z, nx, ny, nz) float vertices.
 */
class GlMesh(vertices: FloatArray) {
    val vertexCount: Int = vertices.size / FLOATS_PER_VERTEX
    private val buffer: FloatBuffer = ByteBuffer
        .allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    fun draw(positionHandle: Int, normalHandle: Int) {
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(
            positionHandle,
            3,
            GLES20.GL_FLOAT,
            false,
            STRIDE_BYTES,
            buffer
        )

        if (normalHandle >= 0) {
            buffer.position(3)
            GLES20.glEnableVertexAttribArray(normalHandle)
            GLES20.glVertexAttribPointer(
                normalHandle,
                3,
                GLES20.GL_FLOAT,
                false,
                STRIDE_BYTES,
                buffer
            )
        }

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)

        GLES20.glDisableVertexAttribArray(positionHandle)
        if (normalHandle >= 0) {
            GLES20.glDisableVertexAttribArray(normalHandle)
        }
    }

    companion object {
        const val FLOATS_PER_VERTEX = 6
        const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4

        fun createCube(): GlMesh {
            val h = 0.5f
            val faces = listOf(
                // Front (+Z)
                Face(floatArrayOf(-h, -h, h, h, -h, h, h, h, h, -h, h, h), 0f, 0f, 1f),
                // Back (-Z)
                Face(floatArrayOf(h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h), 0f, 0f, -1f),
                // Left (-X)
                Face(floatArrayOf(-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h), -1f, 0f, 0f),
                // Right (+X)
                Face(floatArrayOf(h, -h, h, h, -h, -h, h, h, -h, h, h, h), 1f, 0f, 0f),
                // Top (+Y)
                Face(floatArrayOf(-h, h, h, h, h, h, h, h, -h, -h, h, -h), 0f, 1f, 0f),
                // Bottom (-Y)
                Face(floatArrayOf(-h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h), 0f, -1f, 0f)
            )
            val data = ArrayList<Float>(36 * 6)
            for (f in faces) {
                val c = f.corners
                val idx = intArrayOf(0, 1, 2, 0, 2, 3)
                for (i in idx) {
                    data.add(c[i * 3])
                    data.add(c[i * 3 + 1])
                    data.add(c[i * 3 + 2])
                    data.add(f.nx)
                    data.add(f.ny)
                    data.add(f.nz)
                }
            }
            return GlMesh(data.toFloatArray())
        }

        fun createOctahedron(): GlMesh {
            val top = floatArrayOf(0f, 0.7f, 0f)
            val bot = floatArrayOf(0f, -0.7f, 0f)
            val p0 = floatArrayOf(0.5f, 0f, 0f)
            val p1 = floatArrayOf(0f, 0f, 0.5f)
            val p2 = floatArrayOf(-0.5f, 0f, 0f)
            val p3 = floatArrayOf(0f, 0f, -0.5f)

            val tris = listOf(
                Triple(top, p1, p0), Triple(top, p0, p3), Triple(top, p3, p2), Triple(top, p2, p1),
                Triple(bot, p0, p1), Triple(bot, p3, p0), Triple(bot, p2, p3), Triple(bot, p1, p2)
            )
            return buildFlatTriangles(tris)
        }

        fun createBlade(): GlMesh {
            // Tapered 3D sword blade / horn pointing +Y
            val tip = floatArrayOf(0f, 1.0f, 0f)
            val b0 = floatArrayOf(0.14f, 0f, 0f)
            val b1 = floatArrayOf(0f, 0f, 0.08f)
            val b2 = floatArrayOf(-0.14f, 0f, 0f)
            val b3 = floatArrayOf(0f, 0f, -0.08f)
            val baseCenter = floatArrayOf(0f, 0f, 0f)

            val tris = listOf(
                Triple(tip, b1, b0), Triple(tip, b0, b3), Triple(tip, b3, b2), Triple(tip, b2, b1),
                Triple(baseCenter, b0, b1), Triple(baseCenter, b3, b0), Triple(baseCenter, b2, b3), Triple(baseCenter, b1, b2)
            )
            return buildFlatTriangles(tris)
        }

        fun createPlane(): GlMesh {
            val h = 0.5f
            val tris = listOf(
                Triple(floatArrayOf(-h, 0f, h), floatArrayOf(h, 0f, h), floatArrayOf(h, 0f, -h)),
                Triple(floatArrayOf(-h, 0f, h), floatArrayOf(h, 0f, -h), floatArrayOf(-h, 0f, -h))
            )
            return buildFlatTriangles(tris)
        }

        fun createRing(innerRadius: Float, outerRadius: Float, segments: Int = 36, arcDegrees: Float = 360f): GlMesh {
            val data = ArrayList<Float>(segments * 6 * 6)
            val maxRad = (arcDegrees * PI / 180.0).toFloat()
            for (i in 0 until segments) {
                val a0 = (i.toFloat() / segments) * maxRad
                val a1 = ((i + 1).toFloat() / segments) * maxRad

                val ix0 = cos(a0) * innerRadius
                val iz0 = sin(a0) * innerRadius
                val ox0 = cos(a0) * outerRadius
                val oz0 = sin(a0) * outerRadius

                val ix1 = cos(a1) * innerRadius
                val iz1 = sin(a1) * innerRadius
                val ox1 = cos(a1) * outerRadius
                val oz1 = sin(a1) * outerRadius

                addVertex(data, ix0, 0f, iz0, 0f, 1f, 0f)
                addVertex(data, ox0, 0f, oz0, 0f, 1f, 0f)
                addVertex(data, ox1, 0f, oz1, 0f, 1f, 0f)

                addVertex(data, ix0, 0f, iz0, 0f, 1f, 0f)
                addVertex(data, ox1, 0f, oz1, 0f, 1f, 0f)
                addVertex(data, ix1, 0f, iz1, 0f, 1f, 0f)
            }
            return GlMesh(data.toFloatArray())
        }

        private fun buildFlatTriangles(tris: List<Triple<FloatArray, FloatArray, FloatArray>>): GlMesh {
            val data = ArrayList<Float>(tris.size * 18)
            for ((a, b, c) in tris) {
                val ux = b[0] - a[0]
                val uy = b[1] - a[1]
                val uz = b[2] - a[2]
                val vx = c[0] - a[0]
                val vy = c[1] - a[1]
                val vz = c[2] - a[2]

                var nx = uy * vz - uz * vy
                var ny = uz * vx - ux * vz
                var nz = ux * vy - uy * vx
                val len = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
                nx /= len
                ny /= len
                nz /= len

                addVertex(data, a[0], a[1], a[2], nx, ny, nz)
                addVertex(data, b[0], b[1], b[2], nx, ny, nz)
                addVertex(data, c[0], c[1], c[2], nx, ny, nz)
            }
            return GlMesh(data.toFloatArray())
        }

        private fun addVertex(
            list: MutableList<Float>,
            x: Float,
            y: Float,
            z: Float,
            nx: Float,
            ny: Float,
            nz: Float
        ) {
            list.add(x)
            list.add(y)
            list.add(z)
            list.add(nx)
            list.add(ny)
            list.add(nz)
        }

        private data class Face(val corners: FloatArray, val nx: Float, val ny: Float, val nz: Float)
    }
}
