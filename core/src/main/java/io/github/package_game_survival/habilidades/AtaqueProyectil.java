package io.github.package_game_survival.habilidades;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;

public class AtaqueProyectil extends AtaqueBase {

    private final Proyectil.Tipo tipo;
    private final float velocidad;
    private float radioExplosion;
    private final Vector2 origen = new Vector2();
    private final Vector2 direccion = new Vector2();
    private float distancia;

    public AtaqueProyectil(float cooldown, float duracionCasteo, int danio, float rango,
                           Class<? extends SerVivo> objetivo, Proyectil.Tipo tipo, float velocidad, float radioExplosion) {
        super(cooldown, duracionCasteo, danio, rango, objetivo);
        this.tipo = tipo;
        this.velocidad = velocidad;
        this.radioExplosion = radioExplosion;
    }

    @Override
    protected void onInicioCasteo(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        origen.set(atacante.getPuntoDebilX(), atacante.getPuntoDebilY());
        distancia = Math.max(1f, origen.dst(destino));
        direccion.set(destino).sub(origen).nor();
        if (direccion.isZero()) direccion.set(1, 0);
    }

    @Override
    protected void ejecutarGolpe(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        float alcance = radioExplosion > 0f ? distancia : rango * 2f;
        mundo.crearProyectil().init(tipo, origen.x, origen.y, direccion.x, direccion.y, velocidad,
            calcularDanio(atacante), atacante, claseObjetivo, alcance / velocidad + 0.1f,
            radioExplosion, radioExplosion > 0f ? distancia : 0f);
        AudioManager.getControler().playSound("disparo");
    }

    public void aumentarExplosion(float extra) { if (radioExplosion > 0f) radioExplosion += extra; }

    @Override
    protected void dibujarFormaTelegrafo(Batch batch, float progreso) {
        float angulo = direccion.angleDeg();
        if (radioExplosion > 0f) {
            GraficosProcedurales.telegrafoCirculo(batch, destinoGuardado.x, destinoGuardado.y, radioExplosion, progreso * 0.3f);
            GraficosProcedurales.rectRotado(batch, origen.x, origen.y, distancia, 1.5f, angulo, 0.8f, 0.4f, 1f, 0.3f);
        } else {
            float largo = rango * 1.5f;
            GraficosProcedurales.rectRotado(batch, origen.x, origen.y, largo, 1.5f + progreso * 1.5f, angulo, 1f, 0.15f, 0.1f, 0.25f + progreso * 0.4f);
            GraficosProcedurales.rectRotado(batch, origen.x, origen.y, largo * progreso, 3f, angulo, 1f, 0.3f, 0.2f, 0.6f);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
