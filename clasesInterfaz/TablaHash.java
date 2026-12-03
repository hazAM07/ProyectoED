package clasesInterfaz;

import java.util.ArrayList;
import java.util.List;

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
    if (p == null || p.getNombre() == null || p.getNombre().isEmpty())
      return false;
    int idx = funcionHash(p.getNombre());
    Nodo actual = tabla[idx];

    // Si ya existe la clave, no duplicamos como nuevo registro
    while (actual != null) {
      if (actual.data.getNombre().equals(p.getNombre())) {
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

  public Producto buscar(String nombre) {
    if (nombre == null || nombre.isEmpty())
      return null;
    int idx = funcionHash(nombre);
    Nodo actual = tabla[idx];
    while (actual != null) {
      if (actual.getData().getNombre().equals(nombre)) {
        return actual.getData();
      }
      actual = actual.getSiguiente();
    }
    return null;
  }

  public boolean actualizar(String nombre, String nombreNuevo, String categoria, double atributo) {
    if (nombre == null || nombreNuevo == null || nombreNuevo.isEmpty())
      return false;
    Producto p = buscar(nombre);
    if (p == null)
      return false;

    if (nombre.equals(nombreNuevo)) {
      p.setCategoria(categoria);
      p.setAtributo(atributo);
      return true;
    }

    // Si cambia el nombre (la clave hash), reubicamos el producto para mantener el índice válido
    if (buscar(nombreNuevo) != null)
      return false;
    eliminar(nombre);
    return insertar(new Producto(nombreNuevo, categoria, atributo));
  }

  public boolean eliminar(String nombre) {
    if (nombre == null || nombre.isEmpty())
      return false;
    int idx = funcionHash(nombre);
    Nodo actual = tabla[idx];
    Nodo anterior = null;

    while (actual != null) {
      if (actual.getData().getNombre().equals(nombre)) {
        if (anterior == null) {
          tabla[idx] = actual.getSiguiente();
        } else {
          anterior.setSiguiente(actual.getSiguiente());
        }
        tamano--;
        return true;
      }
      anterior = actual;
      actual = actual.getSiguiente();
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

  public List<Producto> obtenerTodos() {
    List<Producto> listaP = new ArrayList<>();
    for (Nodo nodoAct : tabla) {
      Nodo actual = nodoAct;
      while (actual != null) {
        listaP.add(actual.getData());
        actual = actual.getSiguiente();
      }
    }
    return listaP;
  }

  public String obtenerEstadoTabla() {
    int ocupados = 0;
    for (Nodo nodo : tabla) {
      if (nodo != null) {
        ocupados++;
      }
    }

    StringBuilder sb = new StringBuilder();
    sb.append("=== ESTADO DE LA TABLA HASH ===\n");
    sb.append(String.format(
        "Capacidad: %d cubículos | Elementos: %d | Factor de carga: %.2f%% | Colisiones: %d%n",
        capacidad, tamano, factorCarga() * 100.0, colisiones));
    sb.append(String.format(
        "Cubículos ocupados: %d | Cubículos vacíos: %d%n",
        ocupados, capacidad - ocupados));
    sb.append("------------------------------------------------------------\n");

    for (int i = 0; i < capacidad; i++) {
      sb.append(String.format("[%02d] -> ", i));
      Nodo actual = tabla[i];
      if (actual == null) {
        sb.append("(vacío)");
      } else {
        while (actual != null) {
          Producto p = actual.getData();
          sb.append(String.format("[%s | %s | $%.2f]", p.getNombre(), p.getCategoria(), p.getAtributo()));
          actual = actual.getSiguiente();
          if (actual != null) {
            sb.append(" -> ");
          }
        }
        sb.append(" -> null");
      }
      sb.append('\n');
    }
    return sb.toString();
  }
}
