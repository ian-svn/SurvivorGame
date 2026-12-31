package io.github.package_game_survival.standards;

import com.badlogic.gdx.graphics.g2d.BitmapFont;

/**
 * La fuente bitmap actual solo incluye ASCII. Si un carácter (tildes, ñ, ¡) no existe en la fuente,
 * se reemplaza por su equivalente ASCII. Con una fuente completa el texto se muestra tal cual.
 */
public final class TextoCompatible {
    private TextoCompatible() {}

    private static final String ORIGEN = "áéíóúÁÉÍÓÚñÑüÜ";
    private static final String DESTINO = "aeiouAEIOUnNuU";

    private static boolean tieneGlifo(BitmapFont fuente, char c) {
        // hasGlyph() devuelve true cuando existe un glifo de reemplazo, así que se compara explícitamente.
        BitmapFont.Glyph g = fuente.getData().getGlyph(c);
        return g != null && g != fuente.getData().missingGlyph;
    }

    public static CharSequence adaptar(CharSequence texto, BitmapFont fuente) {
        if (texto == null || fuente == null) return texto;
        StringBuilder sb = null;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c < 128 || tieneGlifo(fuente, c)) {
                if (sb != null) sb.append(c);
                continue;
            }
            if (sb == null) sb = new StringBuilder(texto.length()).append(texto, 0, i);
            int idx = ORIGEN.indexOf(c);
            if (idx >= 0) sb.append(DESTINO.charAt(idx));
            else if (c == '¡' || c == '¿') { /* se omite */ }
            else if (c == '—' || c == '–') sb.append('-');
            else sb.append(c);
        }
        return sb == null ? texto : sb.toString();
    }
}
