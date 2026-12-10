package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.iterador.ColeccionFacturas;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.DetalleFactura;
import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.servicio.FacturaServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import ec.trofeossanchez.sgc.util.AlmacenArchivos;
import ec.trofeossanchez.sgc.util.ArchivoAdjunto;
import ec.trofeossanchez.sgc.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Módulo Facturas: registrar (RF-FAC-01), modificar (RF-FAC-02), filtrar
 * (RF-FAC-03) y panel de control (RF-FAC-04).
 */
@WebServlet(name = "FacturaServlet", urlPatterns = {"/app/facturas"})
@MultipartConfig(maxFileSize = AlmacenArchivos.TAMANIO_MAXIMO, maxRequestSize = AlmacenArchivos.TAMANIO_MAXIMO + 1024 * 1024)
public class FacturaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        MediadorSGC m = mediador();
        try {
            Integer pdf = entero(req.getParameter("pdf"));
            if (pdf != null) {
                enviarArchivo(resp, m.facturas().archivoPdf(pdf));
                return;
            }
            Integer editar = entero(req.getParameter("editar"));
            if (puedeEditar(req) && (editar != null || req.getParameter("nuevo") != null)) {
                Factura f = editar == null ? null : m.facturas().buscar(editar);
                if (editar != null && f == null) {
                    flash(req, "error", "La factura solicitada no existe.");
                    redirigir(req, resp, "/app/facturas");
                    return;
                }
                mostrarFormulario(req, resp, f == null ? new Factura() : f, f != null);
                return;
            }
            mostrarListado(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar facturas", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.getParts(); // fuerza la lectura del formulario multipart
        } catch (IllegalStateException e) { // archivo mayor al límite de @MultipartConfig
            flash(req, "error", "El PDF supera el tamaño máximo de 5 MB.");
            redirigir(req, resp, req.getServletPath());
            return;
        }
        boolean modificar = "modificar".equals(req.getParameter("accion"));
        Factura f = leerFormulario(req);
        try {
            ArchivoAdjunto pdf = archivo(req, "pdf");
            if (modificar) {
                mediador().facturas().modificar(f, pdf, usuarioSesion(req));
                flash(req, "ok", "Factura " + f.getNumero() + " modificada correctamente.");
            } else {
                mediador().facturas().registrar(f, pdf, usuarioSesion(req));
                flash(req, "ok", "Factura " + f.getNumero() + " registrada. Total " + Formato.moneda(f.getTotal()) + ".");
            }
            redirigir(req, resp, "/app/facturas");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            try {
                if (modificar) {
                    Factura original = mediador().facturas().buscar(f.getId());
                    if (original != null) {
                        f.setPagado(original.getPagado());
                        f.setPdfRuta(original.getPdfRuta());
                    }
                }
                mostrarFormulario(req, resp, f, modificar);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
        } catch (IllegalStateException e) { // archivo mayor al límite de @MultipartConfig
            flash(req, "error", "El PDF supera el tamaño máximo de 5 MB.");
            redirigir(req, resp, "/app/facturas");
        } catch (SQLException e) {
            throw new ServletException("Error al guardar la factura", e);
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        FiltroConsulta f = leerFiltro(req);
        String error = f.validar();
        ColeccionFacturas facturas;
        if (error != null) {
            req.setAttribute("error", error);
            facturas = new ColeccionFacturas(java.util.List.of());
        } else {
            facturas = mediador().facturas().consultar(f);        // filtro por estado con Iterator
        }
        req.setAttribute("facturas", facturas);
        req.setAttribute("resumen", mediador().facturas().resumen(facturas)); // panel con Iterator
        req.setAttribute("proveedores", mediador().todosLosProveedores());
        req.setAttribute("filtro", f);
        req.setAttribute("estados", FacturaServicio.ESTADOS);
        mostrar(req, resp, "facturas");
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Factura f, boolean edicion)
            throws SQLException, ServletException, IOException {
        LocalDate hoy = LocalDate.now();
        req.setAttribute("form", f);
        req.setAttribute("modoEdicion", edicion);
        req.setAttribute("proveedores", mediador().proveedoresActivos());
        req.setAttribute("productos", mediador().productosActivos());
        req.setAttribute("fechaMin", Formato.iso(hoy.minusDays(FacturaServicio.DIAS_ATRAS_PERMITIDOS)));
        req.setAttribute("fechaMax", Formato.iso(hoy));
        req.setAttribute("msgBloqueo", FacturaServicio.MSG_BLOQUEO_PAGOS);
        mostrar(req, resp, "factura-form");
    }

    private static Factura leerFormulario(HttpServletRequest req) {
        Factura f = new Factura();
        Integer id = entero(req.getParameter("id"));
        f.setId(id == null ? 0 : id);
        f.setNumero(req.getParameter("numero"));
        f.setFechaEmision(Formato.parseIso(req.getParameter("fechaEmision")));
        f.setFechaVencimiento(Formato.parseIso(req.getParameter("fechaVencimiento")));
        Integer prov = entero(req.getParameter("proveedor"));
        f.setIdProveedor(prov == null ? 0 : prov);
        String[] productos = req.getParameterValues("producto");
        String[] cantidades = req.getParameterValues("cantidad");
        String[] precios = req.getParameterValues("precio");
        if (productos != null) {
            for (int i = 0; i < productos.length; i++) {
                String cant = cantidades != null && i < cantidades.length ? cantidades[i] : null;
                String prec = precios != null && i < precios.length ? precios[i] : null;
                if (entero(productos[i]) == null && (cant == null || cant.isBlank()) && (prec == null || prec.isBlank())) {
                    continue; // fila vacía
                }
                DetalleFactura d = new DetalleFactura();
                Integer idProd = entero(productos[i]);
                d.setIdProducto(idProd == null ? 0 : idProd);
                Integer c = entero(cant);
                d.setCantidad(c == null ? 0 : c);
                BigDecimal p = decimal(prec);
                d.setPrecioUnitario(p);
                f.getDetalles().add(d);
            }
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleFactura d : f.getDetalles()) {
            total = total.add(d.getSubtotal());
        }
        f.setTotal(total);
        return f;
    }
}
