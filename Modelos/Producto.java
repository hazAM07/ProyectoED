package Modelos;
public class Producto {

    public final String id;
    public String nombre;
    public String categoria;
    public double atributo;

    public Producto(String id, String nombre, String categoria, double atributo) {
      this.id = id;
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

    public String getId() {
        return id;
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
