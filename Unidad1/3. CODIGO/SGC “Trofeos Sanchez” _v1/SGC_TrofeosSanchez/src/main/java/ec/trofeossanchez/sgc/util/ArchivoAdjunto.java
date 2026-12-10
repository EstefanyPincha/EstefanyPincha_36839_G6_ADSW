package ec.trofeossanchez.sgc.util;

/** Archivo subido desde un formulario (PDF de la factura o evidencia del pago). */
public record ArchivoAdjunto(String nombreOriginal, byte[] datos) {

    public boolean vacio() {
        return datos == null || datos.length == 0;
    }

    public boolean esPdf() {
        return empiezaCon(new byte[]{'%', 'P', 'D', 'F', '-'});
    }

    public boolean esPng() {
        return empiezaCon(new byte[]{(byte) 0x89, 'P', 'N', 'G'});
    }

    public boolean esJpg() {
        return empiezaCon(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
    }

    /** Extensión según el contenido real del archivo (no según el nombre). */
    public String extension() {
        return esPdf() ? "pdf" : esPng() ? "png" : esJpg() ? "jpg" : null;
    }

    private boolean empiezaCon(byte[] firma) {
        if (datos == null || datos.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (datos[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }
}
