package ec.trofeossanchez.sgc.modelo;

/** Proveedor de Trofeos Sánchez (RF-PROV). */
public class Proveedor {

    private int id;
    private String ruc;
    private String razonSocial;
    private String direccion;
    private String ciudad;
    private String telefono;
    private int idCategoria;
    private String categoria;
    private boolean activo;
    private int numFacturas;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getNumFacturas() { return numFacturas; }
    public void setNumFacturas(int numFacturas) { this.numFacturas = numFacturas; }
}
