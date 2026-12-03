package cr.ac.monkeystore.movil.modelo;

/** Elemento del catálogo 1 de The Monkey Store (una franquicia). */
public class Franquicia {
    private final int id;
    private final String nombre;
    private final String tipo;
    private final int productos;

    public Franquicia(int id, String nombre, String tipo, int productos) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.productos = productos;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public int getProductos() { return productos; }
}
