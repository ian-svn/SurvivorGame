package io.github.package_game_survival.entidades.efectos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.package_game_survival.managers.GestorAnimacion;

/** Reproduce la animación DEATH opcional después de que la entidad salió del mundo. */
public class EfectoMuerte extends Actor {

    private final GestorAnimacion visual;
    private float restante;

    public EfectoMuerte(GestorAnimacion visual, Actor origen) {
        this.visual = visual;
        this.restante = visual.getDuracionAccion();
        setBounds(origen.getX(), origen.getY(), origen.getWidth(), origen.getHeight());
        setColor(origen.getColor());
        setTouchable(Touchable.disabled);
    }

    @Override
    public void act(float delta) {
        visual.update(delta);
        restante -= delta;
        if (restante <= 0f) remove();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        TextureRegion frame = visual.getFrame();
        if (frame == null) return;
        batch.setColor(getColor());
        batch.draw(frame, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }
}
