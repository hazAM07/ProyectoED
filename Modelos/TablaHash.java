package Modelos;
public class TablaHash {
    private final Nodo[] tabla;
    private final int capacidad;
    private int tamano;
    private long colisiones;

    public TablaHash(int maxItems) {
        //Calcula el numero primo más cercano dependiendo del numero de items
        this.capacidad = PrimoUtil.primoMasCercano((int) Math.ceil(maxItems*1.33));
        //Crea la tabla de hashes apartir de un array con el número de elementos a usar
        this.tabla = new Nodo[this.capacidad];
        //Indice para contar el tamaño de la tabla
        this.tamano = 0;
        //Contador de colisiones en la tabla
        this.colisiones = 0;
    }

    public int funcionHash(String clave) {
        long hash = 0;
        int base = 31;
        for (int i = 0; i < clave.length(); i++) {
            hash = (hash * base + clave.charAt(i)) % capacidad;
        }
        return (int) (hash % capacidad);
    }

    public boolean insertar(Producto p) {
        if (p == null || p.getId() == null) return false;
        //Crea el hash de la tabla de hash
        int idx = funcionHash(p.getId());
        //Accede al nodo que esta en la tabla de hash
        Nodo actual = tabla[idx];

        //Revisa si el elemento ya existe
        while (actual != null) {
            if(actual.getData().getId().equals(p.getId())){
                return false;
            }
            actual = actual.getSiguiente();
        }

        //Revisa si hay nodos existentes en la tabla y aumenta el contador de colisiones
        if (tabla[idx] != null) {
            colisiones++;
        }

        //Agrega el nuevo elemento al inicio de la lista
        tabla[idx] = new Nodo(p, tabla[idx]);
        //Aumenta el tamaño de la lista
        tamano++;
        return true;
    }

    public Producto buscar(String id) {
        int idx = funcionHash(id);
        Nodo actual = tabla[idx];
        while (actual != null) {
            if (actual.getData().getId().equals(id)) {
                return actual.getData();
            }
            actual.getSiguiente();
        }
        return null;
    }

    public boolean actualizar(String id, String nombre, String categoria, double atributo) {
        Producto p = buscar(id);
        if (p == null ) return false;
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setAtributo(atributo);
        return true;
    }


    
}