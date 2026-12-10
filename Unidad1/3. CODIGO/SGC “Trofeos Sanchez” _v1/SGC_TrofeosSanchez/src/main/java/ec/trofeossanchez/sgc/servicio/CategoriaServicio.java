package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.CategoriaDAO;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Categoria;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Colega "Categorías": registrar (RF-CAT-01) y filtrar (RF-CAT-03). */
public class CategoriaServicio extends ServicioBase {

    private final CategoriaDAO categoriaDAO;

    public CategoriaServicio(MediadorSGC mediador, ConexionBD conexionBD, CategoriaDAO categoriaDAO) {
        super(mediador, conexionBD);
        this.categoriaDAO = categoriaDAO;
    }

    public List<Categoria> listar(FiltroConsulta filtro) throws SQLException {
        return categoriaDAO.listar(filtro);
    }

    public List<Categoria> activas() throws SQLException {
        return categoriaDAO.listarActivas();
    }

    public boolean estaActiva(Connection c, int id) throws SQLException {
        return categoriaDAO.estaActiva(c, id);
    }

    /** Registra la categoría y devuelve el código generado automáticamente. */
    public String registrar(String nombre, Usuario actor) throws ValidacionException, SQLException {
        String limpio = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 3 || limpio.length() > 30) {
            throw new ValidacionException("Longitud inválida: el nombre de la categoría debe tener entre 3 y 30 caracteres.");
        }
        String codigo = enTransaccion(c -> {
            if (categoriaDAO.existeNombre(c, limpio)) {
                throw new ValidacionException("La categoría ya existe");
            }
            return categoriaDAO.insertar(c, limpio);
        });
        notificar(Evento.CATEGORIA_REGISTRADA, actor, codigo + " · " + limpio);
        return codigo;
    }
}
