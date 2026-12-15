package com.inventario.widget.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.inventario.widget.model.Producto;

/**
 * Capa de persistencia del inventario basada en SharedPreferences.
 *
 * <p>Centraliza el contrato compartido de almacenamiento (archivo y claves) para que
 * {@code MainActivity} y {@code InventarioWidget} lean y escriban el mismo estado.
 * La validación de negocio se delega al modelo {@link Producto} y, además, esta clase
 * evita persistir cantidades negativas (Regla #1) y guarda nombre/cantidad de forma
 * durable (Regla #2).</p>
 */
public class InventarioPreferences {

    /** Nombre del archivo SharedPreferences compartido por app y widget. */
    public static final String PREFS_NAME = "inventario_prefs";

    /** Clave del nombre del producto. */
    public static final String KEY_PRODUCTO_NOMBRE = "producto_nombre";

    /** Clave de la cantidad disponible del producto. */
    public static final String KEY_PRODUCTO_CANTIDAD = "producto_cantidad";

    private final SharedPreferences preferences;

    /**
     * Crea el acceso a preferencias usando ApplicationContext para evitar fugas de memoria.
     *
     * @param context contexto de la Activity, widget u otro componente Android.
     */
    public InventarioPreferences(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("El contexto no puede ser nulo");
        }
        Context appContext = context.getApplicationContext();
        this.preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Carga el producto desde SharedPreferences.
     *
     * <p>Se instancia {@link Producto} para delegar la normalización: nombres vacíos/nulos
     * pasan a {@link Producto#NOMBRE_POR_DEFECTO} y cantidades negativas a
     * {@link Producto#CANTIDAD_MINIMA}.</p>
     *
     * @return producto cargado y normalizado.
     */
    public Producto cargarProducto() {
        String nombre = preferences.getString(KEY_PRODUCTO_NOMBRE, Producto.NOMBRE_POR_DEFECTO);
        int cantidad = preferences.getInt(KEY_PRODUCTO_CANTIDAD, Producto.CANTIDAD_MINIMA);
        return new Producto(0, nombre, cantidad);
    }

    /**
     * Persiste nombre y cantidad de un producto.
     *
     * @param producto producto a guardar; no puede ser nulo.
     * @return producto normalizado que quedó persistido.
     */
    public Producto guardarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        // Se normaliza a través del modelo antes de persistir para garantizar la Regla #1.
        Producto normalizado = new Producto(0, producto.getNombre(), producto.getCantidad());
        preferences.edit()
                .putString(KEY_PRODUCTO_NOMBRE, normalizado.getNombre())
                .putInt(KEY_PRODUCTO_CANTIDAD, normalizado.getCantidad())
                .apply();
        return normalizado;
    }

    /**
     * Actualiza y persiste el nombre del producto usando la normalización de {@link Producto}.
     *
     * @param nombre nombre ingresado.
     * @return producto actualizado.
     */
    public Producto guardarNombre(String nombre) {
        Producto producto = cargarProducto();
        producto.setNombre(nombre);
        return guardarProducto(producto);
    }

    /**
     * Actualiza y persiste la cantidad disponible.
     *
     * @param cantidad cantidad a guardar; valores negativos se normalizan a 0.
     * @return producto actualizado.
     */
    public Producto guardarCantidad(int cantidad) {
        Producto producto = cargarProducto();
        producto.setCantidad(cantidad);
        return guardarProducto(producto);
    }

    /** @return nombre del producto persistido (o el valor por defecto si no existe/está vacío). */
    public String obtenerNombre() {
        return cargarProducto().getNombre();
    }

    /** @return cantidad persistida, siempre mayor o igual que cero. */
    public int obtenerCantidad() {
        return cargarProducto().getCantidad();
    }

    /**
     * Incrementa en una unidad y persiste el resultado.
     *
     * @return nueva cantidad disponible.
     */
    public int incrementar() {
        return incrementar(1);
    }

    /**
     * Incrementa la cantidad indicada, la persiste y devuelve la nueva cantidad.
     *
     * @param unidades unidades a sumar (debe ser > 0, validado por {@link Producto}).
     * @return nueva cantidad disponible.
     * @throws IllegalArgumentException si {@code unidades} no es positivo.
     */
    public int incrementar(int unidades) {
        Producto producto = cargarProducto();
        producto.incrementar(unidades);
        guardarProducto(producto);
        return producto.getCantidad();
    }

    /**
     * Disminuye en una unidad y persiste el resultado.
     *
     * @return nueva cantidad disponible (nunca menor que 0).
     */
    public int disminuir() {
        return disminuir(1);
    }

    /**
     * Disminuye la cantidad indicada, la persiste y devuelve la nueva cantidad.
     *
     * <p>Si las unidades superan las existencias, {@link Producto} deja la cantidad en 0,
     * garantizando la Regla #1.</p>
     *
     * @param unidades unidades a restar (debe ser > 0, validado por {@link Producto}).
     * @return nueva cantidad disponible.
     * @throws IllegalArgumentException si {@code unidades} no es positivo.
     */
    public int disminuir(int unidades) {
        Producto producto = cargarProducto();
        producto.disminuir(unidades);
        guardarProducto(producto);
        return producto.getCantidad();
    }
}
