package clasesInterfaz;

public class Producto {

    public String nombre;
    public String categoria;
    public double atributo;

    public Producto(String nombre, String categoria, double atributo) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.atributo = atributo;
    }

    public double getAtributo() {
        return atributo;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setAtributo(double atributo) {
        this.atributo = atributo;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
