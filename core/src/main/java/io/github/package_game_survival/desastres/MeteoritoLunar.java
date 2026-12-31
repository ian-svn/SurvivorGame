package io.github.package_game_survival.desastres;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

public class MeteoritoLunar implements Pool.Poolable {

    public static final float TELEGRAPH = 1.1f;
    public static final float RADIO = 48f;
    private static final int DANIO_JUGADOR = 18;
    private static final int DANIO_ENEMIGO = 35;
    private static final Color COLOR = new Color(0.7f, 0.45f, 1f, 1f);

    private float x, y, timer;
    private boolean impacto;
    private TextureRegion textura;

    public void init(float x, float y) {
        this.x = x;
        this.y = y;
        this.timer = TELEGRAPH;
        this.impacto = false;
        this.textura = Assets.getRegionOpcional(PathManager.METEORITO_TEXTURE);
    }

    /** @return false para reciclar. */
    public boolean update(float delta, IMundoJuego mundo) {
        if (impacto) return false;
        timer -= delta;
        if (timer > 0f) return true;
        impacto = true;
        mundo.crearEfecto(EfectoProcedural.Forma.ONDA, x, y, RADIO, 0.35f, COLOR);
        mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, x, y, RADIO * 1.2f, 0.25f, Color.WHITE);
        mundo.triggerShake(4f, 0.2f);
        AudioManager.getControler().playSound("meteorito");
        mundo.evaporarCharcosEn(x, y, RADIO + 10f);
        Jugador j = mundo.getJugador();
        if (j != null && !j.isMuerto() && Vector2.dst2(x, y, j.getCentroX(), j.getY()) <= RADIO * RADIO) {
            if (!j.tieneIFramesDash() && !j.estaHaciendoDash()) j.recibirAtaque(null, DANIO_JUGADOR);
        }
        Array<Enemigo> enemigos = mundo.getEnemigos();
        for (int i = enemigos.size - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            if (Vector2.dst2(x, y, e.getCentroX(), e.getY()) <= RADIO * RADIO) {
                e.alterarVida(-DANIO_ENEMIGO);
            }
        }
        return false;
    }

    public void draw(Batch b) {
        if (impacto) return;
        float p = 1f - timer / TELEGRAPH;
        GraficosProcedurales.telegrafoCirculo(b, x, y, RADIO, p);
        if (textura != null) {
            float t = 40f + p * 20f;
            b.setColor(1f, 1f, 1f, 0.8f);
            b.draw(textura, x - t / 2f, y + (1f - p) * 80f, t, t);
        } else {
            GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), x, y + (1f - p) * 90f, 14f + p * 10f,
                COLOR.r, COLOR.g, COLOR.b, 0.7f);
        }
        b.setColor(Color.WHITE);
    }

    @Override public void reset() { impacto = false; textura = null; }
}
