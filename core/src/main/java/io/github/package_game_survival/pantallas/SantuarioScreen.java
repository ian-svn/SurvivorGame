package io.github.package_game_survival.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.PerfilJugador;
import io.github.package_game_survival.standards.LabelStandard;
import io.github.package_game_survival.standards.TextButtonStandard;

public class SantuarioScreen extends ScreenAdapter {

    private static final Color LUNAR = new Color(0.6f, 0.85f, 1f, 1f);
    private static final Color FUEGO = new Color(1f, 0.55f, 0.25f, 1f);
    private static final Color DUEL = new Color(0.75f, 0.85f, 1f, 1f);

    private static final String SENDA_HOGAR = "Senda del Hogar";
    private static final String SENDA_DUELO = "Senda del Duelo";

    private static final String[] NOMBRES_A = {
        "Brazas Latentes", "Impulso Termico", "Nucleo Incandescente", "Llama Eterna"
    };
    private static final String[] DESC_A = {
        "+25 radio de calor y +3 DMG.",
        "-10% CD de Dash y +6 SPD.",
        "Tu Dash deja una brasa de fuego.",
        "+8 HP maximo. Desbloquea Giro de Fuego [R]."
    };
    private static final String[] NOMBRES_B = {
        "Filo Templado", "Guardia Firme", "Foco Letal", "Filo Despiadado"
    };
    private static final String[] DESC_B = {
        "+6% dano y +6 rango.",
        "Recibis 6% menos de dano.",
        "+10% dano con combo x5 o mas.",
        "+8 HP maximo. Desbloquea Estocada en cono [F]."
    };

    private final MyGame game;
    private final Stage stage;
    private final PerfilJugador perfil = PerfilJugador.get();
    private final Table contenido = new Table();
    private boolean cerrado;

    public SantuarioScreen(MyGame game) {
        this.game = game;
        this.stage = new Stage(new FitViewport(MyGame.ANCHO_PANTALLA, MyGame.ALTO_PANTALLA));

        Table fondo = new Table();
        fondo.setFillParent(true);
        Skin skin = Assets.get(PathManager.BACKGROUND, Skin.class);
        if (skin != null) fondo.setBackground(skin.getDrawable("fondoMenu"));
        stage.addActor(fondo);

        Table velo = new Table();
        velo.setFillParent(true);
        velo.setBackground(GraficosProcedurales.fondo(0.02f, 0.02f, 0.08f, 0.7f));
        velo.add(contenido);
        stage.addActor(velo);
        reconstruir();
    }

    private void completarSendasConAtajo() {
        if (cerrado) return;
        if (!perfil.completarSendas()) return;
        reconstruir();
        contenido.add(new LabelStandard("MODO EXTREMO DESBLOQUEADO", Color.GOLD, 0.8f)).colspan(2).padTop(8).row();
    }

    private void reconstruir() {
        contenido.clearChildren();
        contenido.add(new LabelStandard("SANTUARIO", Color.WHITE, 1.5f)).colspan(2).padBottom(4).row();
        contenido.add(new LabelStandard("Fragmentos de Luna: " + perfil.fragmentosLuna, LUNAR, 0.75f)).colspan(2).padBottom(2).row();
        contenido.add(new LabelStandard("Victorias: " + perfil.runsCompletadas + "   Mejor dia: " + perfil.mejorDiaAlcanzado
            + "   Enemigos: " + perfil.enemigosEliminadosTotales, Color.LIGHT_GRAY, 0.42f)).colspan(2).padBottom(8).row();

        if (perfil.finalDesbloqueada) {
            contenido.add(new LabelStandard("Modo Extremo desbloqueado", Color.GOLD, 0.6f)).colspan(2).padBottom(10).row();
        } else {
            contenido.add(new LabelStandard("Completa ambas sendas para desbloquear Extremo", Color.GRAY, 0.5f)).colspan(2).padBottom(10).row();
        }

        contenido.add(new LabelStandard(SENDA_HOGAR, FUEGO, 0.6f)).pad(6);
        contenido.add(new LabelStandard(SENDA_DUELO, DUEL, 0.6f)).pad(6).row();

        int idxA = Math.min(perfil.nodosCadenaA, 3);
        int idxB = Math.min(perfil.nodosCadenaB, 3);
        contenido.add(nodo(NOMBRES_A[idxA], DESC_A[idxA], perfil.nodosCadenaA, PerfilJugador.costoNodoA(perfil.nodosCadenaA),
            FUEGO, perfil::comprarNodoA)).size(500, 150).pad(8);
        contenido.add(nodo(NOMBRES_B[idxB], DESC_B[idxB], perfil.nodosCadenaB, PerfilJugador.costoNodoB(perfil.nodosCadenaB),
            DUEL, perfil::comprarNodoB)).size(500, 150).pad(8).row();

        contenido.add(progreso(SENDA_HOGAR, perfil.nodosCadenaA, FUEGO)).pad(4);
        contenido.add(progreso(SENDA_DUELO, perfil.nodosCadenaB, DUEL)).pad(4).row();

        TextButtonStandard volver = new TextButtonStandard("Volver al Menu");
        volver.setEscalaFuente(0.8f);
        volver.setClickListener(this::volver);
        contenido.add(volver).colspan(2).padTop(16).height(48);
    }

    private Table progreso(String cadena, int nodos, Color c) {
        Table t = new Table();
        t.add(new LabelStandard(cadena + ": " + nodos + "/4", c, 0.5f));
        return t;
    }

    private Table nodo(String nombre, String desc, int nivel, int costo, Color acento, Runnable comprar) {
        boolean max = costo < 0;
        boolean disponible = !max && perfil.fragmentosLuna >= costo;
        Table p = panel(disponible ? acento : Color.DARK_GRAY);
        Table in = interior(p);
        in.add(new LabelStandard(nombre, Color.WHITE, 0.65f)).padBottom(6).row();
        in.add(new LabelStandard("Paso " + Math.min(nivel + 1, 4) + "/4", acento, 0.45f)).padBottom(6).row();
        LabelStandard d = new LabelStandard(desc, Color.LIGHT_GRAY, 0.48f);
        d.setWrap(true);
        d.setAlignment(Align.center);
        in.add(d).width(450).padBottom(10).row();
        String txt = max ? "Completado"
            : (disponible ? "Toca el recuadro  (" + costo + ")" : "Fragmentos insuficientes  (" + costo + ")");
        in.add(new LabelStandard(txt, disponible ? acento : Color.GRAY, 0.5f));
        in.setTouchable(Touchable.enabled);
        if (disponible) {
            p.setTouchable(Touchable.enabled);
            in.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    boolean antes = perfil.finalDesbloqueada;
                    comprar.run();
                    Gdx.app.postRunnable(() -> {
                        if (cerrado) return;
                        reconstruir();
                        if (!antes && perfil.finalDesbloqueada) {
                            contenido.add(new LabelStandard("MODO EXTREMO DESBLOQUEADO", Color.GOLD, 0.8f)).colspan(2).padTop(8).row();
                        }
                    });
                }
            });
        } else {
            p.setTouchable(Touchable.disabled);
            in.setTouchable(Touchable.disabled);
        }
        return p;
    }

    private Table panel(Color borde) {
        Table t = new Table();
        t.setBackground(GraficosProcedurales.fondo(borde.r * 0.6f, borde.g * 0.6f, borde.b * 0.6f, 1f));
        t.pad(2);
        Table in = new Table();
        in.setBackground(GraficosProcedurales.fondo(0.08f, 0.08f, 0.14f, 1f));
        in.pad(12);
        t.add(in).grow();
        return t;
    }

    private Table interior(Table panel) { return (Table) panel.getChildren().first(); }

    private void volver() {
        if (cerrado) return;
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    @Override public void show() {
        game.prepararViewportUI();
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (character == '¿' || character == '?') {
                    completarSendasConAtajo();
                    return true;
                }
                return false;
            }
        }, stage));
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        stage.act(delta);
        if (cerrado) return;
        stage.draw();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) volver();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }

    @Override
    public void dispose() {
        if (cerrado) return;
        cerrado = true;
        stage.dispose();
    }
}
