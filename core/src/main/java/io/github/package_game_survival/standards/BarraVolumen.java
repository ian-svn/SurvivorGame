package io.github.package_game_survival.standards;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.PathManager;

/** Barra de la pantalla de carga, usada como control de volumen (click y arrastre). */
public class BarraVolumen extends Table {

    private final ProgressBar barra;
    private final LabelStandard etiqueta;
    private final String titulo;
    private final Cambio cambio;
    private final Runnable alSoltar;

    public interface Cambio {
        void aplicar(float volumen01);
    }

    public BarraVolumen(String titulo, float volumen01, Cambio cambio, Runnable alSoltar) {
        this(titulo, volumen01, cambio, alSoltar, 860f, 80f, 0.7f);
    }

    public BarraVolumen(String titulo, float volumen01, Cambio cambio, Runnable alSoltar,
                        float ancho, float alto, float escalaEtiqueta) {
        this.titulo = titulo;
        this.cambio = cambio;
        this.alSoltar = alSoltar;

        Skin skin = Assets.get(PathManager.PROGRESS_BAR_SKIN, Skin.class);
        barra = new ProgressBar(0f, 100f, 1f, false, skin);
        barra.setAnimateDuration(0f);
        barra.setTouchable(Touchable.enabled);
        ProgressBar.ProgressBarStyle estilo = new ProgressBar.ProgressBarStyle(barra.getStyle());
        if (estilo.background != null) estilo.background.setMinHeight(alto * 0.7f);
        if (estilo.knobBefore != null) estilo.knobBefore.setMinHeight(alto * 0.7f);
        if (estilo.knob != null) estilo.knob.setMinHeight(alto * 0.7f);
        barra.setStyle(estilo);

        etiqueta = new LabelStandard(texto(volumen01), Color.LIGHT_GRAY, escalaEtiqueta);
        setValor(volumen01);

        barra.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                aplicarDesdeX(x);
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                aplicarDesdeX(x);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                aplicarDesdeX(x);
                if (alSoltar != null) alSoltar.run();
            }
        });

        add(etiqueta).padBottom(4).row();
        add(barra).width(ancho).height(alto);
    }

    public void setValor(float volumen01) {
        float v = MathUtils.clamp(volumen01, 0f, 1f);
        barra.setValue(Math.round(v * 100f));
        etiqueta.setText(texto(v));
    }

    private void aplicarDesdeX(float x) {
        float ancho = Math.max(1f, barra.getWidth());
        float v = MathUtils.clamp(x / ancho, 0f, 1f);
        barra.setValue(Math.round(v * 100f));
        etiqueta.setText(texto(v));
        if (cambio != null) cambio.aplicar(v);
    }

    private String texto(float volumen01) {
        return titulo + "  " + Math.round(MathUtils.clamp(volumen01, 0f, 1f) * 100f) + "%";
    }
}
