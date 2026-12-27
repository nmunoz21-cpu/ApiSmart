package cl.apismart.vista;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Formato {
    private static final Locale CHILE = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss", CHILE)
            .withZone(ZoneId.of("America/Santiago"));
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss", CHILE)
            .withZone(ZoneId.of("America/Santiago"));

    private Formato() {}

    static String numero(Double valor) {
        if (valor == null || !Double.isFinite(valor)) return "—";
        NumberFormat formato = NumberFormat.getNumberInstance(CHILE);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }

    static String fecha(Instant instante) { return FECHA.format(instante); }
    static String hora(Instant instante) { return HORA.format(instante); }
}
