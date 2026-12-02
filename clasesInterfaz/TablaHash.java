package clasesInterfaz;
import Modelos.Nodo;
import Modelos.PrimoUtil;
import Modelos.Producto;

public class TablaHash {

  private final Nodo[] tabla;
  private final int capacidad;
  private int tamano;
  private long colisiones;

  public TablaHash(int maxItemsEsperados) {
    this.capacidad = PrimoUtil.primoMasCercano((int) Math.ceil(maxItemsEsperados * 1.33));
    this.tabla = new Nodo[this.capacidad];
    this.tamano = 0;
    this.colisiones = 0;
  }

  // Función hash polinómica propia (base 31)
  public int funcionHash(String clave) {
    long hash = 0;
    int base = 31;
    for (int i = 0; i < clave.length(); i++) {
      hash = (hash * base + clave.charAt(i)) % capacidad;
    }
    return (int) (hash % capacidad);
  }

  public boolean insertar(Producto p) {
    if (p == null || p.id == null) return false;
    int idx = funcionHash(p.id);
    Nodo actual = tabla[idx];

    // Si ya existe la clave, no duplicamos como nuevo registro
    while (actual != null) {
      if (actual.data.id.equals(p.id)) {
        return false;
      }
      actual = actual.siguiente;
    }

    // Si el cubículo ya tenía elementos, registramos colisión
    if (tabla[idx] != null) {
      colisiones++;
    }

    tabla[idx] = new Nodo(p, tabla[idx]);
    tamano++;
    return true;
  }

  public Producto buscar(String id) {
    int idx = funcionHash(id);
    Nodo actual = tabla[idx];
    while (actual != null) {
      if (actual.data.id.equals(id)) {
        return actual.data;
      }
      actual = actual.siguiente;
    }
    return null;
  }

  public boolean actualizar(String id, String nombre, String categoria, double atributo) {
    Producto p = buscar(id);
    if (p == null) return false;
    p.nombre = nombre;
    p.categoria = categoria;
    p.atributo = atributo;
    return true;
  }

  public boolean eliminar(String id) {
    int idx = funcionHash(id);
    Nodo actual = tabla[idx];
    Nodo anterior = null;

    while (actual != null) {
      if (actual.data.id.equals(id)) {
        if (anterior == null) {
          tabla[idx] = actual.siguiente;
        } else {
          anterior.siguiente = actual.siguiente;
        }
        tamano--;
        return true;
      }
      anterior = actual;
      actual = actual.siguiente;
    }
    return false;
  }

  public double factorCarga() {
    return (double) tamano / capacidad;
  }

  public long getColisiones() {
    return colisiones;
  }

  public int getCapacidad() {
    return capacidad;
  }

  public int getTamano() {
    return tamano;
  }
}
