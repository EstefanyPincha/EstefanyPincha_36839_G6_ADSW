package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.util.Formato;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Colega "Correo" (RF-SIS-03). Solo lo usa el mediador; ningún otro servicio
 * lo conoce.
 * <p>
 * Los mensajes salen por el servidor SMTP configurado en {@code db.properties}
 * ({@code correo.*}) o en las variables de entorno {@code SGC_CORREO_*}. Si no
 * hay servidor configurado, el correo se guarda como archivo de texto en la
 * carpeta de pruebas, para poder probar el flujo sin una cuenta real.
 * El envío se hace en segundo plano para no demorar la respuesta.
 */
public class CorreoServicio extends ServicioBase implements AutoCloseable {

    private static final Logger LOG = Logger.getLogger(CorreoServicio.class.getName());
    private static final String TIEMPO_MAXIMO_MS = "15000"; // RF-SIS-03: el enlace llega en 1 minuto como máximo

    private final ExecutorService cola = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SGC-Correo");
        t.setDaemon(true);
        return t;
    });
    private final Path carpetaPruebas;
    private final String urlAplicacion;
    private final String servidor;
    private final String puerto;
    private final String usuario;
    private final String clave;
    private final String remitente;

    public CorreoServicio(MediadorSGC mediador, ConexionBD conexionBD, Path carpetaPruebas) {
        super(mediador, conexionBD);
        this.carpetaPruebas = carpetaPruebas;
        this.urlAplicacion = conexionBD.getConfiguracion("app.url", "SGC_APP_URL",
                "http://localhost:8080/SGC_TrofeosSanchez");
        this.servidor = conexionBD.getConfiguracion("correo.servidor", "SGC_CORREO_SERVIDOR", "");
        this.puerto = conexionBD.getConfiguracion("correo.puerto", "SGC_CORREO_PUERTO", "587");
        this.usuario = conexionBD.getConfiguracion("correo.usuario", "SGC_CORREO_USUARIO", "");
        this.clave = conexionBD.getConfiguracion("correo.clave", "SGC_CORREO_CLAVE", "");
        this.remitente = conexionBD.getConfiguracion("correo.remitente", "SGC_CORREO_REMITENTE", usuario);
        if (servidor.isBlank()) {
            LOG.warning("SGC: sin servidor de correo (correo.servidor). Los mensajes se guardan en " + carpetaPruebas);
        }
    }

    /** RF-SIS-03 CA-01: enlace de restablecimiento. La URL base es fija, no se toma de la petición. */
    public void enviarEnlace(Usuario u, String token, int minutos) {
        enviar(u, "Restablecer su contraseña del SGC",
                "Hola, " + u.getNombre() + ":\n\n"
                + "Recibimos una solicitud para restablecer la contraseña de su cuenta '" + u.getUsuario() + "'.\n"
                + "Abra este enlace para definir una nueva contraseña:\n\n"
                + urlAplicacion + "/restablecer?token=" + token + "\n\n"
                + "El enlace es válido por " + minutos + " minutos y se puede usar una sola vez.\n"
                + "Si usted no lo solicitó, ignore este mensaje: su contraseña no cambiará.\n\n"
                + "SGC · Trofeos Sánchez");
    }

    /** RF-SIS-03 CA-03: confirmación del cambio. */
    public void enviarConfirmacion(Usuario u) {
        enviar(u, "Su contraseña del SGC fue cambiada",
                "Hola, " + u.getNombre() + ":\n\n"
                + "La contraseña de su cuenta '" + u.getUsuario() + "' se cambió el "
                + Formato.fechaHora(LocalDateTime.now()) + ".\n"
                + "Si usted no hizo este cambio, comuníquese de inmediato con el Administrador.\n\n"
                + "SGC · Trofeos Sánchez");
    }

    private void enviar(Usuario destinatario, String asunto, String cuerpo) {
        cola.execute(() -> {
            try {
                if (servidor.isBlank()) {
                    guardarComoArchivo(destinatario.getCorreo(), asunto, cuerpo);
                } else {
                    enviarPorSmtp(destinatario.getCorreo(), asunto, cuerpo);
                }
            } catch (MessagingException | IOException | RuntimeException e) {
                LOG.log(Level.SEVERE, "SGC: no se pudo enviar el correo '" + asunto + "'", e);
                notificar(Evento.CORREO_NO_ENVIADO, destinatario, asunto);
            }
        });
    }

    private void enviarPorSmtp(String para, String asunto, String cuerpo) throws MessagingException {
        boolean conAutenticacion = !usuario.isBlank();
        Properties p = new Properties();
        p.put("mail.smtp.host", servidor);
        p.put("mail.smtp.port", puerto);
        p.put("mail.smtp.auth", String.valueOf(conAutenticacion));
        p.put("mail.smtp.connectiontimeout", TIEMPO_MAXIMO_MS);
        p.put("mail.smtp.timeout", TIEMPO_MAXIMO_MS);
        p.put("mail.smtp.writetimeout", TIEMPO_MAXIMO_MS);
        if ("465".equals(puerto)) {
            p.put("mail.smtp.ssl.enable", "true");
        } else {
            p.put("mail.smtp.starttls.enable", "true");
            p.put("mail.smtp.starttls.required", String.valueOf(conAutenticacion)); // la clave nunca viaja sin cifrar
        }
        Session sesion = Session.getInstance(p, conAutenticacion ? new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, clave);
            }
        } : null);
        MimeMessage m = new MimeMessage(sesion);
        m.setFrom(new InternetAddress(remitente));
        m.setRecipient(Message.RecipientType.TO, new InternetAddress(para));
        m.setSubject(asunto, "UTF-8");
        m.setText(cuerpo, "UTF-8");
        Transport.send(m);
    }

    private void guardarComoArchivo(String para, String asunto, String cuerpo) throws IOException {
        Files.createDirectories(carpetaPruebas);
        String nombre = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + "_"
                + UUID.randomUUID().toString().substring(0, 6) + ".txt";
        Files.writeString(carpetaPruebas.resolve(nombre), "Para: " + para + "\nAsunto: " + asunto + "\n\n" + cuerpo + "\n");
    }

    /** Termina de enviar lo pendiente al detener la aplicación. */
    @Override
    public void close() {
        cola.shutdown();
    }
}
