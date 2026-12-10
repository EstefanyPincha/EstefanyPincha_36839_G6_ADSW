package ec.trofeossanchez.sgc.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Utilidades de formato usadas por vistas y reportes (máscara dd/mm/aaaa, moneda). */
public final class Formato {

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private Formato() {
    }

    public static String fecha(LocalDate f) {
        return f == null ? "—" : FECHA.format(f);
    }

    public static String fechaHora(LocalDateTime f) {
        return f == null ? "—" : FECHA_HORA.format(f);
    }

    /** Formato yyyy-MM-dd para los campos input type=date. */
    public static String iso(LocalDate f) {
        return f == null ? "" : ISO.format(f);
    }

    public static LocalDate parseIso(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), ISO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Moneda con formato local: $ 1.240,00 */
    public static String moneda(BigDecimal valor) {
        if (valor == null) {
            return "—";
        }
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setDecimalSeparator(',');
        s.setGroupingSeparator('.');
        return "$ " + new DecimalFormat("#,##0.00", s).format(valor);
    }
}
