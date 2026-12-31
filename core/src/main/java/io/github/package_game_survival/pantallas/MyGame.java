package io.github.package_game_survival.pantallas;

import io.github.package_game_survival.managers.GraficosProcedurales;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.TooltipManager;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.BrilloManager;
import io.github.package_game_survival.managers.PathManager;
import io.github.package_game_survival.managers.PerfilJugador;

public class MyGame extends Game {

    public static final String GAME_TITLE = "Fellmoon";
    public static final boolean DEBUG_MODE = false;

    public static final float ANCHO_PANTALLA = 1280;
    public static final float ALTO_PANTALLA = 768;
    public static TooltipManager tm;

    public SpriteBatch batch;
    private Viewport viewport;

    @Override
    public void create() {
        BrilloManager.inicializar();

        PerfilJugador.get().aplicarAudio();
        AudioManager.getControler().changeMusic("menuMusic", PathManager.MENU_MUSIC, true);

        batch = new SpriteBatch();
        viewport = new FitViewport(ANCHO_PANTALLA, ALTO_PANTALLA);
        tm = new TooltipManager();

        this.setScreen(new LoadingScreen(this));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        batch.dispose();
        BrilloManager.dispose();
        AudioManager.getControler().dispose();
        GraficosProcedurales.dispose();
        Assets.dispose();
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }

    public Viewport getViewport() {
        return this.viewport;
    }

    /** Restaura el viewport compartido de los menús (el GameScreen usa el suyo propio). */
    public void prepararViewportUI() {
        if (viewport == null) return;
        OrthographicCamera cam = (OrthographicCamera) viewport.getCamera();
        cam.zoom = 1f;
        viewport.update(Math.max(1, Gdx.graphics.getWidth()), Math.max(1, Gdx.graphics.getHeight()), true);
    }
}
