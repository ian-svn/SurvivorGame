package io.github.package_game_survival.habilidades;

import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.managers.GraficosProcedurales;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Array;
import io.github.package_game_survival.entidades.efectos.EfectoVisual;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.PathManager;

public class AtaqueAranazo extends AtaqueBase {

    private float anchoArea;
    private final Color colorVisual;

    // Guardamos la geometría calculada al inicio para usarla al final
    private final Polygon areaGolpeSnapshot;
    private final Vector2 direccionEmpuje = new Vector2();
    private final float[] verticesArea = new float[8];
    private final float[] verticesVictima = new float[8];
    private final Polygon polyVictima = new Polygon(verticesVictima);

    // Variables para guardar dónde pintar el efecto al final
    private float xVisual, yVisual, rotacionVisual;

    public AtaqueAranazo(float cooldown, float duracionCast, int danio, float rango,
                         float ancho, Class<? extends SerVivo> objetivo, Color color) {
        super(cooldown, duracionCast, danio, rango, objetivo);

        this.anchoArea = ancho;
        this.colorVisual = color;
        this.areaGolpeSnapshot = new Polygon();

        recalcularDimensionesPoligono();
    }

    public void aumentarRango(float r) { this.rango += r; recalcularDimensionesPoligono(); }
    public void aumentarArea(float a) { this.anchoArea += a; recalcularDimensionesPoligono(); }

    private void recalcularDimensionesPoligono() {
        setVertices(verticesArea, 0, -anchoArea / 2, rango, anchoArea);
        areaGolpeSnapshot.setVertices(verticesArea);
        areaGolpeSnapshot.setOrigin(0, 0);
    }

    // 1. AL HACER CLICK: Solo calculamos y bloqueamos el destino (Snapshot)
    @Override
    protected void onInicioCasteo(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        float cx = atacante.getCentroX();
        // Los enemigos atacan a la altura del suelo para que el telégrafo coincida con el golpe.
        float cy = (atacante instanceof Enemigo) ? atacante.getPuntoDebilY() : atacante.getCentroY();

        this.direccionEmpuje.set(destino).sub(cx, cy).nor();
        if (direccionEmpuje.isZero()) direccionEmpuje.set(1, 0);
        float angulo = direccionEmpuje.angleDeg();

        // Guardamos la hitbox física (Invisible por ahora)
        areaGolpeSnapshot.setPosition(cx, cy);
        areaGolpeSnapshot.setRotation(angulo);

        // Guardamos datos para pintar el efecto LUEGO (cuando termine el tiempo)
        this.xVisual = cx;
        this.yVisual = cy;
        this.rotacionVisual = angulo;

        // Opcional: Sonido de "preparación" o "carga" aquí si quisieras
    }

    // 2. AL TERMINAR EL TIEMPO: ¡ZAS! Visual + Daño juntos
    @Override
    protected void ejecutarGolpe(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        // AHORA mostramos el efecto visual (Flash instantáneo)
        spawnEfectoVisual(mundo);

        // Sonido de impacto
        try { AudioManager.getControler().playSound("ataque"); } catch (Exception e) {}

        Array<Actor> actores = mundo.getStageMundo().getActors();

        boolean impacto = false;
        for (int i = actores.size - 1; i >= 0; i--) {
            Actor a = actores.get(i);
            if (a instanceof SerVivo) {
                SerVivo victima = (SerVivo) a;

                if (victima == atacante) continue;
                if (victima.getVida() <= 0) continue;

                if (claseObjetivo.isInstance(victima)) {
                    // Usamos el área que calculamos AL PRINCIPIO
                    if (Intersector.overlapConvexPolygons(areaGolpeSnapshot, rectToPoly(victima.getRectGolpe()))) {

                        int danioTotal = calcularDanio(atacante);
                        impacto = true;
                        if (victima.recibirAtaque(atacante, danioTotal)) {
                            victima.recibirEmpuje(direccionEmpuje.x * 20f, direccionEmpuje.y * 20f);
                        }
                    }
                }
            }
        }
        if (impacto && atacante == mundo.getJugador()) {
            mundo.triggerHitstop(0.035f);
            mundo.triggerShake(1.5f, 0.1f);
        }
    }

    @Override
    protected void dibujarFormaTelegrafo(Batch batch, float progreso) {
        GraficosProcedurales.telegrafoRect(batch, xVisual, yVisual, rango, anchoArea, rotacionVisual, progreso);
    }

    private void spawnEfectoVisual(IMundoJuego mundo) {
        TextureAtlas atlas = Assets.get(PathManager.ARANAZO_ANIMATION, TextureAtlas.class);
        if (atlas != null) {
            // El efecto dura poco (0.15s) para que se sienta como un golpe rápido
            EfectoVisual efecto = new EfectoVisual(atlas, "aranazo", 0.05f, false);

            // Usamos las coordenadas guardadas al inicio
            efecto.setPosition(xVisual, yVisual - (anchoArea / 2f));
            efecto.setOrigin(0, anchoArea / 2f);
            efecto.setSize(rango, anchoArea);
            efecto.setRotation(rotacionVisual);
            efecto.setColor(this.colorVisual);

            mundo.agregarActor(efecto);
        }
    }

    private Polygon rectToPoly(Rectangle r) {
        setVertices(verticesVictima, r.x, r.y, r.width, r.height);
        polyVictima.setVertices(verticesVictima);
        return polyVictima;
    }

    private static void setVertices(float[] v, float x, float y, float w, float h) {
        v[0] = x;     v[1] = y;
        v[2] = x + w; v[3] = y;
        v[4] = x + w; v[5] = y + h;
        v[6] = x;     v[7] = y + h;
    }

    public float getAncho() { return anchoArea; }
}
