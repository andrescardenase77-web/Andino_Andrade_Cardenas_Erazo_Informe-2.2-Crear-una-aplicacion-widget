package com.inventario.widget.model;

import java.util.Objects;

/**
 * Modelo de dominio del producto que gestiona Control de Inventario (Caso 6).
 *
 * <p>Es la única representación del producto dentro de la aplicación: la
 * actividad principal, la persistencia en SharedPreferences y el widget toman
 * de aquí el nombre y la cantidad disponible en lugar de manejar variables
 * sueltas. El contrato compartido de la sección 6.3 de la división del proyecto
 * indica que esta clase es la fuente de verdad del modelo.</p>
 *
 * <p>Regla de negocio #1: la cantidad disponible nunca puede ser negativa. La
 * regla se cumple en un solo punto, el método {@link #normalizarCantidad(int)};
 * el constructor, {@code setCantidad}, {@link #incrementar(int)} y
 * {@link #disminuir(int)} pasan por ahí, de modo que ningún llamador puede
 * dejar el objeto en un estado inválido.</p>
 *
 * <p>La clase no importa nada del SDK de Android para que pueda compilarse y
 * probarse con JUnit sin emulador.</p>
 */
public class Producto {

    /** Nombre que se asigna cuando no se recibe uno válido. */
    public static final String NOMBRE_POR_DEFECTO = "Cuadernos A4";

    /** Valor mínimo de existencias permitido por la regla de negocio #1. */
    public static final int CANTIDAD_MINIMA = 0;

    private int id;
    private String nombre;
    private int cantidad;

    /** Crea el producto por defecto con existencias en cero. */
    public Producto() {
        this(0, NOMBRE_POR_DEFECTO, CANTIDAD_MINIMA);
    }

    /** Crea un producto con nombre y existencias en cero. */
    public Producto(String nombre) {
        this(0, nombre, CANTIDAD_MINIMA);
    }

    /**
     * Crea un producto con todos sus datos.
     *
     * @param id       identificador; 0 cuando el producto todavía no se persiste
     * @param nombre   nombre visible; si llega vacío se usa {@link #NOMBRE_POR_DEFECTO}
     * @param cantidad existencias iniciales; los valores negativos se llevan a cero
     */
    public Producto(int id, String nombre, int cantidad) {
        this.id = id;
        this.nombre = normalizarNombre(nombre);
        this.cantidad = normalizarCantidad(cantidad);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre del producto. Elimina los espacios de los extremos y, si
     * el resultado queda vacío, conserva {@link #NOMBRE_POR_DEFECTO}. La interfaz
     * principal ya rechaza los nombres vacíos antes de guardar; esta comprobación
     * protege a los llamadores que no validan, como el widget.
     */
    public void setNombre(String nombre) {
        this.nombre = normalizarNombre(nombre);
    }

    public int getCantidad() {
        return cantidad;
    }

    /** Asigna existencias; un valor negativo se guarda como cero. */
    public void setCantidad(int cantidad) {
        this.cantidad = normalizarCantidad(cantidad);
    }

    /** Suma una unidad y devuelve la cantidad resultante. */
    public int incrementar() {
        return incrementar(1);
    }

    /**
     * Suma las unidades indicadas y devuelve la cantidad resultante.
     *
     * @param unidades cantidad a sumar; debe ser mayor que cero
     * @throws IllegalArgumentException si {@code unidades} no es positivo
     */
    public int incrementar(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("Las unidades a incrementar deben ser mayores que cero");
        }
        // Se opera con long para que una suma grande no desborde el int y lo
        // convierta en un número negativo.
        long resultado = (long) cantidad + unidades;
        cantidad = resultado > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) resultado;
        return cantidad;
    }

    /** Resta una unidad y devuelve la cantidad resultante. */
    public int disminuir() {
        return disminuir(1);
    }

    /**
     * Resta las unidades indicadas y devuelve la cantidad resultante. Si las
     * unidades superan las existencias, la cantidad queda en cero.
     *
     * @param unidades cantidad a restar; debe ser mayor que cero
     * @throws IllegalArgumentException si {@code unidades} no es positivo
     */
    public int disminuir(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("Las unidades a disminuir deben ser mayores que cero");
        }
        long resultado = (long) cantidad - unidades;
        cantidad = resultado < CANTIDAD_MINIMA ? CANTIDAD_MINIMA : (int) resultado;
        return cantidad;
    }

    /** Indica si quedan unidades disponibles. */
    public boolean hayExistencias() {
        return cantidad > CANTIDAD_MINIMA;
    }

    /** Indica si el producto se quedó sin unidades. */
    public boolean estaAgotado() {
        return !hayExistencias();
    }

    /**
     * Copia el estado del producto. Sirve para entregar una instantánea a la
     * interfaz o al widget sin que puedan modificar el objeto original.
     */
    public Producto copiar() {
        return new Producto(id, nombre, cantidad);
    }

    private static String normalizarNombre(String nombre) {
        if (nombre == null) {
            return NOMBRE_POR_DEFECTO;
        }
        String limpio = nombre.trim();
        return limpio.isEmpty() ? NOMBRE_POR_DEFECTO : limpio;
    }

    private static int normalizarCantidad(int cantidad) {
        return Math.max(CANTIDAD_MINIMA, cantidad);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Producto)) {
            return false;
        }
        Producto producto = (Producto) otro;
        return id == producto.id
                && cantidad == producto.cantidad
                && nombre.equals(producto.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, cantidad);
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", nombre='" + nombre + "', cantidad=" + cantidad + '}';
    }
}
