package io.github.package_game_survival.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;

/** Iluminación 2D por post-proceso. Si el shader o el FBO fallan, {@link #disponible()} devuelve false. */
public class BrilloManager {

    public static final int MAX_LUCES = 16;

    private static ShaderProgram shaderBrillo;
    private static FrameBuffer fbo;
    private static SpriteBatch batchShader;

    private static float brillo = 1f;
    private static final float[] luces = new float[MAX_LUCES * 3];
    private static final float[] colores = new float[MAX_LUCES * 3];
    private static int cantidadLuces = 0;

    public static void inicializar() {
        ShaderProgram.pedantic = false;
        try {
            if (!PathManager.existe(PathManager.BRILLO_VERT) || !PathManager.existe(PathManager.BRILLO_FRAG)) {
                Gdx.app.log("Brillo", "WARNING: shaders no encontrados; se usa render de respaldo.");
                return;
            }
            shaderBrillo = new ShaderProgram(Gdx.files.internal(PathManager.BRILLO_VERT), Gdx.files.internal(PathManager.BRILLO_FRAG));
            if (!shaderBrillo.isCompiled()) {
                Gdx.app.log("Brillo", "WARNING: error en shader, se usa render de respaldo: " + shaderBrillo.getLog());
                dispose();
                return;
            }
            batchShader = new SpriteBatch();
            redimensionar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        } catch (Exception e) {
            Gdx.app.log("Brillo", "WARNING: iluminación desactivada: " + e.getMessage());
            dispose();
        }
    }

    public static boolean disponible() {
        return shaderBrillo != null && fbo != null && batchShader != null;
    }

    /** Redimensiona el FrameBuffer cuando cambia el tamaño de la pantalla. */
    public static void redimensionar(int width, int height) {
        if (shaderBrillo == null || width <= 0 || height <= 0) return;
        if (fbo != null) {
            if (fbo.getWidth() == width && fbo.getHeight() == height) return;
            fbo.dispose();
            fbo = null;
        }
        try {
            fbo = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
        } catch (Exception e) {
            Gdx.app.log("Brillo", "WARNING: no se pudo crear el FrameBuffer: " + e.getMessage());
            dispose();
        }
    }

    public static void limpiarLuces() { cantidadLuces = 0; }

    public static boolean hayLugarParaLuz() { return cantidadLuces < MAX_LUCES; }

    /** Coordenadas y radio en píxeles de pantalla. */
    public static void agregarLuz(float x, float y, float radio, float r, float g, float b) {
        if (cantidadLuces >= MAX_LUCES || radio <= 0f) return;
        int i = cantidadLuces * 3;
        luces[i] = x; luces[i + 1] = y; luces[i + 2] = radio;
        colores[i] = r; colores[i + 1] = g; colores[i + 2] = b;
        cantidadLuces++;
    }

    /** Dibuja el contenido del FBO en pantalla con la iluminación aplicada. */
    public static void componer() {
        float w = fbo.getWidth(), h = fbo.getHeight();
        batchShader.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
        batchShader.setShader(shaderBrillo);
        batchShader.disableBlending();
        batchShader.begin();
        shaderBrillo.setUniformf("u_brightness", brillo);
        shaderBrillo.setUniformf("u_resolution", w, h);
        shaderBrillo.setUniformi("u_lightCount", cantidadLuces);
        shaderBrillo.setUniform3fv("u_lights[0]", luces, 0, luces.length);
        shaderBrillo.setUniform3fv("u_lightColors[0]", colores, 0, colores.length);
        batchShader.setColor(1, 1, 1, 1);
        batchShader.draw(fbo.getColorBufferTexture(), 0, 0, w, h, 0, 0, 1, 1);
        batchShader.end();
    }

    public static void setBrillo(float valor) { brillo = MathUtils.clamp(valor, 0f, 1f); }
    public static float getBrillo() { return brillo; }
    public static ShaderProgram getShader() { return shaderBrillo; }
    public static FrameBuffer getFBO() { return fbo; }
    public static SpriteBatch getBatchShader() { return batchShader; }

    public static void dispose() {
        if (shaderBrillo != null) { shaderBrillo.dispose(); shaderBrillo = null; }
        if (fbo != null) { fbo.dispose(); fbo = null; }
        if (batchShader != null) { batchShader.dispose(); batchShader = null; }
        cantidadLuces = 0;
    }
}
