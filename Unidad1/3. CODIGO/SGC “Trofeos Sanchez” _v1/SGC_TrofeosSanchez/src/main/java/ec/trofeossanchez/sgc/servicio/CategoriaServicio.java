package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.CategoriaDAO;
import ec.trofeossanchez.sgc.iterador.ColeccionCategorias;
import ec.trofeossanchez.sgc.iterador.ResumenCategorias;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Categoria;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Colega "Categorías": registrar, modificar, filtrar, panel de control,
 * inactivar y eliminar (RF-CAT-01 a RF-CAT-06).
 * <ul>
 *   <li><b>Iterator</b>: el panel se calcula recorriendo {@link ColeccionCategorias}.</li>
 *   <li><b>Mediator</b>: pregunta al mediador si la categoría tiene proveedores
 *       o productos; no conoce a esos módulos.</li>
 * </ul>
 */
public class CategoriaServicio extends ServicioBase {

    public static final String MSG_BLOQUEO_INACTIVAR =
            "No se puede inactivar una categoría con proveedores o productos activos";

    private final CategoriaDAO categoriaDAO;

    public CategoriaServicio(MediadorSGC mediador, ConexionBD conexionBD, CategoriaDAO categoriaDAO) {
        super(mediador, conexionBD);
        this.categoriaDAO = categoriaDAO;
    }

    /** RF-CAT-03: filtros por nombre (parcial) y estado. */
    public ColeccionCategorias consultar(FiltroConsulta filtro) throws SQLException {
        return new ColeccionCategorias(categoriaDAO.listar(filtro));
    }

    /** RF-CAT-04: métricas de las categorías filtradas. */
    public ResumenCategorias resumen(ColeccionCategorias coleccion) {
        return ResumenCategorias.calcular(coleccion);
    }

    public Categoria buscar(int id) throws SQLException {
        return categoriaDAO.buscarPorId(id);
    }

    public List<Categoria> todas() throws SQLException {
        return categoriaDAO.listar(new FiltroConsulta());
    }

    public List<Categoria> activas() throws SQLException {
        return categoriaDAO.listarActivas();
    }

    public boolean estaActiva(Connection c, int id) throws SQLException {
        return categoriaDAO.estaActiva(c, id);
    }

    /** Registra la categoría y devuelve el código generado automáticamente. */
    public String registrar(String nombre, Usuario actor) throws ValidacionException, SQLException {
        String limpio = nombreValido(nombre);
        String codigo = enTransaccion(c -> {
            if (categoriaDAO.existeNombre(c, limpio, 0)) {
                throw new ValidacionException("La categoría ya existe");
            }
            return categoriaDAO.insertar(c, limpio);
        });
        notificar(Evento.CATEGORIA_REGISTRADA, actor, codigo + " · " + limpio);
        return codigo;
    }

    /** RF-CAT-02: solo cambia el nombre; el código generado no es editable. */
    public void modificar(int id, String nombre, Usuario actor) throws ValidacionException, SQLException {
        String limpio = nombreValido(nombre);
        Categoria anterior = enTransaccion(c -> {
            Categoria actual = existente(c, id);
            if (categoriaDAO.existeNombre(c, limpio, id)) {
                throw new ValidacionException("La categoría ya existe");
            }
            categoriaDAO.actualizarNombre(c, id, limpio);
            return actual;
        });
        notificar(Evento.CATEGORIA_MODIFICADA, actor,
                anterior.getCodigo() + " · " + anterior.getNombre() + " → " + limpio);
    }

    /** RF-CAT-05: baja lógica, solo sin proveedores ni productos activos. */
    public void inactivar(int id, Usuario actor) throws ValidacionException, SQLException {
        Categoria cat = enTransaccion(c -> {
            Categoria actual = existente(c, id);
            if (!actual.isActivo()) {
                throw new ValidacionException("La categoría ya se encuentra inactiva.");
            }
            if (mediador.proveedoresDeCategoria(c, id, true) > 0 || mediador.productosDeCategoria(c, id, true) > 0) {
                throw new ValidacionException(MSG_BLOQUEO_INACTIVAR);
            }
            categoriaDAO.inactivar(c, id);
            return actual;
        });
        notificar(Evento.CATEGORIA_INACTIVADA, actor, cat.getCodigo() + " · " + cat.getNombre());
    }

    /** RF-CAT-06: baja física, solo sin proveedores ni productos (activos o históricos) y con confirmación. */
    public void eliminar(int id, boolean confirmado, Usuario actor) throws ValidacionException, SQLException {
        if (!confirmado) {
            throw new ValidacionException("Confirme la eliminación: es permanente y no se puede deshacer.");
        }
        Categoria cat = enTransaccion(c -> {
            Categoria actual = existente(c, id);
            int proveedores = mediador.proveedoresDeCategoria(c, id, false);
            int productos = mediador.productosDeCategoria(c, id, false);
            if (proveedores > 0 || productos > 0) {
                throw new ValidacionException("No se puede eliminar la categoría: existen registros asociados ("
                        + proveedores + " proveedor/es y " + productos + " producto/s, activos o históricos).");
            }
            categoriaDAO.eliminar(c, id);
            return actual;
        });
        notificar(Evento.CATEGORIA_ELIMINADA, actor, cat.getCodigo() + " · " + cat.getNombre());
    }

    private Categoria existente(Connection c, int id) throws ValidacionException, SQLException {
        Categoria cat = categoriaDAO.buscarPorId(c, id);
        if (cat == null) {
            throw new ValidacionException("La categoría no existe.");
        }
        return cat;
    }

    private static String nombreValido(String nombre) throws ValidacionException {
        String limpio = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 3 || limpio.length() > 30) {
            throw new ValidacionException("Longitud inválida: el nombre de la categoría debe tener entre 3 y 30 caracteres.");
        }
        return limpio;
    }
}
