package io.github.package_game_survival.entidades.seres.jugadores;

import io.github.package_game_survival.habilidades.AtaqueBase;
import io.github.package_game_survival.roguelike.ModificadorRoguelike;
import io.github.package_game_survival.interfaces.EstadoAnimacion;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.Color;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import io.github.package_game_survival.entidades.objetos.Hoguera;
import io.github.package_game_survival.entidades.mapas.Escenario;
import io.github.package_game_survival.entidades.objetos.Cama;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.entidades.objetos.ObjetoConsumible;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.habilidades.AtaqueAranazo;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.Dificultad;
import io.github.package_game_survival.managers.GestorTiempo;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.standards.TooltipStandard;

public abstract class Jugador extends SerVivo {

    private final Array<Objeto> inventario = new Array<>();
    private final Rectangle hitbox;

    public static final int SLOTS_INVENTARIO = 9;
    private int slotSeleccionado = 0;
    private float tiempoUltimoDañoContacto = 0f;
    private static final float COOLDOWN_DANO_CONTACTO = 1.0f;

    private boolean invulnerable = false;
    private float tiempoInvulnerable = 0f;
    private float duracionInvulnerabilidad = 0.85f;

    private boolean sintiendoCalor = false;

    private final Vector3 tempVecInput = new Vector3();
    private final Vector2 tempDirMovimiento = new Vector2();
    private final Vector2 tempDestino = new Vector2();
    private final Rectangle rectDrop = new Rectangle();
    // --- Dash ---
    public static final float DURACION_DASH = 0.16f;
    private static final float MULTIPLICADOR_DASH = 3.2f;
    private static final float IFRAMES_EXTRA_DASH = 0.08f;
    private static final int CANT_AFTERIMAGES = 4;
    private static final float VIDA_AFTERIMAGE = 0.25f;
    protected float cooldownDash = 1.4f;
    private float timerDash, timerCooldownDash, timerIFramesDash, timerAfterimage;
    private final Vector2 dirDash = new Vector2();
    private final Vector2 inputMovimiento = new Vector2();
    private final float[] aiX = new float[CANT_AFTERIMAGES];
    private final float[] aiY = new float[CANT_AFTERIMAGES];
    private final float[] aiVida = new float[CANT_AFTERIMAGES];
    private final TextureRegion[] aiFrame = new TextureRegion[CANT_AFTERIMAGES];
    private int aiIndice;

    // --- Parry ---
    public static final float RADIO_PARRY = 30f;
    private float ventanaParry = 0.24f;
    private float cooldownParryFallo = 1.9f;
    private float cooldownParryAcierto = 0.65f;
    private float timerParry, timerCooldownParry, cooldownParryActual = 1.9f;
    private boolean parryAcertado;
    private boolean parryReduceCombo;
    private final Vector2 facing = new Vector2(0f, -1f);

    private final Rectangle rectGolpe = new Rectangle();

    // --- Progresión de la partida ---
    private static final float VENTANA_COMBO = 4.0f;
    private static final int MAX_BONO_COMBO = 30;
    private int nivel = 1, experiencia, mejorasPendientes, kills;
    private int combo;
    private float timerCombo;
    private float bonoDanio;
    private int danioTemporal;
    private float multiplicadorVelocidad = 1f;
    private float slowTerreno = 1f;
    private float radioIman = 115f;
    private float radioCalorExtra;
    private float reduccionGuardia;
    private boolean focoLetal;
    private boolean dashDejaFuego;
    private boolean giroFuegoDesbloqueado;
    private boolean estocadaDesbloqueada;
    private static final float CD_GIRO_FUEGO = 5.5f;
    private static final float CD_ESTOCADA = 6.0f;
    private static final float IFRAMES_CONTACTO_HABILIDAD = 1.5f;
    private static final float ALCANCE_ESTOCADA = 118f;
    private static final float COS_CONO_ESTOCADA = 0.72f;
    private static final float DURACION_ESTOCADA = 0.24f;
    private float cooldownGiro = CD_GIRO_FUEGO;
    private float cooldownEstocada = CD_ESTOCADA;
    private float multRadioGiro = 1f, multDanioGiro = 1f;
    private float multDanioEstocada = 1f, extraAlcanceEstocada;
    private float bonoUltimoEstocada;
    private float timerGiroFuego, timerEstocada, timerCdGiro, timerCdEstocada, timerIFramesHabilidad;
    private int hitsEstocada;
    private final Vector2 dirEstocada = new Vector2();
    private final Vector2 dirGiro = new Vector2();
    private final Array<ModificadorRoguelike> modificadores = new Array<>();
    private final Array<String> idsOfrecidosReciente = new Array<>();

    private static final float[] OFFSETS_X = {4, -4, 0, 0, 8, -8, 0, 0};
    private static final float[] OFFSETS_Y = {0, 0, 4, -4, 0, 0, 8, -8};
    private static final Color COLOR_GIRO = new Color(1f, 0.45f, 0.1f, 1f);



    public Jugador(String nombre, float x, float y, int vidaMax, int velocidad, int danioBase, TextureAtlas atlas) {
        super(nombre, x, y, 24, 40, vidaMax, vidaMax, velocidad, danioBase, atlas);

        AudioManager.getControler().loadSound("agarrar", PathManager.GRAB_OBJECT_SOUND);
        AudioManager.getControler().loadSound("consumir", PathManager.CONSUMIR_SOUND);

        this.hitbox = new Rectangle(x, y, 14, 12);
        this.setSize(24, 40);
        this.topeVidaPermitida = 400;
        this.tipoTextoDanio = TextoFlotante.Tipo.DANIO_RECIBIDO;
    }

    public void aplicarDificultad(Dificultad d) {
        int spd = d.spdGuerrero();
        alterarVelocidad(spd - getVelocidadBase());
        duracionInvulnerabilidad = d.iframesGolpe();
        ventanaParry = d.parryVentana();
        cooldownParryFallo = d.parryCdFallo();
        cooldownParryAcierto = d.parryCdAcierto();
        cooldownParryActual = cooldownParryFallo;
        parryReduceCombo = d.tensionAlta();
    }

    public void mejorarRangoAtaque(float rangoExtra, float areaExtra) {
        if (habilidadPrincipal instanceof AtaqueAranazo) {
            AtaqueAranazo ataque = (AtaqueAranazo) habilidadPrincipal;
            ataque.aumentarRango(rangoExtra);
            ataque.aumentarArea(areaExtra);
        }
    }

    @Override
    public void alterarVida(int cantidad) {
        if (cantidad < 0 && (invulnerable || tieneIFramesDash())) return;
        if (cantidad < 0) {
            int danio = aplicarModificadoresDanio(-cantidad);
            if (danio <= 0) return;
            cantidad = -danio;
        }
        super.alterarVida(cantidad);
        if (cantidad < 0) {
            activarInvulnerabilidad();
            if (mundo != null) mundo.triggerShake(4f, 0.2f);
        }
    }

    /** Daño ambiental periódico (frío): no depende de la invulnerabilidad post-golpe. */
    public void recibirDanioAmbiental(int danio) {
        danio = aplicarModificadoresDanio(danio);
        if (danio > 0) super.alterarVida(-danio);
    }

    private int aplicarModificadoresDanio(int danio) {
        if (reduccionGuardia > 0f) danio = Math.max(1, Math.round(danio * (1f - reduccionGuardia)));
        for (int i = 0; i < modificadores.size; i++) danio = modificadores.get(i).onTakeDamage(this, danio);
        return danio;
    }

    // --- XP, combo y modificadores ---
    public int getNivel() { return nivel; }
    public int getExperiencia() { return experiencia; }
    public int getXpNecesaria() { return 50 + (nivel - 1) * 35; }
    public int getKills() { return kills; }
    public int getCombo() { return combo; }
    public float getProgresoCombo() { return MathUtils.clamp(timerCombo / VENTANA_COMBO, 0f, 1f); }
    public int getBonoComboPorcentaje() { return Math.min(combo, MAX_BONO_COMBO); }

    public void ganarExperiencia(int cantidad) {
        experiencia += cantidad;
        while (experiencia >= getXpNecesaria()) {
            experiencia -= getXpNecesaria();
            nivel++;
            mejorasPendientes++;
            AudioManager.getControler().playSound("levelup");
        }
    }

    public boolean tieneMejoraPendiente() { return mejorasPendientes > 0; }
    public void consumirMejoraPendiente() { if (mejorasPendientes > 0) mejorasPendientes--; }

    public void registrarKill(Enemigo enemigo) {
        kills++;
        combo++;
        timerCombo = VENTANA_COMBO;
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onKill(this, enemigo);
    }

    public void aplicarModificador(ModificadorRoguelike mod) {
        modificadores.add(mod);
        mod.onApply(this);
    }

    public Array<ModificadorRoguelike> getModificadores() { return modificadores; }

    public int contarModificador(String id) {
        int n = 0;
        for (int i = 0; i < modificadores.size; i++) if (modificadores.get(i).getId().equals(id)) n++;
        return n;
    }

    public float getRadioIman() { return radioIman; }
    public void aumentarRadioIman(float extra) { radioIman += extra; }
    public float getRadioCalorExtra() { return radioCalorExtra; }
    public void aumentarRadioCalor(float extra) { radioCalorExtra += extra; }
    public void setReduccionGuardia(float v) { reduccionGuardia = v; }
    public void setFocoLetal(boolean v) { focoLetal = v; }
    public void setDashDejaFuego(boolean v) { dashDejaFuego = v; }
    public void setGiroFuegoDesbloqueado(boolean v) { giroFuegoDesbloqueado = v; }
    public void setEstocadaDesbloqueada(boolean v) { estocadaDesbloqueada = v; }
    public boolean tieneGiroFuego() { return giroFuegoDesbloqueado; }
    public boolean tieneEstocada() { return estocadaDesbloqueada; }
    public boolean estaEstocada() { return timerEstocada > 0f; }
    public float getProgresoGiroFuego() {
        if (!giroFuegoDesbloqueado) return 0f;
        return 1f - MathUtils.clamp(timerCdGiro / Math.max(0.01f, cooldownGiro), 0f, 1f);
    }
    public float getProgresoEstocada() {
        if (!estocadaDesbloqueada) return 0f;
        return 1f - MathUtils.clamp(timerCdEstocada / Math.max(0.01f, cooldownEstocada), 0f, 1f);
    }
    public float getSegundosCdDash() { return Math.max(0f, timerCooldownDash); }
    public float getSegundosCdParry() { return Math.max(0f, timerCooldownParry); }
    public float getSegundosCdGiro() { return Math.max(0f, timerCdGiro); }
    public float getSegundosCdEstocada() { return Math.max(0f, timerCdEstocada); }

    public void mejorarGiro(float radioMul, float danioMul) {
        multRadioGiro *= radioMul;
        multDanioGiro *= danioMul;
    }
    public void mejorarEstocada(float danioMul, float alcanceExtra) {
        multDanioEstocada *= danioMul;
        extraAlcanceEstocada += alcanceExtra;
    }
    public void escalarCooldownGiro(float factor) { cooldownGiro = Math.max(0.8f, cooldownGiro * factor); }
    public void escalarCooldownEstocada(float factor) { cooldownEstocada = Math.max(0.8f, cooldownEstocada * factor); }
    public void reducirCooldownEstocada(float fraccion) {
        timerCdEstocada = Math.max(0f, timerCdEstocada - cooldownEstocada * fraccion);
    }
    public void setBonoUltimoEstocada(float v) { bonoUltimoEstocada = Math.max(bonoUltimoEstocada, v); }

    public void registrarOferta(Array<ModificadorRoguelike> cartas) {
        idsOfrecidosReciente.clear();
        for (int i = 0; i < cartas.size; i++) idsOfrecidosReciente.add(cartas.get(i).getId());
    }

    public boolean fueOfrecidaReciente(String id) {
        return idsOfrecidosReciente.contains(id, false);
    }

    public void notificarConsumo(ObjetoConsumible item) {
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onConsumeItem(this, item);
    }

    public void sumarBonoDanio(float fraccion) { bonoDanio += fraccion; }
    public void sumarDanioTemporal(int cantidad) { danioTemporal += cantidad; }
    public void escalarCooldownDash(float factor) { cooldownDash = Math.max(0.3f, cooldownDash * factor); }
    public void escalarCooldownAtaque(float factor) {
        if (habilidadPrincipal instanceof AtaqueBase ataque) ataque.escalarCooldown(factor);
    }
    public void setMultiplicadorVelocidad(float m) { multiplicadorVelocidad = m; }
    public void aplicarSlowTerreno(float factor) { slowTerreno = Math.min(slowTerreno, factor); }
    public void resetSlowTerreno() { slowTerreno = 1f; }
    public int getVelocidadBase() { return super.getVelocidad(); }

    @Override
    public int getDanio() {
        float extra = bonoDanio + getBonoComboPorcentaje() * 0.01f;
        if (focoLetal && combo >= 5) extra += 0.10f;
        return Math.round((super.getDanio() + danioTemporal) * (1f + extra));
    }

    @Override
    public int getVelocidad() { return Math.round(super.getVelocidad() * multiplicadorVelocidad * slowTerreno); }

    @Override
    public void atacar(Vector2 destino, IMundoJuego mundo) {
        boolean antes = estaAtacando();
        super.atacar(destino, mundo);
        if (!antes && estaAtacando()) {
            tempDirMovimiento.set(destino.x - getCentroX(), destino.y - getCentroY()).nor();
            float dx = tempDirMovimiento.x, dy = tempDirMovimiento.y;
            for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onAttack(this, dx, dy);
        }
    }

    @Override
    public boolean recibirAtaque(SerVivo atacante, int danio) {
        if (isMuerto()) return false;
        if (estaHaciendoParry()) {
            if (atacante instanceof Enemigo enemigo) {
                tempDestino.set(enemigo.getCentroX() - getCentroX(), enemigo.getY() - getY()).nor();
                enemigo.recibirEmpuje(tempDestino.x * 70f, tempDestino.y * 70f);
                enemigo.aturdir(1.0f);
            }
            confirmarParry();
            return false;
        }
        if (timerEstocada > 0f && atacante != null) {
            tempDestino.set(atacante.getCentroX() - getCentroX(), atacante.getY() - getY()).nor();
            float dot = facing.x * tempDestino.x + facing.y * tempDestino.y;
            if (dot < -0.2f) {
                if (timerIFramesHabilidad > 0f) return false;
                alterarVida(-danio);
                return true;
            }
            cancelarEstocada();
        }
        if (invulnerable || tieneIFramesDash() || timerGiroFuego > 0f) return false;
        alterarVida(-danio);
        return true;
    }

    public boolean estaHaciendoParry() { return timerParry > 0f; }
    public boolean estaHaciendoDash() { return timerDash > 0f; }
    public boolean tieneIFramesDash() { return timerIFramesDash > 0f; }

    /** Registra un parry exitoso: reduce el cooldown y dispara el feedback. */
    public void confirmarParry() {
        timerCooldownParry = cooldownParryAcierto;
        cooldownParryActual = cooldownParryAcierto;
        if (mundo != null) {
            mundo.triggerHitstop(0.05f);
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getCentroY(), RADIO_PARRY * 1.8f, 0.3f, Color.GOLD);
            if (!parryAcertado) {
                mundo.mostrarTexto("PARRY!", getCentroX(), getY() + getHeight() + 16f, TextoFlotante.Tipo.CRITICO);
            }
        }
        AudioManager.getControler().playSound("parry");
        parryAcertado = true;
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onParry(this);
    }

    /** 1 = listo, 0 = recién usado. */
    public float getProgresoDash() { return 1f - MathUtils.clamp(timerCooldownDash / cooldownDash, 0f, 1f); }
    public float getProgresoParry() { return 1f - MathUtils.clamp(timerCooldownParry / cooldownParryActual, 0f, 1f); }
    public Vector2 getDirDash() { return dirDash; }

    private void actualizarHabilidades(float delta, Camera cam) {
        if (timerCooldownDash > 0f) timerCooldownDash -= delta;
        if (timerIFramesDash > 0f) timerIFramesDash -= delta;
        if (timerIFramesHabilidad > 0f) timerIFramesHabilidad -= delta;
        if (timerParry > 0f) {
            timerParry -= delta;
            if (timerParry <= 0f && !parryAcertado && parryReduceCombo) combo = combo / 2;
        } else if (timerCooldownParry > 0f) timerCooldownParry -= delta;
        if (timerCdGiro > 0f) timerCdGiro -= delta;
        if (timerCdEstocada > 0f) timerCdEstocada -= delta;
        for (int i = 0; i < CANT_AFTERIMAGES; i++) if (aiVida[i] > 0f) aiVida[i] -= delta;

        inputMovimiento.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.W)) inputMovimiento.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) inputMovimiento.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) inputMovimiento.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) inputMovimiento.x += 1;
        inputMovimiento.nor();

        if ((Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT))
            && timerCooldownDash <= 0f && timerDash <= 0f && timerEstocada <= 0f) {
            iniciarDash(cam);
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT) && timerParry <= 0f && timerCooldownParry <= 0f) {
            timerParry = ventanaParry;
            parryAcertado = false;
            getVisual().reproducirAccion(EstadoAnimacion.PARRY, ventanaParry);
            timerCooldownParry = cooldownParryFallo;
            cooldownParryActual = cooldownParryFallo;
        }

        if (giroFuegoDesbloqueado && Gdx.input.isKeyJustPressed(Input.Keys.R)
            && timerCdGiro <= 0f && timerGiroFuego <= 0f && timerEstocada <= 0f) {
            iniciarGiroFuego(cam);
        }
        if (estocadaDesbloqueada && Gdx.input.isKeyJustPressed(Input.Keys.F)
            && timerCdEstocada <= 0f && timerEstocada <= 0f && timerGiroFuego <= 0f) {
            iniciarEstocada(cam);
        }
    }

    private void iniciarDash(Camera cam) {
        dirDash.set(inputMovimiento);
        if (dirDash.isZero()) {
            tempVecInput.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            cam.unproject(tempVecInput);
            dirDash.set(tempVecInput.x - getCentroX(), tempVecInput.y - getCentroY()).nor();
            if (dirDash.isZero()) dirDash.set(0, -1);
        }
        timerDash = DURACION_DASH;
        timerIFramesDash = DURACION_DASH + IFRAMES_EXTRA_DASH;
        timerCooldownDash = cooldownDash;
        timerAfterimage = 0f;
        facing.set(dirDash);
        AudioManager.getControler().playSound("dash");
        getVisual().reproducirAccion(EstadoAnimacion.DASH, DURACION_DASH);
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onDash(this, dirDash.x, dirDash.y);
        if (dashDejaFuego && mundo != null) {
            mundo.crearZonaFuego(getCentroX(), getY() + 6f, 16f, 2.2f, Math.max(1, Math.round(getDanio() * 0.18f)));
        }
    }

    private void avanzarDash(float delta) {
        timerAfterimage -= delta;
        if (timerAfterimage <= 0f) {
            timerAfterimage = DURACION_DASH / CANT_AFTERIMAGES;
            aiX[aiIndice] = getX();
            aiY[aiIndice] = getY();
            aiVida[aiIndice] = VIDA_AFTERIMAGE;
            aiFrame[aiIndice] = getVisual().getFrame();
            aiIndice = (aiIndice + 1) % CANT_AFTERIMAGES;
        }
        float paso = getVelocidad() * MULTIPLICADOR_DASH * Math.min(delta, timerDash);
        // Subpasos para no atravesar esquinas.
        int subpasos = Math.max(1, MathUtils.ceil(paso / 6f));
        for (int i = 0; i < subpasos; i++) {
            moverConColision(dirDash.x * paso / subpasos, dirDash.y * paso / subpasos);
        }
        timerDash -= delta;
    }

    private void apuntarDesdeMouse(Camera cam, Vector2 dest) {
        tempVecInput.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        cam.unproject(tempVecInput);
        dest.set(tempVecInput.x - getCentroX(), tempVecInput.y - getCentroY()).nor();
        if (dest.isZero()) dest.set(facing.isZero() ? 0f : facing.x, facing.isZero() ? -1f : facing.y);
        facing.set(dest);
    }

    private void iniciarGiroFuego(Camera cam) {
        apuntarDesdeMouse(cam, dirGiro);
        timerGiroFuego = 0.28f;
        timerCdGiro = cooldownGiro;
        timerIFramesDash = 0.28f;
        timerIFramesHabilidad = IFRAMES_CONTACTO_HABILIDAD;
        getVisual().reproducirAccion(EstadoAnimacion.DASH, 0.28f);
        AudioManager.getControler().playSound("giroFuego");
        if (mundo != null) {
            mundo.crearZonaFuego(getCentroX(), getY() + 6f, 22f, 2.4f, Math.max(1, Math.round(getDanio() * 0.22f)));
        }
    }

    private void iniciarEstocada(Camera cam) {
        apuntarDesdeMouse(cam, dirEstocada);
        timerEstocada = DURACION_ESTOCADA;
        timerCdEstocada = cooldownEstocada;
        timerIFramesHabilidad = IFRAMES_CONTACTO_HABILIDAD;
        hitsEstocada = 1;
        getVisual().reproducirAccion(EstadoAnimacion.ATTACK, DURACION_ESTOCADA);
        AudioManager.getControler().playSound("estocada");
        golpearEstocada();
    }

    private void cancelarEstocada() {
        timerEstocada = 0f;
        hitsEstocada = 0;
    }

    private void actualizarGiroYEstocada(float delta) {
        if (timerGiroFuego > 0f) {
            float paso = getVelocidad() * 4.2f * delta;
            moverConColision(dirGiro.x * paso, dirGiro.y * paso);
            timerGiroFuego -= delta;
            if (timerGiroFuego <= 0f && mundo != null) {
                ejecutarGiroFuego();
            }
        }
        if (timerEstocada > 0f) {
            timerEstocada -= delta;
            if (timerEstocada < 0f) timerEstocada = 0f;
        }
    }

    private void ejecutarGiroFuego() {
        int danio = Math.max(1, Math.round(getDanio() * 0.85f * multDanioGiro));
        float radio = 52f * multRadioGiro;
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, getCentroX(), getCentroY(), radio, 0.4f, COLOR_GIRO);
        mundo.crearZonaFuego(getCentroX() + dirGiro.x * 18f, getY() + 6f, 20f, 2.8f, Math.max(1, Math.round(getDanio() * 0.2f)));
        Array<Enemigo> enemigos = mundo.getEnemigos();
        for (int i = enemigos.size - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            if (Vector2.dst2(getCentroX(), getCentroY(), e.getCentroX(), e.getCentroY()) <= radio * radio) {
                e.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.DANIO);
                e.aplicarQuemadura(3, 1.6f);
            }
        }
        mundo.triggerShake(5f, 0.2f);
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onGiroFuego(this);
    }

    private float alcanceEstocada() { return ALCANCE_ESTOCADA + extraAlcanceEstocada; }

    private void golpearEstocada() {
        if (mundo == null) return;
        float alcance = alcanceEstocada();
        float mul = multDanioEstocada * (1f + bonoUltimoEstocada);
        int danio = Math.max(1, Math.round(getDanio() * 1.05f * mul));
        float px = getCentroX() + dirEstocada.x * 36f;
        float py = getCentroY() + dirEstocada.y * 36f;
        mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, px, py, 26f, 0.16f, Color.WHITE);
        Array<Enemigo> enemigos = mundo.getEnemigos();
        for (int i = enemigos.size - 1; i >= 0; i--) {
            Enemigo e = enemigos.get(i);
            float dx = e.getCentroX() - getCentroX();
            float dy = e.getCentroY() - getCentroY();
            float d2 = dx * dx + dy * dy;
            if (d2 > alcance * alcance) continue;
            float len = (float) Math.sqrt(Math.max(d2, 0.01f));
            float aline = (dx / len) * dirEstocada.x + (dy / len) * dirEstocada.y;
            if (aline < COS_CONO_ESTOCADA) continue;
            e.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.CRITICO);
            e.inmovilizar(0.55f);
            if (bonoUltimoEstocada > 0f) e.aturdir(0.6f);
            boolean mato = e.isMuerto() || e.getVida() <= 0;
            for (int m = 0; m < modificadores.size; m++) modificadores.get(m).onEstocadaHit(this, e, mato);
        }
        mundo.triggerShake(3.5f, 0.12f);
    }

    @Override public float getPuntoDebilY() { return getY() + 10f; }

    @Override
    public Rectangle getRectGolpe() {
        rectGolpe.set(getCentroX() - 8f, getY(), 16f, 20f);
        return rectGolpe;
    }

    private void activarInvulnerabilidad() {
        this.invulnerable = true;
        this.tiempoInvulnerable = duracionInvulnerabilidad;
    }

    @Override
    public void agregarAlMundo(IMundoJuego mundo) {
        super.agregarAlMundo(mundo);
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        if (invulnerable) {
            tiempoInvulnerable -= delta;
            if (tiempoInvulnerable <= 0) {
                invulnerable = false;
                tiempoInvulnerable = 0;
                getColor().a = 1f;
            }
        }

        if (getStage() == null) return;

        Camera cam = getStage().getCamera();
        actualizarHabilidades(delta, cam);
        actualizarGiroYEstocada(delta);
        gestionarCombate(cam);

        boolean interactuoConMundo = revisarRecoleccionObjetos();
        if (!interactuoConMundo) {
            gestionarInventario(cam);
        }

        moverse(delta, cam);
        revisarChoqueEnemigo(delta);

        if (combo > 0) {
            timerCombo -= delta;
            if (timerCombo <= 0f) combo = 0;
        }
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onUpdate(this, delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        for (int i = 0; i < CANT_AFTERIMAGES; i++) {
            if (aiVida[i] > 0f && aiFrame[i] != null) {
                batch.setColor(0.5f, 0.8f, 1f, 0.55f * (aiVida[i] / VIDA_AFTERIMAGE));
                batch.draw(aiFrame[i], aiX[i], aiY[i], getWidth(), getHeight());
            }
        }
        batch.setColor(Color.WHITE);

        boolean oculto = invulnerable && !estaHaciendoParry() && (tiempoInvulnerable % 0.15f) <= 0.07f;
        if (!oculto) super.draw(batch, parentAlpha);
        for (int i = 0; i < modificadores.size; i++) modificadores.get(i).onDraw(this, batch);

        if (timerGiroFuego > 0f) {
            float r = 40f + (0.28f - timerGiroFuego) * 80f;
            GraficosProcedurales.forma(batch, GraficosProcedurales.brillo(), getCentroX(), getCentroY(), r, 1f, 0.4f, 0.1f, 0.55f);
            GraficosProcedurales.forma(batch, GraficosProcedurales.anillo(), getCentroX(), getCentroY(), r * 0.7f, 1f, 0.55f, 0.15f, 0.8f);
            batch.setColor(Color.WHITE);
        }
        if (timerEstocada > 0f) {
            float t = 1f - timerEstocada / DURACION_ESTOCADA;
            float alcance = alcanceEstocada();
            float ang = dirEstocada.angleDeg();
            GraficosProcedurales.cono(batch, getCentroX(), getCentroY(), alcance, ang, 0.52f, 0.75f, 0.88f, 1f, 0.22f + 0.2f * t);
            GraficosProcedurales.cono(batch, getCentroX(), getCentroY(), alcance * (0.45f + 0.55f * t), ang, 0.38f, 0.95f, 0.97f, 1f, 0.45f);
            GraficosProcedurales.rectRotado(batch, getCentroX(), getCentroY(), alcance * (0.5f + 0.5f * t), 5f, ang, 0.95f, 0.97f, 1f, 0.7f);
            batch.setColor(Color.WHITE);
        }
        if (estaHaciendoParry()) {
            float t = timerParry / Math.max(0.01f, ventanaParry);
            float r = RADIO_PARRY * (1.15f - 0.15f * t);
            GraficosProcedurales.forma(batch, GraficosProcedurales.brillo(), getCentroX(), getCentroY(), r * 1.4f, 1f, 0.85f, 0.3f, 0.5f);
            GraficosProcedurales.forma(batch, GraficosProcedurales.circulo(), getCentroX(), getCentroY(), r, 1f, 0.9f, 0.5f, 0.2f);
            GraficosProcedurales.forma(batch, GraficosProcedurales.anillo(), getCentroX(), getCentroY(), r, 1f, 0.9f, 0.4f, 0.5f + 0.5f * t);
            batch.setColor(Color.WHITE);
        }
    }

    public void setSintiendoCalor(boolean calor) { this.sintiendoCalor = calor; }
    public boolean isSintiendoCalor() { return sintiendoCalor; }

    private void gestionarCombate(Camera cam) {
        if (timerEstocada > 0f || timerGiroFuego > 0f) return;
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            tempVecInput.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            cam.unproject(tempVecInput);
            tempDestino.set(tempVecInput.x, tempVecInput.y);

            if (mundo != null) {
                atacar(tempDestino, mundo);
            }
        }
    }

    private void gestionarInventario(Camera cam) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) slotSeleccionado = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) slotSeleccionado = 1;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) slotSeleccionado = 2;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) slotSeleccionado = 3;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) slotSeleccionado = 4;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) slotSeleccionado = 5;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) slotSeleccionado = 6;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8)) slotSeleccionado = 7;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_9)) slotSeleccionado = 8;
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) usarObjetoSeleccionado();
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) tirarObjetoSeleccionado(cam);
    }

    private void tirarObjetoSeleccionado(Camera cam) {
        if (slotSeleccionado < inventario.size) {
            Objeto objeto = inventario.get(slotSeleccionado);
            tempVecInput.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            cam.unproject(tempVecInput);
            tempDestino.set(tempVecInput.x - getCentroX(), tempVecInput.y - getCentroY()).nor().scl(50f).add(getCentroX(), getCentroY());

            if (esPosicionValidaParaDrop(tempDestino.x, tempDestino.y, objeto.getWidth(), objeto.getHeight())) {
                objeto.setPosition(tempDestino.x, tempDestino.y);
            } else {
                objeto.setPosition(getX(), getY());
            }

            objeto.reiniciarTiempoVida();
            objeto.agregarAlMundo(mundo);
            mundo.getObjetos().add(objeto);
            inventario.removeIndex(slotSeleccionado);
        }
    }

    private boolean esPosicionValidaParaDrop(float x, float y, float w, float h) {
        rectDrop.set(x, y, w, h);
        return !mundo.colisionaConSolido(rectDrop);
    }

    private void usarObjetoSeleccionado() {
        if (slotSeleccionado < inventario.size) {
            Objeto objeto = inventario.get(slotSeleccionado);
            if (objeto instanceof ObjetoConsumible) {
                ((ObjetoConsumible) objeto).consumir(this);
                inventario.removeIndex(slotSeleccionado);
            }
        }
    }

    private void moverse(float delta, Camera cam) {
        verificarDesatasco();

        float oldX = getX();
        float oldY = getY();

        if (timerEstocada > 0f) {
            // comprometido en la estocada: no se mueve
        } else if (timerGiroFuego > 0f) {
            // el desplazamiento lo hace actualizarGiroYEstocada
        } else if (timerDash > 0f) {
            avanzarDash(delta);
        } else if (!inputMovimiento.isZero()) {
            tempDirMovimiento.set(inputMovimiento).scl(getVelocidad() * delta);
            moverConColision(tempDirMovimiento.x, tempDirMovimiento.y);
            facing.set(inputMovimiento);
        }
        actualizarAnimacion(oldX, oldY);
    }
    private void verificarDesatasco() {
        if (mundo != null && colisionaConMundo()) {
            float oldX = getX();
            float oldY = getY();
            for (int i = 0; i < OFFSETS_X.length; i++) {
                setPosition(oldX + OFFSETS_X[i], oldY + OFFSETS_Y[i]);
                if (!colisionaConMundo()) return;
            }
            setPosition(oldX, oldY);
        }
    }
    @Override public void setPosition(float x, float y) { super.setPosition(x, y); }
    @Override public void moveBy(float x, float y) { super.moveBy(x, y); }

    // --- CAMBIO CLAVE: HITBOX REDUCIDA ---
    @Override public Rectangle getRectColision() {
        // Hacemos la hitbox más pequeña (14x12) para que solo ocupe los pies
        float anchoHitbox = 14f;
        float altoHitbox = 12f;

        // Centramos la hitbox horizontalmente respecto al sprite
        float offsetX = (getWidth() - anchoHitbox) / 2f;

        // La Y se queda en 0 (pies)
        float x = getX() + offsetX;
        float y = getY();

        if (hitbox != null) {
            hitbox.set(x, y, anchoHitbox, altoHitbox);
        }
        return hitbox;
    }

    public void adquirirObjeto(Objeto objeto) {
        inventario.add(objeto);
        objeto.adquirir();
        AudioManager.getControler().playSound("agarrar");
    }

    private boolean revisarRecoleccionObjetos() {
        if (mundo == null) return false;
        Array<Objeto> objetosMundo = mundo.getObjetos();
        boolean accionRealizada = false;
        for (int i = objetosMundo.size - 1; i >= 0; i--) {
            Objeto objeto = objetosMundo.get(i);
            if (objeto instanceof Hoguera) continue;
            if ((objeto instanceof Cama || inventario.size < 9) && getRectColision().overlaps(objeto.getRectColision())) {
                if (objeto instanceof Cama) {
                    if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                        GestorTiempo tiempo = mundo.getGestorTiempo();
                        if (tiempo.esDeNoche()) { } else {
                            tiempo.hacerDeNoche();
                            for (int m = 0; m < modificadores.size; m++) modificadores.get(m).onSleep(this);
                            accionRealizada = true;
                        }
                    }
                    continue;
                }
                adquirirObjeto(objeto);
                objetosMundo.removeIndex(i);
            }
        }
        return accionRealizada;
    }

    private void revisarChoqueEnemigo(float delta) {
        tiempoUltimoDañoContacto += delta;
        if (invulnerable || tieneIFramesDash() || timerIFramesHabilidad > 0f) return;

        if (mundo == null) return;
        Array<Enemigo> enemigos = mundo.getEnemigos();
        for (int i = 0; i < enemigos.size; i++) {
            Enemigo enemigo = enemigos.get(i);
            if (enemigo.getVida() <= 0 || enemigo.estaAturdido()) continue;
            if (enemigo.getRectColision().overlaps(getRectColision())) {
                if (estaHaciendoParry() || tiempoUltimoDañoContacto >= COOLDOWN_DANO_CONTACTO) {
                    recibirAtaque(enemigo, enemigo.getDanio());
                    tiempoUltimoDañoContacto = 0f;
                    AudioManager.getControler().playSound("dañoRecibido");
                }
            }
        }
    }

    public Array<Objeto> getInventario() { return inventario; }
    public int getSlotSeleccionado() { return slotSeleccionado; }

    /** Rueda del mouse: recorre los 9 slots y vuelve al inicio. */
    public void rotarSlot(int delta) {
        if (delta == 0) return;
        slotSeleccionado = Math.floorMod(slotSeleccionado + delta, SLOTS_INVENTARIO);
    }
}
