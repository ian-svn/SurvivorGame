package io.github.package_game_survival.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.Dificultad;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.PerfilJugador;
import io.github.package_game_survival.standards.LabelStandard;
import io.github.package_game_survival.standards.TextButtonStandard;

public class CharacterSelectionScreen implements Screen {

    private static final Color SELECCIONADO = new Color(0.45f, 0.82f, 1f, 1f);
    private static final Color DISPONIBLE = Color.WHITE;

    private final MyGame game;
    private final Stage stage;
    private final PerfilJugador perfil = PerfilJugador.get();

    private Texture texGuerrero;
    private Texture texCazador;
    private Skin skin;

    private Image imgGuerrero;
    private TextButtonStandard btnGuerrero;
    private Table cardGuerrero;
    private LabelStandard lblDiffEstado;
    private final TextButtonStandard[] botonesDiff = new TextButtonStandard[Dificultad.values().length];
    private final Table[] marcosDiff = new Table[Dificultad.values().length];
    private Table filaComenzar;

    private TipoClase claseElegida;
    private Dificultad dificultadElegida;

    public enum TipoClase { GUERRERO, CAZADOR }

    public CharacterSelectionScreen(MyGame game) {
        this.game = game;
        this.stage = new Stage(new FitViewport(MyGame.ANCHO_PANTALLA, MyGame.ALTO_PANTALLA));
        Gdx.input.setInputProcessor(stage);
        crearUI();
    }

    private void crearUI() {
        Table tabla = new Table();
        tabla.setFillParent(true);

        this.skin = Assets.get(PathManager.BACKGROUND, Skin.class);
        tabla.setBackground(skin.getDrawable("fondoMenu"));

        LabelStandard titulo = new LabelStandard("SELECCIONA TU PERSONAJE");
        titulo.setFontScale(2f);

        texGuerrero = Assets.get(PathManager.GUERRERO_TEXTURE, Texture.class);
        imgGuerrero = new Image(texGuerrero);
        imgGuerrero.setScaling(Scaling.fit);

        texCazador = Assets.get(PathManager.CAZADOR_TEXTURE, Texture.class);
        Image imgCazador = new Image(texCazador);
        imgCazador.setScaling(Scaling.fit);

        btnGuerrero = new TextButtonStandard("GUERRERO");
        btnGuerrero.setClickListener(this::seleccionarGuerrero);

        TextButtonStandard btnCazador = new TextButtonStandard("CAZADOR\n(Version Completa)");
        btnCazador.setDisabled(true);
        btnCazador.setColor(Color.DARK_GRAY);
        btnCazador.getLabel().setFontScale(0.7f);
        imgCazador.setColor(Color.DARK_GRAY);
        btnCazador.setTouchable(Touchable.disabled);

        cardGuerrero = tarjetaPersonaje(imgGuerrero, btnGuerrero, false);
        Table cardCazador = tarjetaPersonaje(imgCazador, btnCazador, true);

        tabla.add(titulo).padBottom(14).colspan(2).row();
        tabla.add(cardGuerrero).pad(8).width(340);
        tabla.add(cardCazador).pad(8).width(340).row();

        lblDiffEstado = new LabelStandard("Elige un personaje", Color.LIGHT_GRAY, 0.7f);
        tabla.add(lblDiffEstado).colspan(2).padTop(10).padBottom(8).row();

        Table diffs = new Table();
        Dificultad[] valores = Dificultad.values();
        for (int i = 0; i < valores.length; i++) {
            Dificultad d = valores[i];
            boolean locked = d.requiereDesbloqueo && !perfil.finalDesbloqueada;
            String texto = locked
                ? d.etiquetaConMultiplicador() + "\nbloqueada"
                : d.etiquetaConMultiplicador();
            TextButtonStandard btn = new TextButtonStandard(texto);
            btn.setEscalaFuente(0.62f);
            btn.getLabel().setWrap(true);
            if (locked) {
                btn.setDisabled(true);
                btn.setColor(Color.DARK_GRAY);
                btn.setTouchable(Touchable.disabled);
            } else {
                btn.setDisabled(true);
                btn.setColor(Color.GRAY);
                Dificultad elegido = d;
                btn.setClickListener(() -> seleccionarDificultad(elegido));
            }
            botonesDiff[i] = btn;
            Table marco = new Table();
            marco.pad(5);
            marco.add(btn).width(268).height(68);
            marcosDiff[i] = marco;
            diffs.add(marco).width(290).height(82).pad(6);
            if (i % 2 == 1) diffs.row();
        }
        tabla.add(diffs).colspan(2).padBottom(4).row();

        filaComenzar = new Table();
        tabla.add(filaComenzar).colspan(2).padTop(4).padBottom(2).row();

        TextButtonStandard volverButton = new TextButtonStandard("Volver al Menu");
        volverButton.setClickListener(() -> {
            game.setScreen(new MenuScreen(game));
            dispose();
        });
        tabla.add(volverButton).colspan(2).pad(12).width(280).height(56);

        stage.addActor(tabla);
        refrescarDificultades();
    }

    private Table tarjetaPersonaje(Image img, TextButtonStandard btn, boolean bloqueada) {
        Table card = new Table();
        card.pad(8);
        card.setBackground(GraficosProcedurales.fondo(
            bloqueada ? 0.12f : 0.16f,
            bloqueada ? 0.12f : 0.16f,
            bloqueada ? 0.14f : 0.20f,
            0.55f));
        card.add(img).size(128, 128).padBottom(6).row();
        card.add(btn).width(300).height(72);
        return card;
    }

    private void seleccionarGuerrero() {
        claseElegida = TipoClase.GUERRERO;
        btnGuerrero.setText("GUERRERO\nSELECCIONADO");
        btnGuerrero.setEscalaFuente(0.72f);
        btnGuerrero.setColor(SELECCIONADO);
        imgGuerrero.setColor(SELECCIONADO);
        cardGuerrero.setBackground(GraficosProcedurales.fondo(0.22f, 0.50f, 0.78f, 0.95f));
        habilitarDificultades();
        refrescarDificultades();
        actualizarComenzar();
    }

    private void seleccionarDificultad(Dificultad d) {
        if (claseElegida == null) return;
        if (d.requiereDesbloqueo && !perfil.finalDesbloqueada) return;
        dificultadElegida = d;
        refrescarDificultades();
        actualizarComenzar();
    }

    private void habilitarDificultades() {
        Dificultad[] valores = Dificultad.values();
        for (int i = 0; i < valores.length; i++) {
            boolean locked = valores[i].requiereDesbloqueo && !perfil.finalDesbloqueada;
            if (locked) continue;
            botonesDiff[i].setDisabled(false);
            botonesDiff[i].setTouchable(Touchable.enabled);
        }
    }

    private void refrescarDificultades() {
        Dificultad[] valores = Dificultad.values();
        for (int i = 0; i < valores.length; i++) {
            Dificultad d = valores[i];
            boolean locked = d.requiereDesbloqueo && !perfil.finalDesbloqueada;
            boolean elegida = d == dificultadElegida;
            if (locked) {
                marcosDiff[i].setBackground(GraficosProcedurales.fondo(0.12f, 0.12f, 0.14f, 0.7f));
                botonesDiff[i].setColor(Color.DARK_GRAY);
                botonesDiff[i].setText(d.etiquetaConMultiplicador() + "\nbloqueada");
            } else if (elegida) {
                marcosDiff[i].setBackground(GraficosProcedurales.fondo(0.22f, 0.50f, 0.78f, 0.95f));
                botonesDiff[i].setColor(SELECCIONADO);
                botonesDiff[i].setText(d.etiquetaConMultiplicador() + "\nSELECCIONADA");
            } else if (claseElegida != null) {
                marcosDiff[i].setBackground(GraficosProcedurales.fondo(0.16f, 0.16f, 0.20f, 0.55f));
                botonesDiff[i].setColor(DISPONIBLE);
                botonesDiff[i].setText(d.etiquetaConMultiplicador());
            } else {
                marcosDiff[i].setBackground(GraficosProcedurales.fondo(0.12f, 0.12f, 0.14f, 0.45f));
                botonesDiff[i].setColor(Color.GRAY);
                botonesDiff[i].setText(d.etiquetaConMultiplicador());
            }
            botonesDiff[i].setEscalaFuente(0.62f);
        }

        if (claseElegida == null) {
            lblDiffEstado.setText("Elige un personaje");
            lblDiffEstado.setColor(Color.LIGHT_GRAY);
        } else if (dificultadElegida == null) {
            lblDiffEstado.setText("Elige una dificultad");
            lblDiffEstado.setColor(Color.LIGHT_GRAY);
        } else {
            lblDiffEstado.setText("Dificultad: " + dificultadElegida.etiquetaConMultiplicador());
            lblDiffEstado.setColor(SELECCIONADO);
        }
    }

    private void actualizarComenzar() {
        filaComenzar.clearChildren();
        if (claseElegida == null || dificultadElegida == null) return;

        TextButtonStandard btnComenzar = new TextButtonStandard("Comenzar");
        btnComenzar.setClickListener(this::iniciarJuego);
        filaComenzar.add(btnComenzar).width(320).height(68);
    }

    private void iniciarJuego() {
        if (claseElegida == null || dificultadElegida == null) return;
        perfil.setUltimaDificultad(dificultadElegida);
        AudioManager.getControler().changeMusic("gameMusic", PathManager.GAME_MUSIC, true);
        game.setScreen(new GameScreen(game, claseElegida));
        dispose();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
