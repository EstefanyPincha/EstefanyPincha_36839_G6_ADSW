package ec.trofeossanchez.sgc.modelo;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Roles del sistema y su matriz de permisos (RF-SIS-06 / RNF-01).
 * <ul>
 *   <li>Administrador: solo Administrar Sistema.</li>
 *   <li>Analista de Compras: Facturas, Proveedores, Pagos, Productos y Categoría
 *       (registro y consulta).</li>
 *   <li>Gerente General: Facturas, Proveedores, Pagos y Productos en consulta.
 *       Sin acceso a Categoría. Es el único que exporta reportes.</li>
 *   <li>Todos: su propio perfil (RF-SIS-04).</li>
 * </ul>
 */
public enum Rol {
    ADMINISTRADOR(1, "Administrador", "Gestión de cuentas", false,
            EnumSet.of(Modulo.USUARIOS, Modulo.BITACORA, Modulo.PERFIL)),
    ANALISTA(2, "Analista de Compras", "Registro / consulta", true,
            EnumSet.of(Modulo.INICIO, Modulo.FACTURAS, Modulo.PROVEEDORES, Modulo.PAGOS,
                    Modulo.PRODUCTOS, Modulo.CATEGORIAS, Modulo.PERFIL)),
    GERENTE(3, "Gerente General", "Consulta", false,
            EnumSet.of(Modulo.INICIO, Modulo.FACTURAS, Modulo.PROVEEDORES, Modulo.PAGOS,
                    Modulo.PRODUCTOS, Modulo.PERFIL));

    private final int id;
    private final String nombre;
    private final String modo;
    private final boolean puedeEditar;
    private final Set<Modulo> modulos;

    Rol(int id, String nombre, String modo, boolean puedeEditar, Set<Modulo> modulos) {
        this.id = id;
        this.nombre = nombre;
        this.modo = modo;
        this.puedeEditar = puedeEditar;
        this.modulos = Collections.unmodifiableSet(modulos);
    }

    public boolean puedeAcceder(Modulo modulo) {
        return modulo != null && modulos.contains(modulo);
    }

    /** Módulos visibles en el menú lateral para este rol. */
    public List<Modulo> getModulosMenu() {
        return modulos.stream().filter(Modulo::isEnMenu).toList();
    }

    /** Página a la que se redirige tras iniciar sesión. */
    public String getPaginaInicio() {
        return this == ADMINISTRADOR ? Modulo.USUARIOS.getRuta() : Modulo.INICIO.getRuta();
    }

    public static Rol desdeId(int id) {
        for (Rol r : values()) {
            if (r.id == id) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + id);
    }

    /** RF-PROD-03 / RF-REP-05: la exportación es exclusiva del Gerente General. */
    public boolean isPuedeExportar() { return this == GERENTE; }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getModo() { return modo; }
    public boolean isPuedeEditar() { return puedeEditar; }
    public String getCodigo() { return name(); }
}
