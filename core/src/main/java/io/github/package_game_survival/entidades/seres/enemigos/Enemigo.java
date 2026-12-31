package io.github.package_game_survival.entidades.seres.enemigos;

import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.package_game_survival.algoritmos.FlowField;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.habilidades.AtaqueBase;
import io.github.package_game_survival.habilidades.AtaqueProyectil;
import io.github.package_game_survival.managers.Dificultad;
import io.github.package_game_survival.managers.PerfilJugador;
import io.github.package_game_survival.standards.TooltipStandard;

public abstract class Enemigo extends SerVivo {

    protected Jugador objetivo;
    private final Rectangle hitbox = new Rectangle();
    private final Rectangle rectGolpe = new Rectangle();
    private final Vector2 posObjetivo = new Vector2();
    private final Vector2 dirFlujo = new Vector2();
    private final Vector2 separacion = new Vector2();
    private final Vector2 movimiento = new Vector2();
    private int vidaMostrada = -1;
    private static final float RADIO_SEPARACION = 30f;

    // Tooltip propio para poder actualizarlo
    private TooltipStandard tooltipEnemigo;

    protected float rangoAtaque = 50f;

    private boolean quemandose = false;
    private float timerQuemar = 0f;
    private final float INTERVALO_DAÑO = 0.5f;
    private final int DAÑO_POR_TICK = 5;

    private boolean dropsHabilitados = true;
    protected float tiempoAturdido = 0f;
    private float tiempoAnim = 0f;
    protected boolean danioDelJugador = false;
    private boolean elite;
    private float venenoRestante, venenoTick;
    private int venenoDps;
    private float quemaduraRestante, quemaduraTick;
    private int quemaduraDps;

    private static class DropPosible {
        Class<? extends Objeto> claseObjeto;
        float probabilidad;
        public DropPosible(Class<? extends Objeto> claseObjeto, float probabilidad) {
            this.claseObjeto = claseObjeto;
            this.probabilidad = probabilidad;
        }
    }
    private Array<DropPosible> listaDrops;

    public Enemigo(String nombre, float x, float y, float ancho, float alto,
                   int vidaInicial, int vidaMaxima, int velocidad, int danio, TextureAtlas atlas) {
        super(nombre, x, y, ancho, alto, vidaInicial, vidaMaxima, velocidad, danio, atlas);
        this.listaDrops = new Array<>();
        setSize(ancho, alto);
    }

    public void escalarDificultad(int numeroNoche) {
        Dificultad d = PerfilJugador.get().getUltimaDificultad();
        if (numeroNoche > 0) {
            setVelocidad(getVelocidad() + numeroNoche * 8);
            aumentarVidaMaxima(Math.round(getVidaMaxima() * d.hpPorNoche() * numeroNoche));
            alterarDanio(numeroNoche * 4);
            rangoAtaque += numeroNoche * 20f;
            if (habilidadPrincipal instanceof AtaqueBase atk) {
                atk.aumentarRango(numeroNoche * 22f);
                atk.escalarCooldown(Math.max(0.55f, 1f - numeroNoche * 0.07f));
            }
            if (habilidadPrincipal instanceof AtaqueProyectil proy) {
                proy.aumentarExplosion(numeroNoche * 8f);
            }
        }
        if (habilidadPrincipal instanceof AtaqueBase atk) {
            atk.variarCooldown(MathUtils.random(0.78f, 1.24f));
        }
    }

    public void marcarElite() {
        if (elite) return;
        elite = true;
        setName(getName() + " Lunarizado");
        setSize(getWidth() * 1.18f, getHeight() * 1.18f);
        aumentarVidaMaxima(Math.round(getVidaMaxima() * 0.45f));
        alterarDanio(Math.max(1, Math.round(getDanio() * 0.15f)));
        if (habilidadPrincipal instanceof AtaqueBase atk) atk.escalarCooldown(0.85f);
        setColor(0.75f, 0.65f, 1f, 1f);
    }

    public boolean esElite() { return elite; }

    public void aplicarVeneno(int dps, float duracion) {
        venenoDps = Math.max(venenoDps, dps);
        venenoRestante = Math.max(venenoRestante, duracion);
    }

    public void aplicarQuemadura(int dps, float duracion) {
        quemaduraDps = Math.max(quemaduraDps, dps);
        quemaduraRestante = Math.max(quemaduraRestante, duracion);
    }

    public void inmovilizar(float duracion) {
        aturdir(duracion);
    }

    public void aturdir(float duracion) {
        tiempoAturdido = Math.max(tiempoAturdido, duracion);
        if (habilidadPrincipal != null) habilidadPrincipal.cancelar();
    }

    public boolean estaAturdido() { return tiempoAturdido > 0f; }

    @Override
    public boolean recibirAtaque(SerVivo atacante, int danio) {
        if (isMuerto()) return false;
        if (atacante instanceof Jugador) recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.DANIO);
        else alterarVida(-danio);
        return true;
    }

    @Override
    public void recibirAtaqueDeJugador(int danio, TextoFlotante.Tipo tipo) {
        danioDelJugador = true;
        recibirDanio(danio, tipo);
        danioDelJugador = false;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (estaAturdido()) {
            for (int i = 0; i < 3; i++) {
                float a = tiempoAnim * 6f + i * 2.094f;
                GraficosProcedurales.forma(batch, GraficosProcedurales.circulo(),
                    getCentroX() + MathUtils.cos(a) * 10f, getY() + getHeight() + 4f + MathUtils.sin(a) * 3f,
                    2.5f, 1f, 0.9f, 0.2f, 1f);
            }
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    public void setQuemandose(boolean quemandose) {
        this.quemandose = quemandose;
    }

    protected void agregarDrop(Class<? extends Objeto> clase, float probabilidad) {
        listaDrops.add(new DropPosible(clase, probabilidad));
    }

    @Override
    public void agregarAlMundo(IMundoJuego mundo) {
        setMundo(mundo);
        mundo.agregarActor(this);
        this.objetivo = mundo.getJugador();
        // Creamos nuestro tooltip personalizado
        this.tooltipEnemigo = new TooltipStandard(generarInfoTooltip(), this);
    }

    private String generarInfoTooltip() {
        return getName() + "\nHP: " + getVida() + "/" + getVidaMaxima();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (isMuerto()) return;
        tiempoAnim += delta;

        // ACTUALIZAR TOOLTIP CON VIDA EN TIEMPO REAL
        if (tooltipEnemigo != null && vidaMostrada != getVida()) {
            vidaMostrada = getVida();
            tooltipEnemigo.setText(generarInfoTooltip());
        }

        if (quemandose) {
            timerQuemar += delta;
            if (timerQuemar >= INTERVALO_DAÑO) {
                timerQuemar = 0f;
                if (getVida() - DAÑO_POR_TICK <= 0) dropsHabilitados = false;
                alterarVida(-DAÑO_POR_TICK);
            }
        }
        if (venenoRestante > 0f) {
            venenoRestante -= delta;
            venenoTick -= delta;
            if (venenoTick <= 0f) {
                venenoTick = 0.5f;
                recibirAtaqueDeJugador(Math.max(1, venenoDps / 2), TextoFlotante.Tipo.VENENO);
            }
        }
        if (quemaduraRestante > 0f) {
            quemaduraRestante -= delta;
            quemaduraTick -= delta;
            if (quemaduraTick <= 0f) {
                quemaduraTick = 0.5f;
                recibirAtaqueDeJugador(Math.max(1, quemaduraDps), TextoFlotante.Tipo.DANIO);
            }
        }

        if (isMuerto()) return;
        if (tiempoAturdido > 0f) {
            tiempoAturdido -= delta;
            return;
        }
        comportamientoIA(delta);
    }

    @Override
    public void delete() {
        super.delete();
        if (mundo != null) mundo.getEnemigos().removeValue(this, true);
        if (danioDelJugador && mundo != null && mundo.getJugador() != null) {
            danioDelJugador = false;
            int orbes = MathUtils.random(1, 3) * (elite ? 2 : 1);
            for (int i = 0; i < orbes; i++) mundo.crearOrbeExperiencia(getCentroX(), getY() + 8f, 10);
            mundo.getJugador().registrarKill(this);
        }
        if (dropsHabilitados && mundo != null) {
            if (listaDrops.notEmpty() && (elite || MathUtils.randomBoolean(0.5f))) {
                float dado = MathUtils.random();
                float acumulador = 0f;
                for (DropPosible drop : listaDrops) {
                    acumulador += drop.probabilidad;
                    if (dado <= acumulador) {
                        try {
                            Objeto loot = drop.claseObjeto.getConstructor(float.class, float.class)
                                .newInstance(getX(), getY());
                            loot.agregarAlMundo(mundo);
                            mundo.getObjetos().add(loot);
                        } catch (Exception e) {}
                        break;
                    }
                }
            }
        }

    }

    protected void comportamientoIA(float delta) {
        if (getVida() <= 0) return;
        if (objetivo == null || mundo == null) return;

        float distancia = Vector2.dst(getCentroX(), getY(), objetivo.getCentroX(), objetivo.getY());

        if (distancia <= rangoAtaque) {
            posObjetivo.set(objetivo.getPuntoDebilX(), objetivo.getPuntoDebilY());
            atacar(posObjetivo, this.mundo);
            if (!estaAtacando()) {
                // Separación suave mientras espera el próximo ataque.
                calcularSeparacion();
                moverConColision(separacion.x * getVelocidad() * 0.5f * delta, separacion.y * getVelocidad() * 0.5f * delta);
            }
        } else if (!estaAtacando()) {
            moverseHaciaObjetivo(delta);
        }
    }

    private void calcularSeparacion() {
        separacion.setZero();
        Array<Enemigo> otros = mundo.getEnemigos();
        for (int i = 0; i < otros.size; i++) {
            Enemigo otro = otros.get(i);
            if (otro == this) continue;
            float dx = getCentroX() - otro.getCentroX();
            float dy = getY() - otro.getY();
            float d2 = dx * dx + dy * dy;
            if (d2 >= RADIO_SEPARACION * RADIO_SEPARACION) continue;
            if (d2 < 0.01f) {
                separacion.add(MathUtils.random(-1f, 1f), MathUtils.random(-1f, 1f));
                continue;
            }
            float d = (float) Math.sqrt(d2);
            float fuerza = (1f - d / RADIO_SEPARACION) / d;
            separacion.add(dx * fuerza, dy * fuerza);
        }
        separacion.limit(1f);
    }

    protected void moverseHaciaObjetivo(float delta) {
        if (isMuerto()) return;
        float oldX = getX();
        float oldY = getY();

        Rectangle r = getRectColision();
        float px = r.x + r.width / 2f, py = r.y + r.height / 2f;
        Rectangle ro = objetivo.getRectColision();
        float ox = ro.x + ro.width / 2f, oy = ro.y + ro.height / 2f;

        FlowField campo = mundo.getFlowField();
        if (campo != null) campo.getDireccion(px, py, dirFlujo);
        else dirFlujo.setZero();

        if (dirFlujo.isZero() || Vector2.dst2(px, py, ox, oy) < 48f * 48f) {
            movimiento.set(ox - px, oy - py).nor();
        } else {
            movimiento.set(dirFlujo);
            // Corrige hacia el centro del pasillo para no engancharse en las esquinas.
            float tam = campo.getTamCelda();
            float cx = (MathUtils.floor(px / tam) + 0.5f) * tam;
            float cy = (MathUtils.floor(py / tam) + 0.5f) * tam;
            if (dirFlujo.x == 0f) movimiento.x += (cx - px) / tam * 1.5f;
            if (dirFlujo.y == 0f) movimiento.y += (cy - py) / tam * 1.5f;
        }

        calcularSeparacion();
        movimiento.mulAdd(separacion, 0.8f).nor().scl(getVelocidad() * delta);
        moverConColision(movimiento.x, movimiento.y);
        actualizarAnimacion(oldX, oldY);
    }

    @Override
    public Rectangle getRectColision() {
        // Hitbox de pies más angosta que un tile para poder cruzar pasillos.
        hitbox.set(getCentroX() - 10f, getY(), 20f, 14f);
        return hitbox;
    }

    @Override
    public Rectangle getRectGolpe() {
        rectGolpe.set(getX(), getY(), getWidth(), getHeight() * 0.75f);
        return rectGolpe;
    }
    public void setObjetivo(Jugador objetivo) { this.objetivo = objetivo; }

}
