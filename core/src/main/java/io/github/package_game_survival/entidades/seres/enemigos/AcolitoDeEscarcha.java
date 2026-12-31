package io.github.package_game_survival.entidades.seres.enemigos;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.objetos.Carne;
import io.github.package_game_survival.entidades.objetos.CarnePodrida;
import io.github.package_game_survival.habilidades.AtaqueBase;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

/** Castea un circulo de hielo que deja baldosa congelada. */
public class AcolitoDeEscarcha extends Enemigo {

    public AcolitoDeEscarcha(float x, float y) {
        super("Acolito de Escarcha", x, y, 30, 42, 110, 110, 38, 10,
            atlas());
        this.rangoAtaque = 210f;
        this.habilidadPrincipal = new AtaqueBaldosa(1.8f, 1.2f, 10, 210f);
        this.agregarDrop(CarnePodrida.class, 0.7f);
        this.agregarDrop(Carne.class, 0.3f);
        if (!Assets.estaCargado(PathManager.ACOLITO_ATLAS)) setColor(0.6f, 0.85f, 1f, 1f);
    }

    private static TextureAtlas atlas() {
        TextureAtlas propio = Assets.get(PathManager.ACOLITO_ATLAS, TextureAtlas.class);
        return propio != null ? propio : Assets.get(PathManager.ENEMIGO_MAGO_ATLAS, TextureAtlas.class);
    }

    private static class AtaqueBaldosa extends AtaqueBase {
        private static final float RADIO = 52f;
        private final Vector2 centro = new Vector2();

        AtaqueBaldosa(float cd, float casteo, int danio, float rango) {
            super(cd, casteo, danio, rango, io.github.package_game_survival.entidades.seres.jugadores.Jugador.class);
        }

        @Override
        protected void onInicioCasteo(io.github.package_game_survival.entidades.seres.SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
            centro.set(destino);
        }

        @Override
        protected void ejecutarGolpe(io.github.package_game_survival.entidades.seres.SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
            mundo.crearBaldosaHielo(centro.x, centro.y, RADIO, 3.5f, 0.65f);
            mundo.crearEfecto(io.github.package_game_survival.entidades.efectos.EfectoProcedural.Forma.ONDA,
                centro.x, centro.y, RADIO, 0.35f, io.github.package_game_survival.entidades.seres.enemigos.JefeBeta.COLOR_HIELO);
            var j = mundo.getJugador();
            if (j != null && !j.isMuerto() && Vector2.dst2(centro.x, centro.y, j.getCentroX(), j.getY()) <= RADIO * RADIO) {
                j.recibirAtaque(atacante, calcularDanio(atacante));
            }
        }

        @Override
        protected void dibujarFormaTelegrafo(Batch batch, float progreso) {
            GraficosProcedurales.telegrafoCirculo(batch, centro.x, centro.y, RADIO, progreso);
        }
    }
}
