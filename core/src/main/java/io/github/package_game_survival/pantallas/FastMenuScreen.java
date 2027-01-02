package io.github.package_game_survival.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.PerfilJugador;
import io.github.package_game_survival.standards.BarraVolumen;
import io.github.package_game_survival.standards.LabelStandard;
import io.github.package_game_survival.standards.TextButtonStandard;

public class FastMenuScreen implements Screen {

    private final MyGame game;
    private final GameScreen gameScreen;

    private Stage stage;

    public FastMenuScreen(final MyGame game, final GameScreen gameScreen) {
        this.game = game;
        this.gameScreen = gameScreen;
    }

    @Override
    public void show() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }

        stage = new Stage(new FitViewport(MyGame.ANCHO_PANTALLA, MyGame.ALTO_PANTALLA));
        Gdx.input.setInputProcessor(stage);

        TextButtonStandard reanudarButton = new TextButtonStandard("Reanudar");
        reanudarButton.setClickListener(this::reanudar);

        TextButtonStandard resetButton = new TextButtonStandard("Reiniciar");
        resetButton.setClickListener(() -> {
            AudioManager.getControler().stopSound("viento");
            CharacterSelectionScreen.TipoClase tipo = gameScreen.getTipoClaseActual();
            gameScreen.dispose();
            game.setScreen(new GameScreen(game, tipo));
            AudioManager.getControler().changeMusic("gameMusic", PathManager.GAME_MUSIC, true);
            dispose();
        });

        TextButtonStandard cambiarDiffButton = new TextButtonStandard("Cambiar Dificultad");
        cambiarDiffButton.setClickListener(() -> {
            AudioManager.getControler().stopSound("viento");
            gameScreen.dispose();
            game.setScreen(new CharacterSelectionScreen(game));
            AudioManager.getControler().changeMusic("menuMusic", PathManager.MENU_MUSIC, true);
            dispose();
        });

        TextButtonStandard volverMenuButton = new TextButtonStandard("Volver al Menu");
        volverMenuButton.setClickListener(() -> {
            AudioManager.getControler().stopSound("viento");
            gameScreen.dispose();
            game.setScreen(new MenuScreen(game));
            AudioManager.getControler().changeMusic("menuMusic", PathManager.MENU_MUSIC, true);
            dispose();
        });

        PerfilJugador perfil = PerfilJugador.get();
        BarraVolumen barraMusica = new BarraVolumen("Musica", perfil.volumenMusica,
            perfil::setVolumenMusica, perfil::guardar, 420f, 36f, 0.55f);
        BarraVolumen barraEfectos = new BarraVolumen("Efectos", perfil.volumenEfectos,
            perfil::setVolumenEfectos, () -> {
                perfil.guardar();
                AudioManager.getControler().playSound("click");
            }, 420f, 36f, 0.55f);

        Table velo = new Table();
        velo.setFillParent(true);
        velo.setBackground(GraficosProcedurales.fondo(0f, 0f, 0f, 0.5f));

        Table panel = new Table();
        panel.setBackground(GraficosProcedurales.fondo(0.04f, 0.04f, 0.07f, 0.72f));
        panel.pad(22);

        panel.add(new LabelStandard("PAUSA", Color.WHITE, 1.15f)).padBottom(14).row();
        panel.add(reanudarButton).width(280).height(52).pad(6).row();
        panel.add(resetButton).width(280).height(52).pad(6).row();
        panel.add(cambiarDiffButton).width(280).height(52).pad(6).row();
        panel.add(volverMenuButton).width(280).height(52).pad(6).row();
        panel.add(barraMusica).padTop(16).row();
        panel.add(barraEfectos).padTop(8);

        velo.add(panel);
        stage.addActor(velo);
    }

    private void reanudar() {
        game.setScreen(gameScreen);
        gameScreen.getCamara().zoom = 0.6f;
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }

    @Override
    public void render(float delta) {
        gameScreen.renderPausado();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        stage.act(delta);
        stage.draw();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) reanudar();
    }

    @Override
    public void resize(int width, int height) {
        gameScreen.resize(width, height);
        if (stage != null) stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }
}
