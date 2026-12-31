package io.github.package_game_survival.entidades.seres.enemigos;


import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import io.github.package_game_survival.entidades.objetos.Carne;
import io.github.package_game_survival.entidades.objetos.CarnePodrida;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import io.github.package_game_survival.habilidades.AtaqueProyectil;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.PathManager;

public class InvasorMago extends Enemigo {

    public InvasorMago(float x, float y) {
        super("Invasor Mago", x, y, 30, 40, 80,
            80, 22, 14, Assets.get(PathManager.ENEMIGO_MAGO_ATLAS, TextureAtlas.class));

        this.rangoAtaque = 200f;
        this.habilidadPrincipal = new AtaqueProyectil(2.6f, 0.95f, 14, 220f,
            Jugador.class, Proyectil.Tipo.ORBE_MAGICO, 165f, 42f);

        this.agregarDrop(CarnePodrida.class, 0.75f);
        this.agregarDrop(Carne.class, 0.25f);
    }
}
