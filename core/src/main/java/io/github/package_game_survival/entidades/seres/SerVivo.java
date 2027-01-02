package io.github.package_game_survival.entidades.seres;

import io.github.package_game_survival.entidades.efectos.EfectoMuerte;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.Entidad;
import io.github.package_game_survival.interfaces.EstadoAnimacion;
import io.github.package_game_survival.interfaces.IAtaque;
import io.github.package_game_survival.interfaces.IEstrategiaMovimiento;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GestorAnimacion;
import io.github.package_game_survival.managers.PathManager;

public abstract class SerVivo extends Entidad {

    private int vida;
    private int vidaMinima = 0;
    protected int vidaMaxima;

    protected int topeVidaPermitida = 300;
    protected int limiteDanio = 150;

    private int velocidad;
    private int danio;

    protected IEstrategiaMovimiento estrategia;
    protected IAtaque habilidadPrincipal;
    protected IMundoJuego mundo;
    private TextureAtlas atlas;
    private GestorAnimacion visual;
    private float tiempoHurt = 0f;
    private boolean isHurt = false;
    private static final float DURACION_ROJO = 0.18f;
    protected TextoFlotante.Tipo tipoTextoDanio = TextoFlotante.Tipo.DANIO;
    private boolean muerto = false;
    private enum Direccion { UP, DOWN, LEFT, RIGHT }
    private Direccion ultimaDireccion = Direccion.DOWN;
    private float velEmpujeX;
    private float velEmpujeY;
    private static final float FRICCION_EMPUJE = 8.5f;
    private static final float CORTE_EMPUJE = 10f;
    private static final float TOPE_VEL_EMPUJE = 380f;

    public SerVivo(String nombre, float x, float y, float ancho, float alto,
                   int vidaInicial, int vidaMaxima, int velocidad, int danio, TextureAtlas atlas) {
        super(nombre, x, y, ancho, alto);
        this.velocidad = velocidad;
        this.vida = vidaInicial;
        this.vidaMaxima = vidaMaxima;
        this.danio = danio;
        this.atlas = atlas;

        try {
            AudioManager.getControler().loadSound("hit", PathManager.HIT_SOUND);
        } catch (Exception e) {}

        this.visual = new GestorAnimacion();
        if (atlas != null) visual.inicializarAtlas(atlas);
    }

    public void recibirEmpuje(float fuerzaX, float fuerzaY) {
        if (muerto) return;
        // La fuerza antigua era un desplazamiento instantaneo; ahora es un impulso suave.
        velEmpujeX += fuerzaX * 4.2f;
        velEmpujeY += fuerzaY * 4.2f;
        float mag2 = velEmpujeX * velEmpujeX + velEmpujeY * velEmpujeY;
        float tope2 = TOPE_VEL_EMPUJE * TOPE_VEL_EMPUJE;
        if (mag2 > tope2) {
            float mag = (float) Math.sqrt(mag2);
            velEmpujeX = velEmpujeX / mag * TOPE_VEL_EMPUJE;
            velEmpujeY = velEmpujeY / mag * TOPE_VEL_EMPUJE;
        }
    }

    private void actualizarEmpuje(float delta) {
        if (velEmpujeX == 0f && velEmpujeY == 0f) return;
        moverConColision(velEmpujeX * delta, velEmpujeY * delta);
        float amort = Math.max(0f, 1f - FRICCION_EMPUJE * delta);
        velEmpujeX *= amort;
        velEmpujeY *= amort;
        if (velEmpujeX * velEmpujeX + velEmpujeY * velEmpujeY < CORTE_EMPUJE * CORTE_EMPUJE) {
            velEmpujeX = 0f;
            velEmpujeY = 0f;
        }
    }

    /** Mueve con deslizamiento por ejes. */
    public void moverConColision(float dx, float dy) {
        if (dx != 0) intentarMover(dx, 0);
        if (dy != 0) intentarMover(0, dy);
    }

    protected boolean intentarMover(float dx, float dy) {
        float oldX = getX();
        float oldY = getY();
        moveBy(dx, dy);
        if (colisionaConMundo()) {
            setX(oldX);
            setY(oldY);
            return false;
        }
        return true;
    }

    protected boolean colisionaConMundo() {
        if (mundo == null) return false;
        if (getX() < 0) return true;
        if (getY() < 0) return true;
        if (getX() + getWidth() > mundo.getAncho()) return true;
        if (getY() + getHeight() > mundo.getAlto()) return true;

        return mundo.colisionaConSolido(getRectColision());
    }

    public void alterarVelocidad(int cantidad) {
        this.velocidad += cantidad;
    }

    public void alterarDanio(int cantidad) {
        this.danio += cantidad;
        if (this.danio > limiteDanio) this.danio = limiteDanio;
        if (this.danio < 0) this.danio = 0;
    }

    public void aumentarVidaMaxima(int cantidad) {
        if (this.vidaMaxima + cantidad <= topeVidaPermitida) {
            this.vidaMaxima += cantidad;
            this.vida += cantidad;
        } else {
            int diferencia = topeVidaPermitida - this.vidaMaxima;
            if (diferencia > 0) {
                this.vidaMaxima = topeVidaPermitida;
                this.vida += diferencia;
            }
        }
    }

    /** Aplica daño mostrando el número con el color indicado. */
    public void recibirDanio(int danio, TextoFlotante.Tipo tipo) {
        TextoFlotante.Tipo previo = tipoTextoDanio;
        tipoTextoDanio = tipo;
        alterarVida(-danio);
        tipoTextoDanio = previo;
    }

    /**
     * Golpe cuerpo a cuerpo o de área proveniente de otro ser.
     * @return true si el golpe conectó (false si fue esquivado o bloqueado).
     */
    public boolean recibirAtaque(SerVivo atacante, int danio) {
        if (muerto) return false;
        alterarVida(-danio);
        return true;
    }

    /** Daño atribuible al jugador (golpes, proyectiles reflejados, efectos). */
    public void recibirAtaqueDeJugador(int danio, TextoFlotante.Tipo tipo) {
        recibirDanio(danio, tipo);
    }

    public void reducirVidaMaxima(int cantidad) {
        vidaMaxima = Math.max(1, vidaMaxima - cantidad);
        vida = Math.min(vida, vidaMaxima);
    }

    public void alterarVida(int cantidad) {
        if (muerto) return;
        int vidaPrevia = this.vida;
        this.vida += cantidad;
        if (mundo != null && cantidad != 0) {
            int mostrado = cantidad < 0 ? -cantidad : Math.min(cantidad, vidaMaxima - vidaPrevia);
            if (mostrado > 0) {
                mundo.mostrarNumero(mostrado, getCentroX(), getY() + getHeight() + 10f,
                    cantidad < 0 ? tipoTextoDanio : TextoFlotante.Tipo.CURACION);
            }
        }
        if (cantidad < 0) {
            isHurt = true;
            tiempoHurt = DURACION_ROJO;
            try { AudioManager.getControler().playSound("hit"); } catch(Exception e){}
        }
        this.vida = Math.max(vidaMinima, Math.min(vida, vidaMaxima));
        if (vida <= vidaMinima) {
            muerto = true;
            if (visual.reproducirAccion(EstadoAnimacion.DEATH, 0f) && mundo != null) {
                mundo.agregarActor(new EfectoMuerte(visual, this));
            }
            delete();
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (muerto) return;

        if (habilidadPrincipal != null) habilidadPrincipal.update(delta);
        if (visual != null) visual.update(delta);
        actualizarEmpuje(delta);

        if (isHurt) {
            tiempoHurt -= delta;
            if (tiempoHurt <= 0) isHurt = false;
        }
    }

    @Override
    public void agregarAlMundo(IMundoJuego mundo) {
        this.mundo = mundo;
        super.agregarAlMundo(mundo);
    }

    public void atacar(Vector2 destino, IMundoJuego mundo) {
        if (!muerto && habilidadPrincipal != null) {
            boolean antes = habilidadPrincipal.estaCasteando();
            habilidadPrincipal.intentarAtacar(this, destino, mundo);
            if (!antes && habilidadPrincipal.estaCasteando()) visual.reproducirAccion(EstadoAnimacion.ATTACK, 0f);
        }
    }

    public boolean estaAtacando() {
        return habilidadPrincipal != null && habilidadPrincipal.estaCasteando();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        TextureRegion currentFrame = this.visual.getFrame();
        if (currentFrame == null) return;
        dibujarConImpacto(batch, currentFrame, parentAlpha, false);
    }

    /** Dibuja el sprite aplicando flash, escala y vibración mientras dura el impacto. */
    protected void dibujarConImpacto(Batch batch, TextureRegion frame, float parentAlpha, boolean espejar) {
        Color color = getColor();
        float alpha = color.a * parentAlpha;
        float w = getWidth(), h = getHeight();
        float x = getX(), y = getY();

        if (!isHurt) {
            batch.setColor(color.r, color.g, color.b, alpha);
            dibujarFrame(batch, frame, x, y, w, h, espejar);
            batch.setColor(Color.WHITE);
            return;
        }

        float t = MathUtils.clamp(tiempoHurt / DURACION_ROJO, 0f, 1f);
        float nw = w * (1f + 0.18f * t);
        float nh = h * (1f - 0.10f * t);
        x += (w - nw) / 2f + MathUtils.sin(tiempoHurt * 120f) * 2f * t;

        batch.setColor(color.r, color.g * (1f - 0.6f * t), color.b * (1f - 0.6f * t), alpha);
        dibujarFrame(batch, frame, x, y, nw, nh, espejar);

        // Flash blanco aditivo en la primera mitad del impacto.
        if (t > 0.5f) {
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            batch.setColor(1f, 1f, 1f, (t - 0.5f) * 2f * alpha);
            dibujarFrame(batch, frame, x, y, nw, nh, espejar);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        }
        batch.setColor(Color.WHITE);
    }

    private void dibujarFrame(Batch batch, TextureRegion frame, float x, float y, float w, float h, boolean espejar) {
        if (espejar) batch.draw(frame, x + w, y, -w, h);
        else batch.draw(frame, x, y, w, h);
    }

    protected void actualizarAnimacion(float oldX, float oldY) {
        if (atlas == null) return;
        float dx = getX() - oldX;
        float dy = getY() - oldY;
        if (Math.abs(dx) < 0.01f && Math.abs(dy) < 0.01f) {
            visual.setEstado(EstadoAnimacion.IDLE_DOWN);
        } else {
            if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) { visual.setEstado(EstadoAnimacion.WALK_RIGHT); ultimaDireccion = Direccion.RIGHT; }
                else { visual.setEstado(EstadoAnimacion.WALK_LEFT); ultimaDireccion = Direccion.LEFT; }
            } else {
                if (dy > 0) { visual.setEstado(EstadoAnimacion.WALK_UP); ultimaDireccion = Direccion.UP; }
                else { visual.setEstado(EstadoAnimacion.WALK_DOWN); ultimaDireccion = Direccion.DOWN; }
            }
        }
    }

    public boolean isMuerto() { return muerto; }

    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public float getCentroX() { return getX() + getWidth() / 2f; }
    public int getVelocidad() { return velocidad; }
    public void setVelocidad(int velocidad) { this.velocidad = velocidad; }
    public int getDanio() { return danio; }
    public void setMundo(IMundoJuego mundo) { this.mundo = mundo; }
    public IMundoJuego getMundo() { return mundo; }
    /** Punto al que apuntan los ataques enemigos. */
    public float getPuntoDebilX() { return getCentroX(); }
    public float getPuntoDebilY() { return getY() + getHeight() * 0.35f; }

    /** Área usada para recibir golpes; por defecto coincide con la de movimiento. */
    public Rectangle getRectGolpe() { return getRectColision(); }
    public IEstrategiaMovimiento getEstrategia() { return estrategia; }
    public void setEstrategia(IEstrategiaMovimiento estrategia) { this.estrategia = estrategia; }
    public GestorAnimacion getVisual() { return visual; }
    public TextureAtlas getAtlas() { return atlas; }
    public IAtaque getHabilidadPrincipal() { return habilidadPrincipal; }
}
