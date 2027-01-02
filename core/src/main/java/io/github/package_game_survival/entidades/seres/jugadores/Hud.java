package io.github.package_game_survival.entidades.seres.jugadores;

import io.github.package_game_survival.entidades.seres.enemigos.JefeBeta;
import java.util.function.Consumer;
import io.github.package_game_survival.roguelike.ModificadorRoguelike;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import io.github.package_game_survival.managers.GraficosProcedurales;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.package_game_survival.entidades.objetos.Objeto;
import io.github.package_game_survival.habilidades.AtaqueAranazo;
import io.github.package_game_survival.interfaces.IAtaque;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GestorTiempo;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.pantallas.MyGame;
import io.github.package_game_survival.standards.LabelStandard;
import io.github.package_game_survival.standards.TextButtonStandard;

public class Hud implements Disposable {

    public Stage stage;
    private Viewport viewport;
    private Jugador jugador;
    private GestorTiempo gestorTiempo;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;

    private LabelStandard labelAviso;
    private Image iconoFuego;

    private static final float ANCHO_UI = MyGame.ANCHO_PANTALLA;
    private static final float ALTO_UI = MyGame.ALTO_PANTALLA;
    private static final float ICONO_TAM = 52f;
    private static final float ICONO_GAP = 10f;
    private static final float SLOT_TAM = 40f;
    private static final float SLOT_PAD = 5f;
    private static final float INV_Y = 16f;
    private static final float ICONO_Y = 128f;
    private static final float ICONO_X0 = 20f;
    private static final float STAT_ICONO = 22f;

    private final TextureRegion iconoDash;
    private final TextureRegion iconoParry;
    private final TextureRegion iconoGiro;
    private final TextureRegion iconoEstocada;
    private final TextureRegion iconoHp;
    private final TextureRegion iconoXp;
    private final TextureRegion iconoDmg;
    private final TextureRegion iconoSpd;
    private final TextureRegion iconoRng;
    private final TextureRegion iconoArea;
    private final TextureRegion iconoCd;
    private final TextureRegion iconoCombo;

    public Hud(SpriteBatch batch, Jugador jugador, GestorTiempo gestorTiempo) {
        this.jugador = jugador;
        this.gestorTiempo = gestorTiempo;
        this.batch = batch;
        this.shapeRenderer = new ShapeRenderer();

        viewport = new FitViewport(ANCHO_UI, ALTO_UI);
        stage = new Stage(viewport, batch);

        if (gestorTiempo != null) {
            inicializarComponentes();
        }

        iconoDash = Assets.getRegionOpcional(PathManager.ICONO_DASH);
        iconoParry = Assets.getRegionOpcional(PathManager.ICONO_PARRY);
        iconoGiro = Assets.getRegionOpcional(PathManager.ICONO_GIRO_FUEGO);
        iconoEstocada = Assets.getRegionOpcional(PathManager.ICONO_ESTOCADA);
        iconoHp = Assets.getRegionOpcional(PathManager.ICONO_HP);
        iconoXp = Assets.getRegionOpcional(PathManager.ICONO_XP);
        iconoDmg = Assets.getRegionOpcional(PathManager.ICONO_DMG);
        iconoSpd = Assets.getRegionOpcional(PathManager.ICONO_SPD);
        iconoRng = Assets.getRegionOpcional(PathManager.ICONO_RNG);
        iconoArea = Assets.getRegionOpcional(PathManager.ICONO_AREA);
        iconoCd = Assets.getRegionOpcional(PathManager.ICONO_CD);
        iconoCombo = Assets.getRegionOpcional(PathManager.ICONO_COMBO);

        fuenteHud = new LabelStandard("").getStyle().font;
        escalaBaseHud = fuenteHud.getData().scaleX;
        stage.addActor(new Actor() {
            @Override public void draw(Batch b, float parentAlpha) { dibujarIndicadores(b); }
        });
        inicializarAlertas();
    }

    private BitmapFont fuenteHud;
    private float escalaBaseHud;

    private void texto(Batch b, CharSequence s, float x, float y, float ancho, int align, float escala, Color c) {
        fuenteHud.getData().setScale(escala);
        fuenteHud.setColor(0f, 0f, 0f, 0.75f);
        fuenteHud.draw(b, s, x + 1.5f, y - 1.5f, ancho, align, false);
        fuenteHud.setColor(c);
        fuenteHud.draw(b, s, x, y, ancho, align, false);
        fuenteHud.getData().setScale(escalaBaseHud);
        fuenteHud.setColor(Color.WHITE);
    }

    private void barra(Batch b, float x, float y, float w, float h, float progreso, float r, float g, float bl) {
        GraficosProcedurales.rect(b, x - 2, y - 2, w + 4, h + 4, 0f, 0f, 0f, 0.7f);
        GraficosProcedurales.rect(b, x, y, w, h, 0.15f, 0.15f, 0.2f, 0.9f);
        GraficosProcedurales.rect(b, x, y, w * progreso, h, r, g, bl, 1f);
    }

    private float xIcono(int i) { return ICONO_X0 + i * (ICONO_TAM + ICONO_GAP); }

    private final StringBuilder sb = new StringBuilder(32);
    private Table modalCartas;
    private final Array<ModificadorRoguelike> cartasOfrecidas = new Array<>();
    private Consumer<ModificadorRoguelike> alElegirCarta;
    private float bloqueoSeleccion;

    /** Muestra el modal de elección. La selección se bloquea un instante para evitar clicks accidentales. */
    public void mostrarSeleccionCartas(Array<ModificadorRoguelike> cartas, Consumer<ModificadorRoguelike> callback) {
        ocultarSeleccionCartas();
        cartasOfrecidas.addAll(cartas);
        alElegirCarta = callback;
        bloqueoSeleccion = 0.35f;

        modalCartas = new Table();
        modalCartas.setFillParent(true);
        modalCartas.setTouchable(Touchable.enabled);
        modalCartas.setBackground(GraficosProcedurales.fondo(0.02f, 0.02f, 0.08f, 0.75f));

        modalCartas.add(new LabelStandard("SUBISTE DE NIVEL!", Color.GOLD, 1.2f)).colspan(cartas.size).padBottom(8).row();
        modalCartas.add(new LabelStandard("Elegi una mejora (click o teclas 1, 2, 3)", Color.WHITE, 0.6f))
            .colspan(cartas.size).padBottom(30).row();

        for (int i = 0; i < cartas.size; i++) {
            modalCartas.add(crearCarta(cartas.get(i), i)).size(300, 340).pad(18);
        }
        stage.addActor(modalCartas);
    }

    private Table crearCarta(ModificadorRoguelike carta, int indice) {
        Color c = carta.getRareza().color;
        Table borde = new Table();
        borde.setBackground(GraficosProcedurales.fondo(c.r, c.g, c.b, 1f));
        borde.pad(4);
        borde.setTouchable(Touchable.enabled);

        Table interior = new Table();
        var normal = GraficosProcedurales.fondo(0.08f, 0.08f, 0.14f, 1f);
        var hover = GraficosProcedurales.fondo(0.16f, 0.16f, 0.26f, 1f);
        interior.setBackground(normal);
        interior.pad(20);
        interior.top();

        interior.add(new LabelStandard(carta.getRareza().nombre, c, 0.5f)).padBottom(16).row();
        LabelStandard titulo = new LabelStandard(carta.getNombre(), Color.WHITE, 0.8f);
        titulo.setWrap(true);
        titulo.setAlignment(Align.center);
        interior.add(titulo).width(250).padBottom(24).row();
        LabelStandard desc = new LabelStandard(carta.getDescripcion(), Color.LIGHT_GRAY, 0.55f);
        desc.setWrap(true);
        desc.setAlignment(Align.center);
        interior.add(desc).width(250).expandY().top().row();
        interior.add(new LabelStandard("[" + (indice + 1) + "]", c, 0.7f));

        borde.add(interior).grow();
        borde.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { elegirCarta(indice); }
            @Override public void enter(InputEvent e, float x, float y, int p, Actor from) { interior.setBackground(hover); }
            @Override public void exit(InputEvent e, float x, float y, int p, Actor to) { interior.setBackground(normal); }
        });
        return borde;
    }

    private void elegirCarta(int indice) {
        if (modalCartas == null || bloqueoSeleccion > 0f || indice >= cartasOfrecidas.size) return;
        ModificadorRoguelike elegida = cartasOfrecidas.get(indice);
        Consumer<ModificadorRoguelike> cb = alElegirCarta;
        ocultarSeleccionCartas();
        if (cb != null) cb.accept(elegida);
    }

    /** Panel de fin de partida sobre el HUD (viewport independiente de la cámara del mundo). */
    public void mostrarResumenRun(String titulo, boolean victoria, int dias, int kills, int nivel, int fragmentos,
                                  Runnable reintentar, Runnable menu) {
        ocultarSeleccionCartas();
        Color acento = victoria ? Color.GOLD : Color.SCARLET;

        Table velo = new Table();
        velo.setFillParent(true);
        velo.setTouchable(Touchable.enabled);
        velo.setBackground(GraficosProcedurales.fondo(0f, 0f, 0.05f, 0.78f));

        Table borde = new Table();
        borde.setBackground(GraficosProcedurales.fondo(acento.r, acento.g, acento.b, 1f));
        borde.pad(3);
        Table panel = new Table();
        panel.setBackground(GraficosProcedurales.fondo(0.07f, 0.07f, 0.12f, 1f));
        panel.pad(36, 60, 30, 60);
        borde.add(panel);

        panel.add(new LabelStandard(titulo, acento, 2f)).colspan(2).padBottom(24).row();
        filaResumen(panel, "Resultado", victoria ? "Victoria" : "Derrota", Color.WHITE);
        filaResumen(panel, "Dias sobrevividos", String.valueOf(dias), Color.WHITE);
        filaResumen(panel, "Kills", String.valueOf(kills), Color.WHITE);
        filaResumen(panel, "Nivel", String.valueOf(nivel), Color.WHITE);
        filaResumen(panel, "Fragmentos ganados", "+" + fragmentos, Color.SKY);

        Table botones = new Table();
        TextButtonStandard btnReintentar = new TextButtonStandard("Reintentar");
        btnReintentar.setEscalaFuente(0.75f);
        btnReintentar.setClickListener(reintentar);
        TextButtonStandard btnMenu = new TextButtonStandard("Volver al Menu");
        btnMenu.setEscalaFuente(0.75f);
        btnMenu.setClickListener(menu);
        botones.add(btnReintentar).pad(16).height(50);
        botones.add(btnMenu).pad(16).height(50);
        panel.add(botones).colspan(2).padTop(24);

        velo.add(borde);
        stage.addActor(velo);
        velo.toFront();
    }

    private void filaResumen(Table panel, String nombre, String valor, Color color) {
        panel.add(new LabelStandard(nombre, Color.LIGHT_GRAY, 0.7f)).align(Align.left).padRight(60).padBottom(8);
        panel.add(new LabelStandard(valor, color, 0.7f)).align(Align.right).padBottom(8).row();
    }

    public void ocultarSeleccionCartas() {
        if (modalCartas != null) modalCartas.remove();
        modalCartas = null;
        alElegirCarta = null;
        cartasOfrecidas.clear();
    }

    private JefeBeta jefe;
    private float vidaJefeMostrada = 1f;

    public void setJefe(JefeBeta jefe) {
        this.jefe = jefe;
        labelAviso.setY(ALTO_UI - 110);
    }

    private void dibujarIndicadores(Batch b) {
        if (jefe != null && !jefe.isMuerto()) {
            float w = 560, x = (ANCHO_UI - w) / 2f, y = ALTO_UI - 70;
            float p = jefe.getVida() / (float) jefe.getVidaMaxima();
            vidaJefeMostrada += (p - vidaJefeMostrada) * Math.min(1f, 4f * Gdx.graphics.getDeltaTime());
            texto(b, jefe.tituloHud(), x, y + 52, w, Align.center, 0.7f, jefe.isFase2() ? Color.VIOLET : JefeBeta.COLOR_HIELO);
            barra(b, x, y, w, 16, vidaJefeMostrada, 0.95f, 0.95f, 1f);
            if (jefe.isFase2()) GraficosProcedurales.rect(b, x, y, w * p, 16, 0.7f, 0.4f, 1f, 1f);
            else GraficosProcedurales.rect(b, x, y, w * p, 16, 0.35f, 0.75f, 1f, 1f);
            GraficosProcedurales.rect(b, x + w / 2f - 1, y, 2, 16, 0f, 0f, 0f, 0.8f);
        }
        float x = 20f;
        float hpY = 100f;
        float barraW = 168f;
        dibujarIconoStat(b, iconoHp, x, hpY - 4);
        float hp = jugador.getVida() / (float) Math.max(1, jugador.getVidaMaxima());
        barra(b, x + STAT_ICONO + 6, hpY, barraW, 12, hp, 0.82f, 0.18f, 0.22f);
        GraficosProcedurales.rect(b, x + STAT_ICONO + 6, hpY, barraW * hp, 12, 0.22f, 0.78f, 0.38f, 1f);
        sb.setLength(0);
        sb.append(jugador.getVida()).append('/').append(jugador.getVidaMaxima());
        texto(b, sb, x + STAT_ICONO + 6, hpY + 26, barraW, Align.left, 0.42f, Color.WHITE);

        float xpY = 72f;
        dibujarIconoStat(b, iconoXp, x, xpY - 4);
        barra(b, x + STAT_ICONO + 6, xpY, barraW, 8, jugador.getExperiencia() / (float) jugador.getXpNecesaria(), 0.4f, 0.85f, 1f);
        sb.setLength(0);
        sb.append(jugador.getNivel()).append("  ")
            .append(jugador.getExperiencia()).append('/').append(jugador.getXpNecesaria());
        texto(b, sb, x + STAT_ICONO + 6, xpY + 22, barraW, Align.left, 0.38f, Color.WHITE);

        float filaY = 42f;
        float cursor = x;
        cursor = statNumero(b, iconoDmg, String.valueOf(jugador.getDanio()), cursor, filaY);
        cursor = statNumero(b, iconoSpd, String.valueOf(jugador.getVelocidad()), cursor, filaY);
        IAtaque hab = jugador.getHabilidadPrincipal();
        if (hab instanceof AtaqueAranazo ara) {
            cursor = statNumero(b, iconoRng, String.valueOf((int) ara.getRango()), cursor, filaY);
            cursor = statNumero(b, iconoArea, String.valueOf((int) ara.getAncho()), cursor, filaY);
        }
        if (hab != null) {
            sb.setLength(0);
            sb.append(String.format(java.util.Locale.US, "%.2f", hab instanceof io.github.package_game_survival.habilidades.AtaqueBase atk
                ? atk.getCooldownMaximo() : 0f));
            statNumero(b, iconoCd, sb.toString(), cursor, filaY);
        }

        if (jugador.getCombo() > 0) {
            float cx = 20f, cy = 198f;
            dibujarIconoStat(b, iconoCombo, cx, cy);
            sb.setLength(0);
            sb.append('x').append(jugador.getCombo()).append("  +")
                .append(jugador.getBonoComboPorcentaje()).append('%');
            texto(b, sb, cx + STAT_ICONO + 6, cy + 20, 160, Align.left, 0.5f, Color.GOLD);
            barra(b, cx + STAT_ICONO + 6, cy + 2, 120, 5, jugador.getProgresoCombo(), 1f, 0.8f, 0.25f);
        }
        b.setColor(Color.WHITE);
    }

    private void dibujarIconoStat(Batch b, TextureRegion icono, float x, float y) {
        if (icono == null) return;
        b.setColor(Color.WHITE);
        b.draw(icono, x, y, STAT_ICONO, STAT_ICONO);
    }

    private float statNumero(Batch b, TextureRegion icono, String valor, float x, float y) {
        dibujarIconoStat(b, icono, x, y);
        texto(b, valor, x + STAT_ICONO + 4, y + 18, 46, Align.left, 0.42f, Color.WHITE);
        return x + STAT_ICONO + 50;
    }

    public void setGestorTiempo(GestorTiempo gt) {
        this.gestorTiempo = gt;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        gestorTiempo.agregarAlStage(this.stage);
    }

    private void inicializarAlertas() {
        labelAviso = new LabelStandard("", Color.RED, 1.0f);
        labelAviso.setCentrado();
        labelAviso.setPosition(ANCHO_UI / 2f, ALTO_UI - 40);
        labelAviso.setVisible(false);
        stage.addActor(labelAviso);

        Texture texFuego = Assets.get(PathManager.HOGUERA_TEXTURE, Texture.class);
        iconoFuego = new Image(texFuego);
        iconoFuego.setSize(32, 32);
        iconoFuego.setPosition(ANCHO_UI - 52, 590);
        iconoFuego.setVisible(false);
        stage.addActor(iconoFuego);
    }

    public void mostrarAvisoDesastre(String texto) {
        labelAviso.setText(texto);
        labelAviso.setVisible(true);
        labelAviso.clearActions();

        labelAviso.addAction(Actions.sequence(
            Actions.alpha(0),
            Actions.fadeIn(0.5f),
            Actions.delay(2.5f),
            Actions.fadeOut(0.5f),
            Actions.visible(false)
        ));
    }

    public void update(float delta) {
        iconoFuego.setVisible(jugador.isSintiendoCalor());

        if (hayModal()) {
            bloqueoSeleccion -= delta;
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) elegirCarta(0);
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) elegirCarta(1);
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) elegirCarta(2);
        }
        stage.act(delta);
    }

    public void draw() {
        stage.draw();
        if (!hayModal()) {
            dibujarRelojesHabilidad();
            dibujarInventario();
        }
    }

    private void dibujarRelojesHabilidad() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        pintarBaseIcono(0, true, 0.35f, 0.7f, 1f);
        pintarBaseIcono(1, true, 1f, 0.78f, 0.22f);
        pintarBaseIcono(2, jugador.tieneGiroFuego(), 1f, 0.45f, 0.12f);
        pintarBaseIcono(3, jugador.tieneEstocada(), 0.75f, 0.85f, 1f);
        if (iconoDash == null) pintarSimbolo(0, true);
        if (iconoParry == null) pintarSimbolo(1, true);
        if (iconoGiro == null) pintarSimbolo(2, jugador.tieneGiroFuego());
        if (iconoEstocada == null) pintarSimbolo(3, jugador.tieneEstocada());
        pintarReloj(0, jugador.getProgresoDash(), true);
        pintarReloj(1, jugador.getProgresoParry(), true);
        pintarReloj(2, jugador.getProgresoGiroFuego(), jugador.tieneGiroFuego());
        pintarReloj(3, jugador.getProgresoEstocada(), jugador.tieneEstocada());
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        pintarBorde(0, jugador.getProgresoDash() >= 1f, true, 0.45f, 0.85f, 1f);
        pintarBorde(1, jugador.getProgresoParry() >= 1f, true, 1f, 0.85f, 0.3f);
        pintarBorde(2, jugador.getProgresoGiroFuego() >= 1f, jugador.tieneGiroFuego(), 1f, 0.5f, 0.15f);
        pintarBorde(3, jugador.getProgresoEstocada() >= 1f, jugador.tieneEstocada(), 0.8f, 0.9f, 1f);
        shapeRenderer.end();

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        dibujarTexturaIcono(iconoDash, 0, true);
        dibujarTexturaIcono(iconoParry, 1, true);
        dibujarTexturaIcono(iconoGiro, 2, jugador.tieneGiroFuego());
        dibujarTexturaIcono(iconoEstocada, 3, jugador.tieneEstocada());
        texto(batch, "DASH", xIcono(0), ICONO_Y + ICONO_TAM + 18, ICONO_TAM, Align.center, 0.38f, Color.WHITE);
        texto(batch, "PARRY", xIcono(1), ICONO_Y + ICONO_TAM + 18, ICONO_TAM, Align.center, 0.38f, Color.WHITE);
        texto(batch, jugador.tieneGiroFuego() ? "R" : "R?", xIcono(2), ICONO_Y + ICONO_TAM + 18, ICONO_TAM, Align.center, 0.38f,
            jugador.tieneGiroFuego() ? Color.WHITE : Color.GRAY);
        texto(batch, jugador.tieneEstocada() ? "F" : "F?", xIcono(3), ICONO_Y + ICONO_TAM + 18, ICONO_TAM, Align.center, 0.38f,
            jugador.tieneEstocada() ? Color.WHITE : Color.GRAY);
        pintarNumeroCd(0, jugador.getProgresoDash(), jugador.getSegundosCdDash(), true);
        pintarNumeroCd(1, jugador.getProgresoParry(), jugador.getSegundosCdParry(), true);
        pintarNumeroCd(2, jugador.getProgresoGiroFuego(), jugador.getSegundosCdGiro(), jugador.tieneGiroFuego());
        pintarNumeroCd(3, jugador.getProgresoEstocada(), jugador.getSegundosCdEstocada(), jugador.tieneEstocada());
        batch.setColor(Color.WHITE);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void pintarBaseIcono(int i, boolean desbloqueado, float r, float g, float bl) {
        float x = xIcono(i), y = ICONO_Y;
        shapeRenderer.setColor(0.04f, 0.04f, 0.07f, 0.92f);
        shapeRenderer.rect(x, y, ICONO_TAM, ICONO_TAM);
        if (!desbloqueado) {
            shapeRenderer.setColor(0.12f, 0.12f, 0.14f, 0.95f);
            shapeRenderer.rect(x + 3, y + 3, ICONO_TAM - 6, ICONO_TAM - 6);
            return;
        }
        shapeRenderer.setColor(r * 0.25f, g * 0.25f, bl * 0.25f, 1f);
        shapeRenderer.rect(x + 3, y + 3, ICONO_TAM - 6, ICONO_TAM - 6);
    }

    private void pintarSimbolo(int tipo, boolean desbloqueado) {
        float cx = xIcono(tipo) + ICONO_TAM / 2f;
        float cy = ICONO_Y + ICONO_TAM / 2f;
        float k = desbloqueado ? 1f : 0.3f;
        switch (tipo) {
            case 0 -> {
                shapeRenderer.setColor(0.45f * k, 0.85f * k, 1f * k, 1f);
                shapeRenderer.triangle(cx - 12, cy - 12, cx - 12, cy + 12, cx + 14, cy);
            }
            case 1 -> {
                shapeRenderer.setColor(1f * k, 0.82f * k, 0.28f * k, 1f);
                shapeRenderer.circle(cx, cy + 3, 12);
                shapeRenderer.triangle(cx - 12, cy + 3, cx + 12, cy + 3, cx, cy - 14);
            }
            case 2 -> {
                shapeRenderer.setColor(1f * k, 0.4f * k, 0.1f * k, 1f);
                shapeRenderer.circle(cx, cy, 13);
                shapeRenderer.setColor(1f * k, 0.75f * k, 0.2f * k, 1f);
                shapeRenderer.circle(cx, cy + 4, 6);
            }
            default -> {
                shapeRenderer.setColor(0.85f * k, 0.9f * k, 1f * k, 1f);
                shapeRenderer.rect(cx - 3, cy - 14, 6, 22);
                shapeRenderer.triangle(cx - 8, cy + 8, cx + 8, cy + 8, cx, cy + 16);
            }
        }
    }

    private void pintarReloj(int i, float progreso, boolean desbloqueado) {
        if (!desbloqueado) return;
        float restante = 1f - MathUtils.clamp(progreso, 0f, 1f);
        if (restante <= 0.01f) return;
        float cx = xIcono(i) + ICONO_TAM / 2f;
        float cy = ICONO_Y + ICONO_TAM / 2f;
        float radio = ICONO_TAM * 0.48f;
        shapeRenderer.setColor(0f, 0f, 0f, 0.68f);
        if (restante >= 0.995f) shapeRenderer.circle(cx, cy, radio);
        else shapeRenderer.arc(cx, cy, radio, 90f, -restante * 360f, 28);
    }

    private void pintarBorde(int i, boolean listo, boolean desbloqueado, float r, float g, float bl) {
        float x = xIcono(i), y = ICONO_Y;
        if (!desbloqueado) shapeRenderer.setColor(0.3f, 0.3f, 0.32f, 1f);
        else if (listo) shapeRenderer.setColor(r, g, bl, 1f);
        else shapeRenderer.setColor(0.45f, 0.45f, 0.5f, 1f);
        shapeRenderer.rect(x, y, ICONO_TAM, ICONO_TAM);
    }

    private void dibujarTexturaIcono(TextureRegion region, int i, boolean desbloqueado) {
        if (region == null) return;
        float x = xIcono(i) + 4f, y = ICONO_Y + 4f, t = ICONO_TAM - 8f;
        if (!desbloqueado) batch.setColor(0.3f, 0.3f, 0.32f, 0.7f);
        else batch.setColor(Color.WHITE);
        batch.draw(region, x, y, t, t);
        batch.setColor(Color.WHITE);
    }

    private void pintarNumeroCd(int i, float progreso, float segundos, boolean desbloqueado) {
        if (!desbloqueado || progreso >= 0.995f) return;
        sb.setLength(0);
        if (segundos >= 1f) sb.append((int) Math.ceil(segundos));
        else {
            int d = Math.max(1, Math.round(segundos * 10f));
            sb.append("0.").append(d);
        }
        texto(batch, sb, xIcono(i), ICONO_Y + ICONO_TAM * 0.62f, ICONO_TAM, Align.center, 0.62f, Color.WHITE);
    }

    private void dibujarInventario() {
        float startX = (ANCHO_UI / 2f) - ((Jugador.SLOTS_INVENTARIO * (SLOT_TAM + SLOT_PAD)) / 2f);
        int sel = jugador.getSlotSeleccionado();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < Jugador.SLOTS_INVENTARIO; i++) {
            float x = startX + i * (SLOT_TAM + SLOT_PAD);
            shapeRenderer.setColor(0.05f, 0.05f, 0.08f, 0.82f);
            shapeRenderer.rect(x, INV_Y, SLOT_TAM, SLOT_TAM);
            shapeRenderer.setColor(0.14f, 0.14f, 0.18f, 0.9f);
            shapeRenderer.rect(x + 2, INV_Y + 2, SLOT_TAM - 4, SLOT_TAM - 4);
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (int i = 0; i < Jugador.SLOTS_INVENTARIO; i++) {
            float x = startX + i * (SLOT_TAM + SLOT_PAD);
            if (i == sel) shapeRenderer.setColor(1f, 0.9f, 0.25f, 1f);
            else shapeRenderer.setColor(0.72f, 0.74f, 0.8f, 0.95f);
            shapeRenderer.rect(x, INV_Y, SLOT_TAM, SLOT_TAM);
            if (i == sel) shapeRenderer.rect(x - 2, INV_Y - 2, SLOT_TAM + 4, SLOT_TAM + 4);
        }
        shapeRenderer.end();

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        for (int i = 0; i < Jugador.SLOTS_INVENTARIO; i++) {
            float x = startX + i * (SLOT_TAM + SLOT_PAD);
            if (i < jugador.getInventario().size) {
                Objeto obj = jugador.getInventario().get(i);
                TextureRegion region = obj.getRegionVisual();
                if (region != null) {
                    Color c = obj.getColorVisual();
                    batch.setColor(c.r, c.g, c.b, 1);
                    batch.draw(region, x + 3, INV_Y + 3, SLOT_TAM - 6, SLOT_TAM - 6);
                }
            }
        }
        batch.setColor(Color.WHITE);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public boolean hayModal() {
        return modalCartas != null;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // Método auxiliar para que otras clases agreguen actores al HUD (ej: Tooltips)
    public void agregarActor(com.badlogic.gdx.scenes.scene2d.Actor actor) {
        stage.addActor(actor);
    }

    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
    }
}
