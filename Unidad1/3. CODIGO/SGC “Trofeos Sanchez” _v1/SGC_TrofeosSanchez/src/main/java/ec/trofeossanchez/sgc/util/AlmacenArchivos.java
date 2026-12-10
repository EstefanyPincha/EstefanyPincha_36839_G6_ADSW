package ec.trofeossanchez.sgc.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Guarda los archivos adjuntos (PDF de facturas y evidencias de pago) en una
 * carpeta del servidor. Solo se almacenan como respaldo: el sistema no lee
 * ni extrae su contenido (RF-FAC-01 CA-05, RF-PAG-01 CA-05).
 */
public class AlmacenArchivos {

    public static final long TAMANIO_MAXIMO = 5L * 1024 * 1024; // 5 MB

    private final Path raiz;

    public AlmacenArchivos(String carpeta) {
        this.raiz = Paths.get(carpeta).toAbsolutePath().normalize();
    }

    /** Guarda el archivo y devuelve su ruta relativa (la que se registra en la BD). */
    public String guardar(String subcarpeta, String prefijo, ArchivoAdjunto archivo) {
        String nombre = prefijo + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + archivo.extension();
        Path destino = raiz.resolve(subcarpeta).resolve(nombre);
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, archivo.datos());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el archivo adjunto", e);
        }
        return subcarpeta + "/" + nombre;
    }

    /** Resuelve una ruta guardada, impidiendo salir de la carpeta raíz. */
    public Path resolver(String rutaRelativa) {
        if (rutaRelativa == null) {
            return null;
        }
        Path p = raiz.resolve(rutaRelativa).normalize();
        return p.startsWith(raiz) && Files.isRegularFile(p) ? p : null;
    }

    public void eliminar(String rutaRelativa) {
        Path p = resolver(rutaRelativa);
        if (p != null) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignorada) {
                // Archivo huérfano: no afecta la integridad de los datos
            }
        }
    }
}
