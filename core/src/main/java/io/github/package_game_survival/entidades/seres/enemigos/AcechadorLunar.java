package io.github.package_game_survival.entidades.seres.enemigos;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.objetos.Carne;
import io.github.package_game_survival.entidades.objetos.CarnePodrida;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

/** Embiste tras un telegraph lineal de 150 px. */
public class AcechadorLunar extends Enemigo {

    private static final float TELEGRAPH = 0.65f;
    private static final float RECUPERACION = 0.6f;
    private static final float LARGO_EMBESTIDA = 150f;

    private float timerTelegraph, timerCharge, timerRecupero, recorrido;
    private final Vector2 dir = new Vector2();
    private boolean cargando;

    public AcechadorLunar(float x, float y) {
        super("Acechador Lunar", x, y, 28, 38, 95, 95, 85, 18,
            atlas());
        this.rangoAtaque = 135f;
        this.agregarDrop(CarnePodrida.class, 0.7f);
        this.agregarDrop(Carne.class, 0.3f);
    }

    private static TextureAtlas atlas() {
        TextureAtlas propio = Assets.get(PathManager.ACECHADOR_ATLAS, TextureAtlas.class);
        return propio != null ? propio : Assets.get(PathManager.ENEMIGO_ATLAS, TextureAtlas.class);
    }

    @Override
    protected void comportamientoIA(float delta) {
        if (objetivo == null || mundo == null) return;
        if (timerRecupero > 0f) {
            timerRecupero -= delta;
            return;
        }
        if (timerTelegraph > 0f) {
            timerTelegraph -= delta;
            if (timerTelegraph <= 0f) {
                cargando = true;
                recorrido = 0f;
            }
            return;
        }
        if (cargando) {
            float paso = 420f * delta;
            moverConColision(dir.x * paso, dir.y * paso);
            recorrido += paso;
            if (!objetivo.isMuerto() && getRectGolpe().overlaps(objetivo.getRectGolpe())) {
                objetivo.recibirAtaque(this, getDanio());
                finEmbestida();
                return;
            }
            if (recorrido >= LARGO_EMBESTIDA) finEmbestida();
            return;
        }
        float dist = Vector2.dst(getCentroX(), getY(), objetivo.getCentroX(), objetivo.getY());
        if (dist <= rangoAtaque) {
            dir.set(objetivo.getCentroX() - getCentroX(), objetivo.getY() - getY()).nor();
            if (dir.isZero()) dir.set(1f, 0f);
            timerTelegraph = TELEGRAPH;
        } else {
            moverseHaciaObjetivo(delta);
        }
    }

    private void finEmbestida() {
        cargando = false;
        timerRecupero = RECUPERACION;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (timerTelegraph > 0f) {
            float p = 1f - timerTelegraph / TELEGRAPH;
            GraficosProcedurales.rectRotado(batch, getCentroX(), getY() + 8f, LARGO_EMBESTIDA, 6f,
                dir.angleDeg(), 1f, 0.15f, 0.12f, 0.25f + 0.5f * p);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        super.draw(batch, parentAlpha);
    }
}
