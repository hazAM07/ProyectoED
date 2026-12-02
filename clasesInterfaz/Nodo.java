package clasesInterfaz;

public class Nodo {
    Producto data;
    Nodo siguiente;

    public Nodo(Producto data, Nodo siguiente) {
        this.data = data;
        this.siguiente = siguiente;
    }

    public Producto getData() {
        return data;
    }

    public Nodo getSiguiente() {
        return siguiente;
    }

    public void setData(Producto data) {
        this.data = data;
    }

    public void setSiguiente(Nodo siguiente) {
        this.siguiente = siguiente;
    }
}
