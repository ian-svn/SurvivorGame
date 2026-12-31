package io.github.package_game_survival.roguelike;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.package_game_survival.entidades.efectos.EfectoProcedural;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import io.github.package_game_survival.entidades.efectos.TextoFlotante;
import io.github.package_game_survival.entidades.objetos.CarnePodrida;
import io.github.package_game_survival.entidades.objetos.ObjetoConsumible;
import io.github.package_game_survival.entidades.seres.enemigos.AcolitoDeEscarcha;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.enemigos.InvasorMago;
import io.github.package_game_survival.entidades.seres.enemigos.JefeBeta;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;
import java.util.function.Supplier;

/** Catálogo de cartas y sorteo ponderado por rareza. */
public final class RegistroCartas {
    private RegistroCartas() {}

    private static final Array<Supplier<ModificadorRoguelike>> FABRICAS = new Array<>();
    private static final Array<ModificadorRoguelike> candidatas = new Array<>();

    static {
        registrar(TajoDeTormenta::new);
        registrar(PasoDeBrasa::new);
        registrar(OrbitaLunar::new);
        registrar(CosechaSangrienta::new);
        registrar(PactoDeLaPodredumbre::new);
        registrar(FiloLunar::new);
        registrar(PiesLigeros::new);
        registrar(CorazonDeAmatista::new);
        registrar(SedDeLuna::new);
        registrar(PielDePiedra::new);
        registrar(RitmoSalvaje::new);
        registrar(AlcanceFeral::new);
        registrar(RespiroLunar::new);
        registrar(EcoDeParry::new);
        registrar(VeloDeNiebla::new);
        registrar(InstintoDeCaza::new);
        registrar(FiloPreciso::new);
        registrar(PasoEspectro::new);
        registrar(CalorDeHogar::new);
        registrar(HojaVenenosa::new);
        registrar(EscudoLunar::new);
        registrar(CorteDeVacio::new);
        registrar(CazadorDeArcanos::new);
        registrar(SuenoInquieto::new);
        registrar(AuraCeniza::new);
        registrar(SedDeSangre::new);
        registrar(RompeColosos::new);
        registrar(PactoDelEclipse::new);
        registrar(ContraataqueEstelar::new);
        registrar(MagnetoAstral::new);
        registrar(VoragineIgnea::new);
        registrar(EstelaArdiente::new);
        registrar(DanzaSolar::new);
        registrar(FiloEncadenado::new);
        registrar(SedDelDuelo::new);
        registrar(EjecucionFria::new);
    }

    public static void registrar(Supplier<ModificadorRoguelike> fabrica) { FABRICAS.add(fabrica); }

    /** Llena {@code out} con hasta {@code cantidad} cartas distintas que el jugador todavía puede tomar. */
    public static void sortear(Jugador jugador, int cantidad, Array<ModificadorRoguelike> out) {
        out.clear();
        recolectarCandidatas(jugador, true);
        if (candidatas.size < cantidad) recolectarCandidatas(jugador, false);
        while (out.size < cantidad && candidatas.notEmpty()) {
            int total = 0;
            for (int i = 0; i < candidatas.size; i++) total += candidatas.get(i).getRareza().peso;
            if (total <= 0) break;
            int tiro = MathUtils.random(total - 1);
            for (int i = 0; i < candidatas.size; i++) {
                tiro -= candidatas.get(i).getRareza().peso;
                if (tiro < 0) {
                    out.add(candidatas.removeIndex(i));
                    break;
                }
            }
        }
        candidatas.clear();
        jugador.registrarOferta(out);
    }

    private static void recolectarCandidatas(Jugador jugador, boolean evitarRecientes) {
        candidatas.clear();
        for (int i = 0; i < FABRICAS.size; i++) {
            ModificadorRoguelike c = FABRICAS.get(i).get();
            if (!c.disponiblePara(jugador)) continue;
            if (jugador.contarModificador(c.getId()) >= c.getMaxAcumulaciones()) continue;
            if (evitarRecientes && jugador.fueOfrecidaReciente(c.getId())) continue;
            candidatas.add(c);
        }
    }

    private static Enemigo masCercano(Array<Enemigo> enemigos, float x, float y, float rango, Array<Enemigo> excluidos) {
        Enemigo mejor = null;
        float mejorD2 = rango * rango;
        for (int i = 0; i < enemigos.size; i++) {
            Enemigo e = enemigos.get(i);
            if (e.isMuerto() || (excluidos != null && excluidos.contains(e, true))) continue;
            float d2 = Vector2.dst2(x, y, e.getCentroX(), e.getCentroY());
            if (d2 < mejorD2) { mejorD2 = d2; mejor = e; }
        }
        return mejor;
    }

    // ------------------------------------------------------------------ cartas

    static class TajoDeTormenta extends ModificadorRoguelike {
        private static final Color COLOR = new Color(0.5f, 0.8f, 1f, 1f);
        private int ataques;
        private final Array<Enemigo> golpeados = new Array<>(3);

        TajoDeTormenta() {
            super("tajo_tormenta", "Tajo de Tormenta",
                "Cada 3er ataque lanza un rayo que encadena hasta 2 enemigos cercanos por 40% de tu dano.",
                RarezaCarta.EPICA, 1);
        }

        @Override public void onAttack(Jugador j, float dirX, float dirY) {
            if (++ataques < 3) return;
            IMundoJuego mundo = j.getMundo();
            if (masCercano(mundo.getEnemigos(), j.getCentroX(), j.getCentroY(), 140f, null) == null) {
                ataques = 2; // queda cargado hasta que haya un objetivo
                return;
            }
            ataques = 0;
            int danio = Math.max(1, Math.round(j.getDanio() * 0.4f));
            float x = j.getCentroX(), y = j.getCentroY();
            golpeados.clear();
            for (int i = 0; i < 2; i++) {
                Enemigo e = masCercano(mundo.getEnemigos(), x, y, 140f, golpeados);
                if (e == null) break;
                golpeados.add(e);
                mundo.crearRayo(x, y, e.getCentroX(), e.getCentroY(), COLOR);
                x = e.getCentroX();
                y = e.getCentroY();
                e.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.CRITICO);
            }
            golpeados.clear();
        }
    }

    static class PasoDeBrasa extends ModificadorRoguelike {
        private int pendientes;
        private float timer;

        PasoDeBrasa() {
            super("paso_brasa", "Paso de Brasa",
                "Tu Dash deja 2 zonas de fuego por 2.5s. Queman enemigos y te dan calor contra la Ventisca.",
                RarezaCarta.RARA, 1);
        }

        @Override public void onDash(Jugador j, float dirX, float dirY) {
            pendientes = 2;
            timer = 0f;
            onUpdate(j, 0f);
        }

        @Override public void onUpdate(Jugador j, float delta) {
            if (pendientes <= 0) return;
            timer -= delta;
            if (timer > 0f) return;
            timer = Jugador.DURACION_DASH / 2.2f;
            pendientes--;
            j.getMundo().crearZonaFuego(j.getCentroX(), j.getY() + 6f, 20f, 2.5f, Math.max(1, Math.round(j.getDanio() * 0.22f)));
        }
    }

    static class OrbitaLunar extends ModificadorRoguelike {
        private static final float RADIO = 42f, RADIO_CUCHILLA = 9f;
        private static final Color COLOR = new Color(0.85f, 0.9f, 1f, 1f);
        private float angulo;
        private final TextureRegion textura = Assets.getRegionOpcional(PathManager.CUCHILLA_LUNAR_TEXTURE);
        private final Array<Enemigo> enCooldown = new Array<>();
        private final FloatArray timers = new FloatArray();

        OrbitaLunar() {
            super("orbita_lunar", "Orbita Lunar",
                "2 cuchillas orbitan a tu alrededor. Danan enemigos al contacto (25% de tu dano) y destruyen proyectiles.",
                RarezaCarta.LUNAR, 1);
        }

        @Override public void onUpdate(Jugador j, float delta) {
            angulo = (angulo + 220f * delta) % 360f;
            for (int i = timers.size - 1; i >= 0; i--) {
                timers.incr(i, -delta);
                if (timers.get(i) <= 0f) { timers.removeIndex(i); enCooldown.removeIndex(i); }
            }
            IMundoJuego mundo = j.getMundo();
            for (int k = 0; k < 2; k++) {
                float a = angulo + k * 180f;
                float cx = j.getCentroX() + MathUtils.cosDeg(a) * RADIO;
                float cy = j.getCentroY() - 6f + MathUtils.sinDeg(a) * RADIO;

                Array<Enemigo> enemigos = mundo.getEnemigos();
                for (int i = enemigos.size - 1; i >= 0; i--) {
                    if (i >= enemigos.size) continue;
                    Enemigo e = enemigos.get(i);
                    Rectangle r = e.getRectGolpe();
                    float px = MathUtils.clamp(cx, r.x, r.x + r.width), py = MathUtils.clamp(cy, r.y, r.y + r.height);
                    if (Vector2.dst2(cx, cy, px, py) < RADIO_CUCHILLA * RADIO_CUCHILLA && !enCooldown.contains(e, true)) {
                        enCooldown.add(e);
                        timers.add(0.6f);
                        e.recibirAtaqueDeJugador(Math.max(1, Math.round(j.getDanio() * 0.25f)), TextoFlotante.Tipo.DANIO);
                    }
                }
                Array<Proyectil> proyectiles = mundo.getProyectiles();
                for (int i = 0; i < proyectiles.size; i++) {
                    Proyectil p = proyectiles.get(i);
                    float alcance = RADIO_CUCHILLA + p.getRadio() + 4f;
                    if (p.esHostil() && Vector2.dst2(cx, cy, p.getX(), p.getY()) < alcance * alcance) {
                        p.destruir();
                        mundo.crearEfecto(EfectoProcedural.Forma.DESTELLO, p.getX(), p.getY(), 16f, 0.2f, COLOR);
                    }
                }
            }
        }

        @Override public void onDraw(Jugador j, Batch b) {
            for (int k = 0; k < 2; k++) {
                float a = angulo + k * 180f;
                float cx = j.getCentroX() + MathUtils.cosDeg(a) * RADIO;
                float cy = j.getCentroY() - 6f + MathUtils.sinDeg(a) * RADIO;
                GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), cx, cy, 16f, COLOR.r, COLOR.g, COLOR.b, 0.6f);
                float rot = a + 90f;
                if (textura != null) {
                    b.setColor(Color.WHITE);
                    b.draw(textura, cx - 9f, cy - 9f, 9f, 9f, 18f, 18f, 1f, 1f, rot);
                } else {
                    float ox = cx - MathUtils.cosDeg(rot) * 9f, oy = cy - MathUtils.sinDeg(rot) * 9f;
                    GraficosProcedurales.rectRotado(b, ox, oy, 18f, 5f, rot, COLOR.r, COLOR.g, COLOR.b, 1f);
                    GraficosProcedurales.rectRotado(b, ox, oy, 18f, 2f, rot, 1f, 1f, 1f, 1f);
                }
            }
            b.setColor(Color.WHITE);
        }
    }

    static class CosechaSangrienta extends ModificadorRoguelike {
        private int bono;

        CosechaSangrienta() {
            super("cosecha_sangrienta", "Cosecha Sangrienta",
                "Cada kill cura 2 HP y suma +1 de dano hasta el fin de la noche. Reduce tu Vida Maxima un 12%.",
                RarezaCarta.RARA, 1);
        }

        @Override public void onApply(Jugador j) { j.reducirVidaMaxima(Math.round(j.getVidaMaxima() * 0.12f)); }

        @Override public void onKill(Jugador j, Enemigo e) {
            j.alterarVida(2);
            if (j.getMundo().getGestorTiempo().esDeNoche()) {
                bono++;
                j.sumarDanioTemporal(1);
            }
        }

        @Override public void onUpdate(Jugador j, float delta) {
            if (bono > 0 && !j.getMundo().getGestorTiempo().esDeNoche()) {
                j.sumarDanioTemporal(-bono);
                bono = 0;
            }
        }
    }

    static class PactoDeLaPodredumbre extends ModificadorRoguelike {
        private static final Color COLOR = new Color(0.7f, 0.3f, 0.95f, 1f);
        private static final float RADIO = 110f;

        PactoDeLaPodredumbre() {
            super("pacto_podredumbre", "Pacto de la Podredumbre",
                "Comer Carne Podrida ya no quita vida, duplica su bono de velocidad y libera una onda venenosa.",
                RarezaCarta.EPICA, 1);
        }

        @Override public void onConsumeItem(Jugador j, ObjetoConsumible item) {
            if (!(item instanceof CarnePodrida)) return;
            item.setVidaCurada(Math.max(0, item.getVidaCurada()));
            item.setBonoVelocidad(item.getBonoVelocidad() * 2);

            IMundoJuego mundo = j.getMundo();
            mundo.crearEfecto(EfectoProcedural.Forma.ONDA, j.getCentroX(), j.getCentroY(), RADIO, 0.5f, COLOR);
            int danio = Math.max(1, Math.round(j.getDanio() * 0.9f));
            Array<Enemigo> enemigos = mundo.getEnemigos();
            for (int i = enemigos.size - 1; i >= 0; i--) {
                if (i >= enemigos.size) continue;
                Enemigo e = enemigos.get(i);
                if (Vector2.dst2(j.getCentroX(), j.getCentroY(), e.getCentroX(), e.getCentroY()) <= RADIO * RADIO) {
                    e.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.VENENO);
                }
            }
        }
    }

    static class FiloLunar extends ModificadorRoguelike {
        FiloLunar() {
            super("filo_lunar", "Filo Lunar", "+8% de dano y +8 de rango de ataque.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) {
            j.sumarBonoDanio(0.08f);
            j.mejorarRangoAtaque(8f, 0f);
        }
    }

    static class PiesLigeros extends ModificadorRoguelike {
        PiesLigeros() {
            super("pies_ligeros", "Pies Ligeros", "+10 de velocidad de movimiento y -10% de cooldown del Dash.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) {
            j.alterarVelocidad(10);
            j.escalarCooldownDash(0.9f);
        }
    }

    static class CorazonDeAmatista extends ModificadorRoguelike {
        CorazonDeAmatista() {
            super("corazon_amatista", "Corazon de Amatista", "+18 de Vida Maxima y cura 18 HP.", RarezaCarta.RARA, 2);
        }
        @Override public void onApply(Jugador j) {
            j.aumentarVidaMaxima(18);
            j.alterarVida(18);
        }
    }

    static class SedDeLuna extends ModificadorRoguelike {
        SedDeLuna() {
            super("sed_luna", "Sed de Luna", "+40 de radio de atraccion de orbes de XP.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) { j.aumentarRadioIman(40f); }
    }

    static class PielDePiedra extends ModificadorRoguelike {
        PielDePiedra() {
            super("piel_piedra", "Piel de Piedra", "Recibis 8% menos de dano.", RarezaCarta.COMUN, 3);
        }
        @Override public int onTakeDamage(Jugador j, int danio) {
            return Math.max(1, Math.round(danio * 0.92f));
        }
    }

    static class RitmoSalvaje extends ModificadorRoguelike {
        RitmoSalvaje() {
            super("ritmo_salvaje", "Ritmo Salvaje", "-8% de cooldown de ataque.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) { j.escalarCooldownAtaque(0.92f); }
    }

    static class AlcanceFeral extends ModificadorRoguelike {
        AlcanceFeral() {
            super("alcance_feral", "Alcance Feral", "+12 de rango y +6 de area de ataque.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) { j.mejorarRangoAtaque(12f, 6f); }
    }

    static class RespiroLunar extends ModificadorRoguelike {
        RespiroLunar() {
            super("respiro_lunar", "Respiro Lunar", "Cada kill cura 2 HP.", RarezaCarta.RARA, 2);
        }
        @Override public void onKill(Jugador j, Enemigo e) { j.alterarVida(2); }
    }

    static class EcoDeParry extends ModificadorRoguelike {
        private float cd;
        EcoDeParry() {
            super("eco_parry", "Eco de Parry", "Un parry exitoso te cura 5 HP (CD 4s).", RarezaCarta.RARA, 1);
        }
        @Override public void onParry(Jugador j) {
            if (cd > 0f) return;
            j.alterarVida(5);
            cd = 4f;
        }
        @Override public void onUpdate(Jugador j, float delta) { if (cd > 0f) cd -= delta; }
    }

    static class VeloDeNiebla extends ModificadorRoguelike {
        VeloDeNiebla() {
            super("velo_niebla", "Velo de Niebla", "20% de chance de ignorar el dano recibido.", RarezaCarta.EPICA, 1);
        }
        @Override public int onTakeDamage(Jugador j, int danio) {
            return MathUtils.randomBoolean(0.20f) ? 0 : danio;
        }
    }

    static class InstintoDeCaza extends ModificadorRoguelike {
        InstintoDeCaza() {
            super("instinto_caza", "Instinto de Caza", "+6 de dano plano.", RarezaCarta.RARA, 2);
        }
        @Override public void onApply(Jugador j) { j.alterarDanio(6); }
    }

    static class FiloPreciso extends ModificadorRoguelike {
        FiloPreciso() {
            super("filo_preciso", "Filo Preciso", "+6 de rango y +3% de dano.", RarezaCarta.COMUN, 3);
        }
        @Override public void onApply(Jugador j) {
            j.mejorarRangoAtaque(6f, 0f);
            j.sumarBonoDanio(0.03f);
        }
    }

    static class PasoEspectro extends ModificadorRoguelike {
        PasoEspectro() {
            super("paso_espectro", "Paso Espectro", "Dash recorre un 12% mas y deja un rastro breve.", RarezaCarta.COMUN, 2);
        }
        @Override public void onDash(Jugador j, float dirX, float dirY) {
            j.getMundo().crearEfecto(EfectoProcedural.Forma.DESTELLO, j.getCentroX(), j.getCentroY(), 22f, 0.2f, Color.CYAN);
        }
        @Override public void onApply(Jugador j) { j.alterarVelocidad(6); }
    }

    static class CalorDeHogar extends ModificadorRoguelike {
        CalorDeHogar() {
            super("calor_de_hogar", "Calor de Hogar", "+30 radio de calor de hoguera.", RarezaCarta.COMUN, 2);
        }
        @Override public void onApply(Jugador j) { j.aumentarRadioCalor(30f); }
    }

    static class HojaVenenosa extends ModificadorRoguelike {
        HojaVenenosa() {
            super("hoja_venenosa", "Hoja Venenosa", "Tus golpes aplican veneno (4 dps, 2s).", RarezaCarta.RARA, 2);
        }
        @Override public void onAttack(Jugador j, float dirX, float dirY) {
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 80f, null);
            if (e != null) e.aplicarVeneno(4, 2f);
        }
    }

    static class EscudoLunar extends ModificadorRoguelike {
        private float cd;
        EscudoLunar() {
            super("escudo_lunar", "Escudo Lunar", "El primer golpe cada 8s se reduce 40%.", RarezaCarta.RARA, 2);
        }
        @Override public int onTakeDamage(Jugador j, int danio) {
            if (cd > 0f) return danio;
            cd = 8f;
            return Math.max(1, Math.round(danio * 0.6f));
        }
        @Override public void onUpdate(Jugador j, float delta) { if (cd > 0f) cd -= delta; }
    }

    static class CorteDeVacio extends ModificadorRoguelike {
        private int golpes;
        CorteDeVacio() {
            super("corte_de_vacio", "Corte de Vacio", "Cada 5o ataque inflige +25% de dano extra al mas cercano.", RarezaCarta.RARA, 2);
        }
        @Override public void onAttack(Jugador j, float dirX, float dirY) {
            if (++golpes < 5) return;
            golpes = 0;
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 90f, null);
            if (e == null) return;
            e.recibirAtaqueDeJugador(Math.max(1, Math.round(j.getDanio() * 0.25f)), TextoFlotante.Tipo.CRITICO);
            j.getMundo().crearRayo(j.getCentroX(), j.getCentroY(), e.getCentroX(), e.getCentroY(), Color.PURPLE);
        }
    }

    static class CazadorDeArcanos extends ModificadorRoguelike {
        CazadorDeArcanos() {
            super("cazador_de_arcanos", "Cazador de Arcanos", "+18% de dano contra magos y acolitos.", RarezaCarta.RARA, 2);
        }
        @Override public void onAttack(Jugador j, float dirX, float dirY) {
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 90f, null);
            if (e instanceof InvasorMago || e instanceof AcolitoDeEscarcha) {
                e.recibirAtaqueDeJugador(Math.max(1, Math.round(j.getDanio() * 0.18f)), TextoFlotante.Tipo.DANIO);
            }
        }
    }

    static class SuenoInquieto extends ModificadorRoguelike {
        SuenoInquieto() {
            super("sueno_inquieto", "Sueno Inquieto", "Dormir en la cama cura 25 HP.", RarezaCarta.RARA, 1);
        }
        @Override public void onSleep(Jugador j) { j.alterarVida(25); }
    }

    static class AuraCeniza extends ModificadorRoguelike {
        private float tick;
        AuraCeniza() {
            super("aura_ceniza", "Aura de Ceniza", "Enemigos a 50 px reciben 8% de tu dano por segundo.", RarezaCarta.EPICA, 1);
        }
        @Override public void onUpdate(Jugador j, float delta) {
            tick -= delta;
            if (tick > 0f) return;
            tick = 1f;
            int d = Math.max(1, Math.round(j.getDanio() * 0.08f));
            Array<Enemigo> enemigos = j.getMundo().getEnemigos();
            for (int i = enemigos.size - 1; i >= 0; i--) {
                Enemigo e = enemigos.get(i);
                if (Vector2.dst2(j.getCentroX(), j.getCentroY(), e.getCentroX(), e.getCentroY()) <= 50f * 50f) {
                    e.recibirAtaqueDeJugador(d, TextoFlotante.Tipo.DANIO);
                }
            }
        }
        @Override public void onDraw(Jugador j, Batch b) {
            GraficosProcedurales.forma(b, GraficosProcedurales.anillo(), j.getCentroX(), j.getCentroY(), 50f, 1f, 0.4f, 0.1f, 0.25f);
            b.setColor(Color.WHITE);
        }
    }

    static class SedDeSangre extends ModificadorRoguelike {
        SedDeSangre() {
            super("sed_de_sangre", "Sed de Sangre", "Bajo 40% HP: +18% dano y cura 2 HP por kill.", RarezaCarta.EPICA, 1);
        }
        @Override public void onApply(Jugador j) { }
        @Override public void onKill(Jugador j, Enemigo e) {
            if (j.getVida() <= j.getVidaMaxima() * 0.4f) j.alterarVida(2);
        }
        @Override public void onAttack(Jugador j, float dx, float dy) {
            if (j.getVida() > j.getVidaMaxima() * 0.4f) return;
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 70f, null);
            if (e != null) e.recibirAtaqueDeJugador(Math.max(1, Math.round(j.getDanio() * 0.18f)), TextoFlotante.Tipo.CRITICO);
        }
    }

    static class RompeColosos extends ModificadorRoguelike {
        RompeColosos() {
            super("rompe_colosos", "Rompe Colosos", "+25% dano a elites y jefe. -8% al resto.", RarezaCarta.EPICA, 1);
        }
        @Override public void onAttack(Jugador j, float dx, float dy) {
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 90f, null);
            if (e == null) return;
            float k = (e.esElite() || e instanceof JefeBeta) ? 0.25f : -0.08f;
            int extra = Math.round(j.getDanio() * k);
            if (extra > 0) e.recibirAtaqueDeJugador(extra, TextoFlotante.Tipo.CRITICO);
            else if (extra < 0) { /* el -8% se siente como menos bono; no curamos al enemigo */ }
        }
    }

    static class PactoDelEclipse extends ModificadorRoguelike {
        private boolean noche;
        private boolean init;
        PactoDelEclipse() {
            super("pacto_del_eclipse", "Pacto del Eclipse", "De noche +12% dano y +8 SPD. De dia -5% dano.", RarezaCarta.LUNAR, 1);
        }
        @Override public void onApply(Jugador j) {
            j.sumarBonoDanio(-0.05f);
            noche = false;
            init = true;
        }
        @Override public void onUpdate(Jugador j, float delta) {
            if (!init) return;
            boolean n = j.getMundo().getGestorTiempo().esDeNoche();
            if (n == noche) return;
            if (noche) {
                j.sumarBonoDanio(-0.12f);
                j.alterarVelocidad(-8);
                j.sumarBonoDanio(-0.05f);
            } else {
                j.sumarBonoDanio(0.05f);
                j.sumarBonoDanio(0.12f);
                j.alterarVelocidad(8);
            }
            noche = n;
        }
    }

    static class ContraataqueEstelar extends ModificadorRoguelike {
        private boolean cargado;
        ContraataqueEstelar() {
            super("contraataque_estelar", "Contraataque Estelar", "Tras un parry, el proximo ataque lanza un tajo estelar (80% dano).", RarezaCarta.LUNAR, 1);
        }
        @Override public void onParry(Jugador j) { cargado = true; }
        @Override public void onAttack(Jugador j, float dx, float dy) {
            if (!cargado) return;
            cargado = false;
            Enemigo e = masCercano(j.getMundo().getEnemigos(), j.getCentroX(), j.getCentroY(), 110f, null);
            if (e == null) return;
            int d = Math.max(1, Math.round(j.getDanio() * 0.8f));
            j.getMundo().crearRayo(j.getCentroX(), j.getCentroY(), e.getCentroX(), e.getCentroY(), Color.GOLD);
            e.recibirAtaqueDeJugador(d, TextoFlotante.Tipo.CRITICO);
        }
    }

    static class MagnetoAstral extends ModificadorRoguelike {
        private float cdHeal;
        MagnetoAstral() {
            super("magneto_astral", "Magneto Astral", "+80 radio de iman. Recoger un orbe cura 1 HP (1/s).", RarezaCarta.LUNAR, 1);
        }
        @Override public void onApply(Jugador j) { j.aumentarRadioIman(80f); }
        @Override public void onUpdate(Jugador j, float delta) {
            if (cdHeal > 0f) cdHeal -= delta;
        }
        @Override public void onKill(Jugador j, Enemigo e) {
            if (cdHeal > 0f) return;
            j.alterarVida(1);
            cdHeal = 1f;
        }
    }

    static class VoragineIgnea extends ModificadorRoguelike {
        VoragineIgnea() {
            super("voragine_ignea", "Voragine Ignea",
                "Giro de Fuego: +15% radio y +10% dano.", RarezaCarta.COMUN, 2);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneGiroFuego(); }
        @Override public void onApply(Jugador j) { j.mejorarGiro(1.15f, 1.10f); }
    }

    static class EstelaArdiente extends ModificadorRoguelike {
        EstelaArdiente() {
            super("estela_ardiente", "Estela Ardiente",
                "Giro de Fuego deja 2 brasas extra.", RarezaCarta.RARA, 2);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneGiroFuego(); }
        @Override public void onGiroFuego(Jugador j) {
            IMundoJuego m = j.getMundo();
            if (m == null) return;
            int d = Math.max(1, Math.round(j.getDanio() * 0.18f));
            m.crearZonaFuego(j.getCentroX() + 22f, j.getY() + 6f, 16f, 2.2f, d);
            m.crearZonaFuego(j.getCentroX() - 22f, j.getY() + 6f, 16f, 2.2f, d);
        }
    }

    static class DanzaSolar extends ModificadorRoguelike {
        DanzaSolar() {
            super("danza_solar", "Danza Solar",
                "-18% CD de Giro de Fuego. Al usarlo curas 3 HP.", RarezaCarta.EPICA, 1);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneGiroFuego(); }
        @Override public void onApply(Jugador j) { j.escalarCooldownGiro(0.82f); }
        @Override public void onGiroFuego(Jugador j) { j.alterarVida(3); }
    }

    static class FiloEncadenado extends ModificadorRoguelike {
        FiloEncadenado() {
            super("filo_encadenado", "Filo Encadenado",
                "Estocada: +10% dano y +12 alcance.", RarezaCarta.COMUN, 2);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneEstocada(); }
        @Override public void onApply(Jugador j) { j.mejorarEstocada(1.10f, 12f); }
    }

    static class SedDelDuelo extends ModificadorRoguelike {
        SedDelDuelo() {
            super("sed_del_duelo", "Sed del Duelo",
                "Si la Estocada mata, recuperas 35% del CD.", RarezaCarta.RARA, 2);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneEstocada(); }
        @Override public void onEstocadaHit(Jugador j, Enemigo e, boolean mato) {
            if (mato) j.reducirCooldownEstocada(0.35f);
        }
    }

    static class EjecucionFria extends ModificadorRoguelike {
        EjecucionFria() {
            super("ejecucion_fria", "Ejecucion Fria",
                "La Estocada hace +70% dano y aturde 0.6s.", RarezaCarta.EPICA, 1);
        }
        @Override public boolean disponiblePara(Jugador j) { return j.tieneEstocada(); }
        @Override public void onApply(Jugador j) { j.setBonoUltimoEstocada(0.70f); }
    }
}
