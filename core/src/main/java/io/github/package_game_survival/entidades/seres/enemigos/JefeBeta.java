package io.github.package_game_survival.entidades.seres.enemigos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.EstadoAnimacion;
import io.github.package_game_survival.interfaces.IAtaque;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.Dificultad;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.PerfilJugador;

public class JefeBeta extends Enemigo {

    public static final String NOMBRE = "El Vigia Glacial";
    public static final String TITULO_HUD = "EL VIGIA GLACIAL";
    public static final String TITULO_DESATADO = "EL VIGIA DESATADO";
    public static final Color COLOR_HIELO = new Color(0.55f, 0.85f, 1f, 1f);
    private static final Color COLOR_FASE2 = new Color(0.7f, 0.45f, 1f, 1f);

    private static final float RANGO_ACTIVACION = 280f;
    private static final float DISTANCIA_PREFERIDA = 110f;
    private static final float RADIO_IMPACTO = 78f;
    private static final int MAX_INVOCACIONES = 4;
    private static final float CD_LLAMADO = 18f;

    private enum PatronA {
        ABANICO(0.9f), IMPACTO(1.1f), BARRIDO(1.0f), LANZA(1.15f), GRIETA(1.2f);
        final float casteo;
        PatronA(float c) { this.casteo = c; }
    }

    private enum PatronB { PULSO, ASTILLA, PASO, LLAMADO }

    private PatronA patronA = PatronA.IMPACTO;
    private PatronB patronB = PatronB.PULSO;
    private boolean casteando, desatado, transicion;
    private float timerCasteo, duracionCasteo = 1f, descanso = 1.6f, tiempo;
    private float timerCanalB, timerLlamado;
    private float timerTransicion;
    private int hpDesatado;
    private boolean lanzaFijada;
    private final Vector2 origen = new Vector2();
    private final Vector2 destino = new Vector2();
    private final Vector2 destLanza = new Vector2();
    private final Rectangle rectPrueba = new Rectangle();
    private final Vector2 empuje = new Vector2();

    public JefeBeta(float x, float y) {
        super(NOMBRE, x, y, 64, 80, 800, 800, 55, 20, cargarAtlas());
        this.topeVidaPermitida = 8000;
        this.rangoAtaque = RANGO_ACTIVACION;
        if (!Assets.estaCargado(PathManager.JEFE_ATLAS)) setColor(0.6f, 0.85f, 1f, 1f);
        this.habilidadPrincipal = new AtaquesJefe();
        this.timerLlamado = 4f;
    }

    private static TextureAtlas cargarAtlas() {
        TextureAtlas propio = Assets.get(PathManager.JEFE_ATLAS, TextureAtlas.class);
        return propio != null ? propio : Assets.get(PathManager.ENEMIGO_ATLAS, TextureAtlas.class);
    }

    public boolean isFase2() { return desatado; }
    public boolean enTransicion() { return transicion; }

    public String tituloHud() { return desatado ? TITULO_DESATADO : TITULO_HUD; }

    @Override public void setQuemandose(boolean quemandose) { /* inmune al sol */ }
    @Override public void escalarDificultad(int numeroNoche) {}
    @Override public void recibirEmpuje(float fuerzaX, float fuerzaY) { /* pesado */ }

    @Override
    public void aturdir(float duracion) {
        tiempoAturdido = Math.max(tiempoAturdido, duracion * 0.4f);
    }

    @Override
    public void agregarAlMundo(IMundoJuego mundo) {
        super.agregarAlMundo(mundo);
        int nivel = mundo.getJugador() != null ? mundo.getJugador().getNivel() : 5;
        Dificultad d = PerfilJugador.get().getUltimaDificultad();
        int hp1 = Math.round((800 + 45 * nivel) * d.multHpJefe());
        hpDesatado = Math.round((1250 + 65 * nivel) * d.multHpJefe());
        aumentarVidaMaxima(Math.max(0, hp1 - getVidaMaxima()));
        alterarVida(getVidaMaxima() - getVida());
        timerCanalB = d.intervaloCanalB(false);
    }

    @Override
    public void alterarVida(int cantidad) {
        if (transicion) return;
        if (!desatado && cantidad < 0 && getVida() + cantidad <= 0) {
            super.alterarVida(-(getVida() - 1));
            iniciarResurreccion();
            return;
        }
        super.alterarVida(cantidad);
    }

    private void iniciarResurreccion() {
        transicion = true;
        timerTransicion = 2.4f;
        casteando = false;
        if (habilidadPrincipal != null) habilidadPrincipal.cancelar();
        if (mundo != null) {
            mundo.triggerHitstopEpico(0.45f);
            mundo.triggerShake(12f, 0.8f);
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getCentroY(), 180f, 0.8f, COLOR_HIELO);
            mundo.mostrarTexto("RESURRECCION", getCentroX(), getY() + getHeight() + 24f, TextoFlotante.Tipo.CRITICO);
            mundo.apagarCalorHoguera(6f);
            AudioManager.getControler().playSound("revivirJefe");
            empujarJugador();
        }
    }

    private void empujarJugador() {
        Jugador j = mundo.getJugador();
        if (j == null) return;
        empuje.set(j.getCentroX() - getCentroX(), j.getY() - getY()).nor();
        if (empuje.isZero()) empuje.set(0f, 1f);
        j.recibirEmpuje(empuje.x * 140f, empuje.y * 140f);
    }

    private void completarResurreccion() {
        transicion = false;
        desatado = true;
        aumentarVidaMaxima(Math.max(0, hpDesatado - getVidaMaxima()));
        alterarVida(getVidaMaxima() - getVida());
        setName("El Vigia Desatado");
        if (mundo != null) {
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getCentroY(), 160f, 0.6f, COLOR_FASE2);
            esparcirEscarcha();
        }
        timerCanalB = PerfilJugador.get().getUltimaDificultad().intervaloCanalB(true);
    }

    private void esparcirEscarcha() {
        float hx = mundo.hogueraX(), hy = mundo.hogueraY();
        for (int i = 0; i < 4; i++) {
            float a = i * 90f + 20f;
            float x = getCentroX() + MathUtils.cosDeg(a) * 90f;
            float y = getY() + MathUtils.sinDeg(a) * 90f;
            if (Vector2.dst2(x, y, hx, hy) < 80f * 80f) continue;
            mundo.crearBaldosaHielo(x, y, 36f, 6f, 0.7f);
        }
    }

    @Override
    public void act(float delta) {
        tiempo += delta;
        if (transicion) {
            timerTransicion -= delta;
            if (timerTransicion <= 0f) completarResurreccion();
            return;
        }
        super.act(delta);
    }

    @Override
    protected void comportamientoIA(float delta) {
        if (objetivo == null || mundo == null || transicion) return;
        Dificultad d = PerfilJugador.get().getUltimaDificultad();
        descanso -= delta;
        timerCanalB -= delta;
        if (timerLlamado > 0f) timerLlamado -= delta;

        if (casteando && timerCanalB <= 0f) {
            ejecutarCanalB();
            timerCanalB = d.intervaloCanalB(desatado) * MathUtils.random(0.85f, 1.15f);
        }

        float dist = Vector2.dst(getCentroX(), getY(), objetivo.getCentroX(), objetivo.getY());
        if (descanso <= 0f && !casteando && dist <= RANGO_ACTIVACION) {
            atacar(destino.set(objetivo.getPuntoDebilX(), objetivo.getPuntoDebilY()), mundo);
        } else if (!casteando && dist > DISTANCIA_PREFERIDA) {
            moverseHaciaObjetivo(delta);
        } else if (!casteando) {
            actualizarAnimacion(getX(), getY());
        }

        if (casteando && patronA == PatronA.LANZA && !lanzaFijada) {
            destLanza.set(objetivo.getPuntoDebilX(), objetivo.getPuntoDebilY());
            if (timerCasteo <= 0.2f) lanzaFijada = true;
        }
    }

    private PatronA siguientePatronA() {
        PatronA next;
        do {
            if (!desatado) {
                int r = MathUtils.random(2);
                next = r == 0 ? PatronA.ABANICO : r == 1 ? PatronA.IMPACTO : PatronA.BARRIDO;
            } else {
                PatronA[] todos = PatronA.values();
                next = todos[MathUtils.random(todos.length - 1)];
            }
        } while (next == patronA);
        return next;
    }

    private void ejecutarPatronA() {
        switch (patronA) {
            case ABANICO -> {
                int n = desatado ? 7 : 5;
                float base = anguloApuntado();
                float apertura = desatado ? 70f : 60f;
                for (int i = 0; i < n; i++) {
                    float a = base - apertura / 2f + apertura * i / (n - 1);
                    mundo.crearProyectil().init(Proyectil.Tipo.HIELO, origen.x, origen.y,
                        MathUtils.cosDeg(a), MathUtils.sinDeg(a), 230f, 14,
                        this, Jugador.class, 2.5f, 0f, 0f);
                }
                AudioManager.getControler().playSound("disparo");
            }
            case IMPACTO -> {
                mundo.crearEfecto(EfectoProcedural.Forma.ONDA, destino.x, destino.y, RADIO_IMPACTO, 0.45f, COLOR_HIELO);
                mundo.triggerShake(8f, 0.4f);
                AudioManager.getControler().playSound("impactoGlacial");
                if (Vector2.dst(destino.x, destino.y, objetivo.getPuntoDebilX(), objetivo.getPuntoDebilY()) <= RADIO_IMPACTO) {
                    objetivo.recibirAtaque(this, 24);
                }
                if (desatado) mundo.crearBaldosaHielo(destino.x, destino.y, 40f, 3.5f, 0.65f);
            }
            case BARRIDO -> {
                barridoCono(anguloApuntado());
                if (desatado) barridoCono(anguloApuntado() + 35f);
            }
            case LANZA -> {
                Vector2 d = lanzaFijada ? destLanza : destino;
                mundo.crearProyectil().init(Proyectil.Tipo.HIELO, origen.x, origen.y,
                    d.x - origen.x, d.y - origen.y, 280f, 16, this, Jugador.class, 2.2f, 0f, 0f);
            }
            case GRIETA -> ejecutarGrieta();
        }
    }

    private void barridoCono(float angulo) {
        float cx = origen.x, cy = origen.y;
        if (objetivo != null) {
            float dx = objetivo.getCentroX() - cx, dy = objetivo.getPuntoDebilY() - cy;
            float ang = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
            float diff = Math.abs(((ang - angulo + 540f) % 360f) - 180f);
            float dist = Vector2.dst(cx, cy, objetivo.getCentroX(), objetivo.getPuntoDebilY());
            if (diff <= 32f && dist <= 125f) objetivo.recibirAtaque(this, 18);
        }
        mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, cx, cy, 80f, 0.25f, COLOR_HIELO);
    }

    private void ejecutarGrieta() {
        float cx = getCentroX(), cy = getY() + 10f;
        mundo.crearEfecto(EfectoProcedural.Forma.RAYO, cx - 220f, cy, cx + 220f, cy, COLOR_HIELO);
        mundo.crearEfecto(EfectoProcedural.Forma.RAYO, cx, cy - 220f, cx, cy + 220f, COLOR_HIELO);
        if (objetivo == null) return;
        float dx = Math.abs(objetivo.getCentroX() - cx);
        float dy = Math.abs(objetivo.getY() - cy);
        boolean enPasillo = dx < 28f || dy < 28f;
        if (!enPasillo && (dx < 160f || dy < 160f)) objetivo.recibirAtaque(this, 20);
    }

    private void ejecutarCanalB() {
        PatronB[] ops = desatado
            ? new PatronB[]{PatronB.PULSO, PatronB.ASTILLA, PatronB.PASO, PatronB.LLAMADO}
            : new PatronB[]{PatronB.PULSO, PatronB.ASTILLA, PatronB.LLAMADO};
        patronB = ops[MathUtils.random(ops.length - 1)];
        if (patronB == PatronB.LLAMADO && (timerLlamado > 0f || contarMinions() >= MAX_INVOCACIONES)) {
            patronB = PatronB.ASTILLA;
        }
        switch (patronB) {
            case PULSO -> {
                mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getY() + 10f, 70f, 0.3f, COLOR_HIELO);
                if (objetivo != null && Vector2.dst2(getCentroX(), getY(), objetivo.getCentroX(), objetivo.getY()) < 70f * 70f) {
                    objetivo.recibirAtaque(this, 10);
                }
            }
            case ASTILLA -> mundo.crearProyectil().init(Proyectil.Tipo.HIELO, getPuntoDebilX(), getPuntoDebilY(),
                objetivo.getCentroX() - getPuntoDebilX(), objetivo.getPuntoDebilY() - getPuntoDebilY(),
                320f, 10, this, Jugador.class, 1.8f, 0f, 0f);
            case PASO -> {
                mundo.crearBaldosaHielo(objetivo.getCentroX() - 24f, objetivo.getY(), 28f, 4f, 0.65f);
                mundo.crearBaldosaHielo(objetivo.getCentroX() + 24f, objetivo.getY() + 20f, 28f, 4f, 0.65f);
            }
            case LLAMADO -> {
                invocar(-50f);
                invocar(50f);
                timerLlamado = CD_LLAMADO;
            }
        }
    }

    private int contarMinions() {
        int n = 0;
        for (int i = 0; i < mundo.getEnemigos().size; i++) {
            if (mundo.getEnemigos().get(i) != this && !mundo.getEnemigos().get(i).isMuerto()) n++;
        }
        return n;
    }

    private void invocar(float offsetX) {
        if (contarMinions() >= MAX_INVOCACIONES) return;
        float x = getCentroX() - 15f + offsetX, y = getY();
        rectPrueba.set(x, y, 30f, 40f);
        if (mundo.colisionaConSolido(rectPrueba)) {
            x = getCentroX() - 15f;
            y = getY();
        }
        InvasorDeLaLuna invocado = new InvasorDeLaLuna(x, y);
        invocado.agregarAlMundo(mundo);
        mundo.getEnemigos().add(invocado);
        mundo.crearEfecto(EfectoProcedural.Forma.ONDA, x + 15f, y + 20f, 40f, 0.4f, COLOR_FASE2);
    }

    private float anguloApuntado() {
        return MathUtils.atan2(destino.y - origen.y, destino.x - origen.x) * MathUtils.radiansToDegrees;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color c = desatado ? COLOR_FASE2 : COLOR_HIELO;
        float pulso = 1f + MathUtils.sin(tiempo * 6f) * 0.08f;
        GraficosProcedurales.forma(batch, GraficosProcedurales.brillo(), getCentroX(), getCentroY(),
            (desatado ? 80f : 60f) * pulso, c.r, c.g, c.b, desatado ? 0.8f : 0.35f);
        if (transicion) {
            float r = (2.4f - timerTransicion) * 90f;
            GraficosProcedurales.forma(batch, GraficosProcedurales.anillo(), getCentroX(), getCentroY(), r, 1f, 1f, 1f, 0.8f);
        }
        super.draw(batch, parentAlpha);
    }

    @Override
    public void delete() {
        super.delete();
        casteando = false;
        if (mundo != null && isMuerto()) {
            mundo.triggerHitstopEpico(0.6f);
            mundo.triggerShake(14f, 1.2f);
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getCentroY(), 220f, 0.9f, COLOR_HIELO);
            mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, getCentroX(), getCentroY(), 260f, 0.8f, Color.WHITE);
        }
    }

    private class AtaquesJefe implements IAtaque {
        @Override
        public void intentarAtacar(SerVivo atacante, Vector2 punto, IMundoJuego m) {
            if (casteando || transicion) return;
            patronA = siguientePatronA();
            origen.set(getPuntoDebilX(), getPuntoDebilY());
            destino.set(punto);
            destLanza.set(punto);
            lanzaFijada = false;
            duracionCasteo = timerCasteo = patronA.casteo;
            casteando = true;
            getVisual().reproducirAccion(EstadoAnimacion.ATTACK, duracionCasteo);
        }

        @Override
        public void update(float delta) {
            if (!casteando) return;
            timerCasteo -= delta;
            if (timerCasteo <= 0f) {
                casteando = false;
                descanso = desatado ? 1.1f : 1.6f;
                ejecutarPatronA();
            }
        }

        @Override public boolean estaCasteando() { return casteando; }
        @Override public boolean isEnCooldown() { return descanso > 0f; }
        @Override public void cancelar() { casteando = false; descanso = 1f; }

        @Override
        public void dibujarTelegrafo(Batch b) {
            if (!casteando) return;
            float p = MathUtils.clamp(1f - timerCasteo / duracionCasteo, 0f, 1f);
            switch (patronA) {
                case ABANICO -> {
                    float base = anguloApuntado();
                    int n = desatado ? 7 : 5;
                    float apertura = desatado ? 70f : 60f;
                    for (int i = 0; i < n; i++) {
                        float a = base - apertura / 2f + apertura * i / (n - 1);
                        GraficosProcedurales.telegrafoRect(b, origen.x, origen.y, 240f, 6f, a, p);
                    }
                }
                case IMPACTO -> GraficosProcedurales.telegrafoCirculo(b, destino.x, destino.y, RADIO_IMPACTO, p);
                case BARRIDO -> GraficosProcedurales.cono(b, origen.x, origen.y, 125f, anguloApuntado(), 0.4f, 0.8f, 1f, 0.2f + 0.4f * p);
                case LANZA -> {
                    Vector2 d = lanzaFijada ? destLanza : destLanza.set(objetivo.getPuntoDebilX(), objetivo.getPuntoDebilY());
                    GraficosProcedurales.telegrafoRect(b, origen.x, origen.y, 260f, 8f,
                        MathUtils.atan2(d.y - origen.y, d.x - origen.x) * MathUtils.radiansToDegrees, p);
                }
                case GRIETA -> {
                    GraficosProcedurales.rectRotado(b, getCentroX() - 220f, getY() + 10f, 440f, 18f, 0f, 0.5f, 0.8f, 1f, 0.25f + 0.4f * p);
                    GraficosProcedurales.rectRotado(b, getCentroX(), getY() - 210f, 440f, 18f, 90f, 0.5f, 0.8f, 1f, 0.25f + 0.4f * p);
                }
            }
            b.setColor(Color.WHITE);
        }
    }
}
