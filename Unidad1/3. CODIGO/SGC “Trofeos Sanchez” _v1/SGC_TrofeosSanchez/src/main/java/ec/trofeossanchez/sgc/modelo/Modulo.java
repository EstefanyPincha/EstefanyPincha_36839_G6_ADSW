package ec.trofeossanchez.sgc.modelo;

/**
 * Módulos (pantallas) habilitados en el incremento actual, agrupados según los
 * bloques del diagrama de casos de uso de Nivel 0.
 */
public enum Modulo {
    // ---- Gestionar Compras ----
    INICIO("/app/inicio", "Inicio", "home", "GESTIONAR COMPRAS", true),
    FACTURAS("/app/facturas", "Facturas", "file-text", "GESTIONAR COMPRAS", true),
    PAGOS("/app/pagos", "Pagos", "credit-card", "GESTIONAR COMPRAS", true),
    PROVEEDORES("/app/proveedores", "Proveedores", "clipboard-list", "GESTIONAR COMPRAS", true),
    PRODUCTOS("/app/productos", "Productos", "package", "GESTIONAR COMPRAS", true),
    CATEGORIAS("/app/categorias", "Categorías", "tag", "GESTIONAR COMPRAS", true),
    // ---- Administrar Sistema ----
    /** Todo usuario autenticado (RF-SIS-04). Se abre desde el menú del usuario. */
    PERFIL("/app/perfil", "Mi perfil", "user", "ADMINISTRAR SISTEMA", false),
    USUARIOS("/app/usuarios", "Usuarios", "users", "ADMINISTRAR SISTEMA", true),
    BITACORA("/app/bitacora", "Bitácora", "scroll-text", "ADMINISTRAR SISTEMA", true);

    private final String ruta;
    private final String etiqueta;
    private final String icono;
    private final String bloque;
    private final boolean enMenu;

    Modulo(String ruta, String etiqueta, String icono, String bloque, boolean enMenu) {
        this.ruta = ruta;
        this.etiqueta = etiqueta;
        this.icono = icono;
        this.bloque = bloque;
        this.enMenu = enMenu;
    }

    /** Obtiene el módulo a partir de la ruta solicitada (servletPath). */
    public static Modulo desdeRuta(String servletPath) {
        if (servletPath == null) {
            return null;
        }
        for (Modulo m : values()) {
            if (servletPath.equals(m.ruta) || servletPath.startsWith(m.ruta + "/")) {
                return m;
            }
        }
        return null;
    }

    public String getRuta() { return ruta; }
    public String getEtiqueta() { return etiqueta; }
    public String getIcono() { return icono; }
    public String getBloque() { return bloque; }
    public boolean isEnMenu() { return enMenu; }
    public String getNombre() { return name(); }
    /** Módulos del bloque Gestionar Compras (en ellos solo el Analista registra o modifica). */
    public boolean isCompras() { return "GESTIONAR COMPRAS".equals(bloque) && this != INICIO; }
}
