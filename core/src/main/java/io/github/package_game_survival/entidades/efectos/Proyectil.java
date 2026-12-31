package io.github.package_game_survival.entidades.efectos;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

public class Proyectil implements Pool.Poolable {

    public enum Tipo {
        FLECHA(1f, 0.85f, 0.6f, 5f, false, PathManager.FLECHA_TEXTURE),
        ORBE_MAGICO(0.75f, 0.35f, 1f, 11f, true, PathManager.ORBE_MAGICO_TEXTURE),
        HIELO(0.55f, 0.9f, 1f, 6f, true, PathManager.PROYECTIL_HIELO_TEXTURE);

        public final Color color;
        public final float radio;
        public final boolean emiteLuz;
        final String rutaTextura;
        Tipo(float r, float g, float b, float radio, boolean emiteLuz, String rutaTextura) {
            this.color = new Color(r, g, b, 1f);
            this.radio = radio;
            this.emiteLuz = emiteLuz;
            this.rutaTextura = rutaTextura;
        }
    }

    private static final Color COLOR_REFLEJADO = new Color(1f, 0.9f, 0.3f, 1f);

    private final Vector2 posicion = new Vector2();
    private final Vector2 direccion = new Vector2();
    private final Rectangle hitbox = new Rectangle();
    private final Circle circuloExplosion = new Circle();

    private Tipo tipo = Tipo.FLECHA;
    private float velocidad, radio, radioExplosion, vidaRestante, distanciaRestante, tiempo;
    private int danio;
    private SerVivo duenio;
    private Class<? extends SerVivo> claseObjetivo;
    private TextureRegion textura;
    private boolean reflejado, destruido;

    /**
     * @param radioExplosion   0 para impacto directo.
     * @param distanciaMaxima  distancia tras la cual detona (solo si explota); <= 0 para ignorar.
     */
    public Proyectil init(Tipo tipo, float x, float y, float dirX, float dirY, float velocidad, int danio,
                          SerVivo duenio, Class<? extends SerVivo> claseObjetivo, float tiempoVida,
                          float radioExplosion, float distanciaMaxima) {
        this.tipo = tipo;
        this.posicion.set(x, y);
        this.direccion.set(dirX, dirY).nor();
        if (direccion.isZero()) direccion.set(1, 0);
        this.velocidad = velocidad;
        this.danio = danio;
        this.radio = tipo.radio;
        this.duenio = duenio;
        this.claseObjetivo = claseObjetivo;
        this.vidaRestante = tiempoVida;
        this.radioExplosion = radioExplosion;
        this.distanciaRestante = distanciaMaxima;
        this.textura = Assets.getRegionOpcional(tipo.rutaTextura);
        this.reflejado = false;
        this.destruido = false;
        this.tiempo = 0f;
        actualizarHitbox();
        return this;
    }

    private void actualizarHitbox() {
        hitbox.set(posicion.x - 2f, posicion.y - 2f, 4f, 4f);
    }

    /** @return false cuando el proyectil debe volver al pool. */
    public boolean update(float delta, IMundoJuego mundo) {
        if (destruido) return false;
        tiempo += delta;
        vidaRestante -= delta;
        float paso = velocidad * delta;
        posicion.mulAdd(direccion, paso);
        actualizarHitbox();

        // colisionaConSolido también cubre la salida del mapa.
        if (mundo.colisionaConSolido(hitbox)) {
            if (radioExplosion > 0f) explotar(mundo);
            else mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, posicion.x, posicion.y, 12f, 0.2f, getColor());
            return false;
        }

        if (radioExplosion > 0f && distanciaRestante > 0f) {
            distanciaRestante -= paso;
            if (distanciaRestante <= 0f) {
                explotar(mundo);
                return false;
            }
        }

        if (claseObjetivo == Jugador.class) {
            Jugador j = mundo.getJugador();
            if (j != null && !j.isMuerto()) {
                if (j.estaHaciendoParry() && posicion.dst(j.getCentroX(), j.getCentroY()) <= Jugador.RADIO_PARRY + radio) {
                    reflejar(j, mundo);
                    return true;
                }
                if (!j.tieneIFramesDash() && toca(j)) {
                    impactar(j, mundo);
                    return false;
                }
            }
        } else {
            Array<Enemigo> enemigos = mundo.getEnemigos();
            for (int i = enemigos.size - 1; i >= 0; i--) {
                if (i >= enemigos.size) continue;
                Enemigo e = enemigos.get(i);
                if (claseObjetivo.isInstance(e) && toca(e)) {
                    impactar(e, mundo);
                    return false;
                }
            }
        }
        if (vidaRestante <= 0f) {
            if (radioExplosion > 0f) explotar(mundo);
            return false;
        }
        return true;
    }

    private boolean toca(SerVivo s) {
        Rectangle r = s.getRectGolpe();
        float cx = MathUtils.clamp(posicion.x, r.x, r.x + r.width);
        float cy = MathUtils.clamp(posicion.y, r.y, r.y + r.height);
        return Vector2.dst2(cx, cy, posicion.x, posicion.y) <= radio * radio;
    }

    private void reflejar(Jugador j, IMundoJuego mundo) {
        if (duenio != null && !duenio.isMuerto()) {
            direccion.set(duenio.getPuntoDebilX() - posicion.x, duenio.getPuntoDebilY() - posicion.y).nor();
        } else {
            direccion.scl(-1f);
        }
        duenio = j;
        claseObjetivo = Enemigo.class;
        velocidad *= 1.5f;
        danio *= 2;
        vidaRestante = 3f;
        distanciaRestante = 0f;
        reflejado = true;
        mundo.triggerShake(5f, 0.25f);
        j.confirmarParry();
    }

    private void impactar(SerVivo victima, IMundoJuego mundo) {
        if (radioExplosion > 0f) explotar(mundo);
        else {
            daniar(victima);
            mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, posicion.x, posicion.y, 14f, 0.2f, getColor());
        }
    }

    private void daniar(SerVivo victima) {
        if (reflejado) victima.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.CRITICO);
        else if (duenio instanceof Jugador) victima.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.DANIO);
        else victima.alterarVida(-danio);
    }

    private void explotar(IMundoJuego mundo) {
        mundo.crearEfecto(EfectoProcedural.Forma.ONDA, posicion.x, posicion.y, radioExplosion, 0.35f, getColor());
        mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, posicion.x, posicion.y, radioExplosion, 0.3f, getColor());
        mundo.triggerShake(2.5f, 0.15f);
        AudioManager.getControler().playSound("explosion");

        if (claseObjetivo == Jugador.class) {
            Jugador j = mundo.getJugador();
            if (j != null && !j.isMuerto() && dentroDeExplosion(j)) {
                if (j.estaHaciendoParry()) j.confirmarParry();
                else daniar(j);
            }
        } else {
            Array<Enemigo> enemigos = mundo.getEnemigos();
            for (int i = enemigos.size - 1; i >= 0; i--) {
                if (i >= enemigos.size) continue;
                Enemigo e = enemigos.get(i);
                if (dentroDeExplosion(e)) daniar(e);
            }
        }
    }

    private boolean dentroDeExplosion(SerVivo s) {
        circuloExplosion.set(posicion.x, posicion.y, radioExplosion);
        return Intersector.overlaps(circuloExplosion, s.getRectGolpe());
    }

    /** Marca en el suelo la zona donde va a detonar el orbe. */
    public void dibujarTelegrafo(Batch b) {
        if (radioExplosion <= 0f || distanciaRestante <= 0f || reflejado) return;
        float progreso = MathUtils.clamp(1f - distanciaRestante / 200f, 0.1f, 1f);
        GraficosProcedurales.telegrafoCirculo(b, posicion.x + direccion.x * distanciaRestante,
            posicion.y + direccion.y * distanciaRestante, radioExplosion, progreso);
    }

    public void draw(Batch b) {
        float angulo = direccion.angleDeg();
        Color c = getColor();
        if (textura != null) {
            b.setColor(reflejado ? COLOR_REFLEJADO : Color.WHITE);
            if (tipo == Tipo.FLECHA) {
                float w = 30f, h = 9f;
                b.draw(textura, posicion.x - w / 2f, posicion.y - h / 2f, w / 2f, h / 2f, w, h, 1f, 1f, angulo);
            } else {
                float tam = radio * 3f;
                b.draw(textura, posicion.x - tam / 2f, posicion.y - tam / 2f, tam / 2f, tam / 2f, tam, tam, 1f, 1f, angulo);
            }
        } else {
            switch (tipo) {
                case FLECHA -> {
                    float tx = posicion.x - direccion.x * 14f, ty = posicion.y - direccion.y * 14f;
                    GraficosProcedurales.rectRotado(b, tx - direccion.x * 10f, ty - direccion.y * 10f, 24f, 4f, angulo, c.r, c.g, c.b, 0.25f);
                    GraficosProcedurales.rectRotado(b, tx, ty, 14f, 2f, angulo, c.r, c.g, c.b, 1f);
                    GraficosProcedurales.rectRotado(b, posicion.x - direccion.x * 3f, posicion.y - direccion.y * 3f, 4f, 4f, angulo, 1f, 1f, 1f, 1f);
                }
                case ORBE_MAGICO -> {
                    float pulso = 1f + MathUtils.sin(tiempo * 18f) * 0.15f;
                    GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), posicion.x, posicion.y, radio * 3f * pulso, c.r, c.g, c.b, 0.9f);
                    GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), posicion.x, posicion.y, radio, c.r, c.g, c.b, 1f);
                    GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), posicion.x, posicion.y, radio * 0.5f, 1f, 0.9f, 1f, 1f);
                }
                case HIELO -> {
                    GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), posicion.x, posicion.y, radio * 2.5f, c.r, c.g, c.b, 0.8f);
                    GraficosProcedurales.rectRotado(b, posicion.x - direccion.x * 8f, posicion.y - direccion.y * 8f, 16f, 6f, angulo, c.r, c.g, c.b, 1f);
                    GraficosProcedurales.rectRotado(b, posicion.x - direccion.x * 5f, posicion.y - direccion.y * 5f, 10f, 2.5f, angulo, 1f, 1f, 1f, 1f);
                }
            }
        }
        b.setColor(Color.WHITE);
    }

    public void destruir() { destruido = true; }
    public boolean esHostil() { return claseObjetivo == Jugador.class && !destruido; }
    public float getX() { return posicion.x; }
    public float getY() { return posicion.y; }
    public float getRadio() { return radio; }
    public Tipo getTipo() { return tipo; }
    public Color getColor() { return reflejado ? COLOR_REFLEJADO : tipo.color; }
    public SerVivo getDuenio() { return duenio; }
    public Rectangle getHitbox() { return hitbox; }

    @Override
    public void reset() {
        duenio = null;
        claseObjetivo = null;
        textura = null;
        destruido = false;
    }
}
