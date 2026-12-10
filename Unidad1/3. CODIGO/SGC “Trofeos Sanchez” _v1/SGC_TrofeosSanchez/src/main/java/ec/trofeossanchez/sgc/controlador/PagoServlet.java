package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Pago;
import ec.trofeossanchez.sgc.servicio.FacturaServicio;
import ec.trofeossanchez.sgc.servicio.PagoServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import ec.trofeossanchez.sgc.util.AlmacenArchivos;
import ec.trofeossanchez.sgc.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Módulo Pagos: registrar (RF-PAG-01), filtrar (RF-PAG-02) y panel (RF-PAG-03). */
@WebServlet(name = "PagoServlet", urlPatterns = {"/app/pagos"})
@MultipartConfig(maxFileSize = AlmacenArchivos.TAMANIO_MAXIMO, maxRequestSize = AlmacenArchivos.TAMANIO_MAXIMO + 1024 * 1024)
public class PagoServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer evidencia = entero(req.getParameter("evidencia"));
            if (evidencia != null) {
                enviarArchivo(resp, mediador().pagos().archivoEvidencia(evidencia));
                return;
            }
            Pago form = new Pago();
            form.setIdFactura(entero(req.getParameter("factura")) == null ? 0 : entero(req.getParameter("factura")));
            form.setFechaPago(LocalDate.now());
            mostrarListado(req, resp, form);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar pagos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.getParts(); // fuerza la lectura del formulario multipart
        } catch (IllegalStateException e) { // archivo mayor al límite de @MultipartConfig
            flash(req, "error", "La evidencia supera el tamaño máximo de 5 MB.");
            redirigir(req, resp, req.getServletPath());
            return;
        }
        Pago p = new Pago();
        Integer fac = entero(req.getParameter("factura"));
        p.setIdFactura(fac == null ? 0 : fac);
        p.setMonto(decimal(req.getParameter("monto")));
        p.setFechaPago(Formato.parseIso(req.getParameter("fechaPago")));
        p.setFormaPago(req.getParameter("formaPago"));
        p.setNumTransferencia(req.getParameter("numTransferencia"));
        p.setNumDocumento(req.getParameter("numDocumento"));
        p.setNumCheque(req.getParameter("numCheque"));
        try {
            mediador().pagos().registrar(p, archivo(req, "evidencia"), usuarioSesion(req));
            flash(req, "ok", "Pago de " + Formato.moneda(p.getMonto()) + " registrado. El saldo de la factura se actualizó.");
            redirigir(req, resp, "/app/pagos");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("montoIngresado", req.getParameter("monto"));
            try {
                mostrarListado(req, resp, p);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
        } catch (IllegalStateException e) {
            flash(req, "error", "La evidencia supera el tamaño máximo de 5 MB.");
            redirigir(req, resp, "/app/pagos");
        } catch (SQLException e) {
            throw new ServletException("Error al registrar el pago", e);
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp, Pago form)
            throws SQLException, ServletException, IOException {
        MediadorSGC m = mediador();
        FiltroConsulta f = leerFiltro(req);
        String error = f.validar();
        List<Pago> pagos = List.of();
        if (error != null) {
            req.setAttribute("error", error);
        } else {
            pagos = m.pagos().consultar(f);
        }
        req.setAttribute("pagos", pagos);
        req.setAttribute("resumen", m.pagos().resumen(pagos, f));
        req.setAttribute("proveedores", m.todosLosProveedores());
        req.setAttribute("filtro", f);
        req.setAttribute("estados", FacturaServicio.ESTADOS);
        if (puedeEditar(req)) {
            req.setAttribute("facturasPorPagar", m.pagos().facturasPorPagar());
            req.setAttribute("formasPago", PagoServicio.FORMAS_PAGO);
            req.setAttribute("hoyIso", Formato.iso(LocalDate.now()));
            req.setAttribute("form", form);
        }
        mostrar(req, resp, "pagos");
    }
}
