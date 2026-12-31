package io.github.package_game_survival.habilidades;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.interfaces.IAtaque;
import io.github.package_game_survival.interfaces.IMundoJuego;

public abstract class AtaqueBase implements IAtaque {

    protected float cooldownMaximo;
    protected float duracionCasteo; // Este es el tiempo de "preparación" antes del golpe
    protected int danioBase;
    protected float multiplicadorDanio = 1f;
    protected float rango;
    protected Class<? extends SerVivo> claseObjetivo;

    protected float timerCooldown = 0f;
    protected float timerCasteo = 0f;
    protected boolean casteando = false;

    // Snapshot de datos
    protected Vector2 destinoGuardado = new Vector2();
    protected SerVivo atacanteGuardado;
    protected IMundoJuego mundoGuardado;

    public AtaqueBase(float cooldown, float duracionCasteo, int danio, float rango, Class<? extends SerVivo> claseObjetivo) {
        this.cooldownMaximo = cooldown;
        this.duracionCasteo = duracionCasteo;
        this.danioBase = danio;
        this.rango = rango;
        this.claseObjetivo = claseObjetivo;
    }

    @Override
    public void intentarAtacar(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        if (timerCooldown > 0 || casteando) return;

        this.atacanteGuardado = atacante;
        this.mundoGuardado = mundo;
        this.destinoGuardado.set(destino);

        this.casteando = true;
        this.timerCasteo = duracionCasteo; // Empieza la cuenta regresiva

        onInicioCasteo(atacante, destino, mundo);
    }

    @Override
    public void update(float delta) {
        if (timerCooldown > 0) timerCooldown -= delta;

        if (casteando) {
            timerCasteo -= delta;

            // CUANDO LLEGA A 0 -> EJECUTA EL GOLPE
            if (timerCasteo <= 0) {
                ejecutarGolpe(atacanteGuardado, destinoGuardado, mundoGuardado);
                casteando = false;
                timerCooldown = cooldownMaximo;
            }
        }
    }

    /** Daño basado en el atacante; danioBase solo se usa si el atacante no tiene daño propio. */
    protected int calcularDanio(SerVivo atacante) {
        int base = (atacante != null && atacante.getDanio() > 0) ? atacante.getDanio() : danioBase;
        return Math.max(1, Math.round(base * multiplicadorDanio));
    }

    public void setMultiplicadorDanio(float multiplicador) { this.multiplicadorDanio = multiplicador; }

    /** 0 al empezar el casteo, 1 en el instante del golpe. */
    public float getProgresoCasteo() {
        if (duracionCasteo <= 0f) return 1f;
        return MathUtils.clamp(1f - (timerCasteo / duracionCasteo), 0f, 1f);
    }

    @Override
    public void dibujarTelegrafo(Batch batch) {
        if (casteando) dibujarFormaTelegrafo(batch, getProgresoCasteo());
    }

    protected void dibujarFormaTelegrafo(Batch batch, float progreso) {}

    @Override
    public void cancelar() {
        if (casteando) {
            casteando = false;
            timerCooldown = cooldownMaximo * 0.5f;
        }
    }

    public void escalarCooldown(float factor) { cooldownMaximo *= factor; }
    public void variarCooldown(float factor) { cooldownMaximo = Math.max(0.25f, cooldownMaximo * factor); }
    public void aumentarRango(float extra) { this.rango += extra; }
    public float getCooldownMaximo() { return cooldownMaximo; }

    protected abstract void onInicioCasteo(SerVivo atacante, Vector2 destino, IMundoJuego mundo);
    protected abstract void ejecutarGolpe(SerVivo atacante, Vector2 destino, IMundoJuego mundo);

    @Override public boolean estaCasteando() { return casteando; }
    @Override public boolean isEnCooldown() { return timerCooldown > 0; }
    public float getRango() { return rango; }
}
