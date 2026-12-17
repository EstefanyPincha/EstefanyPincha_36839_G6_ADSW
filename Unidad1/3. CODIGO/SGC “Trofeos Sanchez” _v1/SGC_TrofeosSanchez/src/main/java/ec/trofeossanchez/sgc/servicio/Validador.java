package ec.trofeossanchez.sgc.servicio;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Reglas de formato definidas en el SRS. */
public final class Validador {

    /** RF-SIS-01: 8 a 20 caracteres, al menos una mayúscula, una minúscula y un número. */
    private static final Pattern CLAVE = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,20}$");
    /** RF-SIS-04: formato usuario@dominio. */
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    /** Máscara 0XXXXXXXXX (10 dígitos). */
    private static final Pattern TELEFONO = Pattern.compile("^0\\d{9}$");
    /** Identificador de acceso: letras, números, punto o guion bajo. */
    private static final Pattern LOGIN = Pattern.compile("^[A-Za-z0-9._]{3,30}$");

    /** RF-FAC-01: NNN-NNN-NNNNNNNNN. */
    private static final Pattern NUM_FACTURA = Pattern.compile("^\\d{3}-\\d{3}-\\d{9}$");
    /** RF-PROD-01: AAA-NNNNN. */
    private static final Pattern COD_PRODUCTO = Pattern.compile("^[A-Z]{3}-\\d{5}$");
    private static final Pattern TRECE_DIGITOS = Pattern.compile("^\\d{13}$");

    public static final String MSG_CLAVE =
            "La contraseña debe tener de 8 a 20 caracteres, con al menos una mayúscula, una minúscula y un número.";

    private Validador() {
    }

    public static boolean claveValida(String s) { return s != null && CLAVE.matcher(s).matches(); }
    public static boolean correoValido(String s) { return s != null && CORREO.matcher(s).matches(); }
    public static boolean telefonoValido(String s) { return s != null && TELEFONO.matcher(s).matches(); }
    public static boolean loginValido(String s) { return s != null && LOGIN.matcher(s).matches(); }

    public static boolean numeroFacturaValido(String s) { return s != null && NUM_FACTURA.matcher(s).matches(); }
    public static boolean codigoProductoValido(String s) { return s != null && COD_PRODUCTO.matcher(s).matches(); }

    /** Valor monetario mayor a 0 con hasta 2 decimales (RF-PROD-01 CA-03, RF-PAG-01). */
    public static boolean montoValido(BigDecimal v) {
        return v != null && v.signum() > 0 && v.stripTrailingZeros().scale() <= 2;
    }

    /** Convierte texto a número aceptando coma o punto decimal; null si no es número. */
    public static BigDecimal numero(String s) {
        if (vacio(s)) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * RF-PROV-01: RUC de 13 dígitos validado con el algoritmo de dígito
     * verificador del SRI (persona natural, sociedad pública o privada).
     */
    public static boolean rucValido(String ruc) {
        if (ruc == null || !TRECE_DIGITOS.matcher(ruc).matches()) {
            return false;
        }
        int[] d = ruc.chars().map(ch -> ch - '0').toArray();
        int provincia = d[0] * 10 + d[1];
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) {
            return false;
        }
        int tercero = d[2];
        if (tercero < 6) {                                   // persona natural: módulo 10
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                int p = d[i] * (i % 2 == 0 ? 2 : 1);
                suma += p > 9 ? p - 9 : p;
            }
            int verificador = (10 - suma % 10) % 10;
            return verificador == d[9] && !ruc.endsWith("000");
        }
        if (tercero == 6) {                                  // sociedad pública: módulo 11
            int[] coef = {3, 2, 7, 6, 5, 4, 3, 2};
            int suma = 0;
            for (int i = 0; i < 8; i++) {
                suma += d[i] * coef[i];
            }
            int r = suma % 11;
            int verificador = r == 0 ? 0 : 11 - r;
            return verificador == d[8] && !ruc.endsWith("0000");
        }
        if (tercero == 9) {                                  // sociedad privada: módulo 11
            int[] coef = {4, 3, 2, 7, 6, 5, 4, 3, 2};
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                suma += d[i] * coef[i];
            }
            int r = suma % 11;
            int verificador = r == 0 ? 0 : 11 - r;
            return verificador == d[9] && !ruc.endsWith("000");
        }
        return false;
    }

    public static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    public static String limpiar(String s) {
        return s == null ? null : s.trim();
    }
}
