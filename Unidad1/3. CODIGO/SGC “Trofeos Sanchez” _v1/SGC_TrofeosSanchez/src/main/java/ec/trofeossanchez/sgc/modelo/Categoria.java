package ec.trofeossanchez.sgc.modelo;

/** Categoría compartida por proveedores y productos (RF-CAT). */
public class Categoria {

    private int id;
    private String codigo;
    private String nombre;
    private boolean activo;
    private int numProductos;
    private int numProveedores;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getNumProductos() { return numProductos; }
    public void setNumProductos(int numProductos) { this.numProductos = numProductos; }
    public int getNumProveedores() { return numProveedores; }
    public void setNumProveedores(int numProveedores) { this.numProveedores = numProveedores; }
}
