package com.inventario.widget;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// TODO: Descomentar cuando los compañeros suban sus clases en la fase de integración:
// import com.inventario.widget.data.InventarioPreferences; // [David]
// import com.inventario.widget.model.Producto;             // [Isaac]

/**
 * Pantalla principal de Control de Inventario (Caso 6).
 * Permite editar el nombre del producto, incrementar/disminuir existencias
 * y sincronizar los cambios con el widget de la pantalla de inicio.
 */
public class MainActivity extends AppCompatActivity {

    // Contratos compartidos de SharedPreferences (Sección 6.1 de la división)
    private static final String PREFS_NAME = "inventario_prefs";
    private static final String KEY_PRODUCTO_NOMBRE = "producto_nombre";
    private static final String KEY_PRODUCTO_CANTIDAD = "producto_cantidad";
    private static final String WIDGET_CLASS_NAME = "com.inventario.widget.InventarioWidget";
    private static final int UMBRAL_STOCK_BAJO = 5;

    private TextView tvNombreProducto;
    private TextView tvEstadoStock;
    private TextView tvCantidadDisponible;
    private TextView tvEtiquetaUnidades;
    private MaterialButton btnDisminuir;
    private MaterialButton btnIncrementar;
    private TextInputLayout tilNombreProducto;
    private TextInputEditText etNombreProducto;
    private MaterialButton btnGuardarNombre;

    private SharedPreferences preferencias;
    private String nombreProducto;
    private int cantidadDisponible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarVistas();

        // TODO [David]: Reemplazar el acceso directo por InventarioPreferences
        preferencias = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        cargarInventario();
        configurarEventos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar existencias al volver a la app por si se modificaron desde el widget
        cargarInventario();
    }

    private void inicializarVistas() {
        tvNombreProducto = findViewById(R.id.tv_nombre_producto);
        tvEstadoStock = findViewById(R.id.tv_estado_stock);
        tvCantidadDisponible = findViewById(R.id.tv_cantidad_disponible);
        tvEtiquetaUnidades = findViewById(R.id.tv_etiqueta_unidades);
        btnDisminuir = findViewById(R.id.btn_disminuir);
        btnIncrementar = findViewById(R.id.btn_incrementar);
        tilNombreProducto = findViewById(R.id.til_nombre_producto);
        etNombreProducto = findViewById(R.id.et_nombre_producto);
        btnGuardarNombre = findViewById(R.id.btn_guardar_nombre);
    }

    private void configurarEventos() {
        btnIncrementar.setOnClickListener(v -> incrementarExistencias());
        btnDisminuir.setOnClickListener(v -> disminuirExistencias());
        btnGuardarNombre.setOnClickListener(v -> guardarNombreProducto());

        etNombreProducto.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                guardarNombreProducto();
                return true;
            }
            return false;
        });

        etNombreProducto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Sin acción requerida
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilNombreProducto.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Sin acción requerida
            }
        });
    }

    private void cargarInventario() {
        // TODO [Isaac/David]: Cargar entidad Producto mediante InventarioPreferences
        String nombrePorDefecto = getString(R.string.producto_nombre_default);
        nombreProducto = preferencias.getString(KEY_PRODUCTO_NOMBRE, nombrePorDefecto);
        if (nombreProducto == null || nombreProducto.trim().isEmpty()) {
            nombreProducto = nombrePorDefecto;
        }
        cantidadDisponible = Math.max(0, preferencias.getInt(KEY_PRODUCTO_CANTIDAD, 0));

        actualizarInterfaz();
        if (!etNombreProducto.hasFocus()) {
            etNombreProducto.setText(nombreProducto);
        }
    }

    private void incrementarExistencias() {
        cantidadDisponible++;
        guardarCantidad();
        actualizarInterfaz();
        sincronizarWidget();
    }

    private void disminuirExistencias() {
        if (cantidadDisponible <= 0) {
            Toast.makeText(this, R.string.msg_sin_existencias, Toast.LENGTH_SHORT).show();
            return;
        }
        cantidadDisponible--;
        guardarCantidad();
        actualizarInterfaz();
        sincronizarWidget();
    }

    private void guardarNombreProducto() {
        CharSequence textoIngresado = etNombreProducto.getText();
        String nuevoNombre = textoIngresado != null ? textoIngresado.toString().trim() : "";

        if (nuevoNombre.isEmpty()) {
            tilNombreProducto.setError(getString(R.string.error_nombre_vacio));
            return;
        }

        tilNombreProducto.setError(null);
        nombreProducto = nuevoNombre;

        preferencias.edit()
                .putString(KEY_PRODUCTO_NOMBRE, nombreProducto)
                .apply();

        ocultarTeclado();
        etNombreProducto.clearFocus();
        actualizarInterfaz();
        sincronizarWidget();

        Toast.makeText(this, R.string.msg_nombre_guardado, Toast.LENGTH_SHORT).show();
    }

    private void guardarCantidad() {
        preferencias.edit()
                .putInt(KEY_PRODUCTO_CANTIDAD, Math.max(0, cantidadDisponible))
                .apply();
    }

    private void actualizarInterfaz() {
        tvNombreProducto.setText(nombreProducto);
        tvCantidadDisponible.setText(String.valueOf(cantidadDisponible));
        tvEtiquetaUnidades.setText(
                cantidadDisponible == 1
                        ? R.string.etiqueta_unidades_singular
                        : R.string.etiqueta_unidades_plural
        );

        boolean hayExistencias = cantidadDisponible > 0;
        btnDisminuir.setEnabled(hayExistencias);
        btnDisminuir.setAlpha(hayExistencias ? 1.0f : 0.45f);

        if (cantidadDisponible == 0) {
            tvEstadoStock.setText(R.string.estado_sin_existencias);
            tvEstadoStock.setTextColor(ContextCompat.getColor(this, R.color.color_stock_agotado));
            tvEstadoStock.setBackgroundColor(ContextCompat.getColor(this, R.color.color_stock_agotado_bg));
        } else if (cantidadDisponible <= UMBRAL_STOCK_BAJO) {
            tvEstadoStock.setText(R.string.estado_stock_bajo);
            tvEstadoStock.setTextColor(ContextCompat.getColor(this, R.color.color_stock_bajo));
            tvEstadoStock.setBackgroundColor(ContextCompat.getColor(this, R.color.color_stock_bajo_bg));
        } else {
            tvEstadoStock.setText(R.string.estado_disponible);
            tvEstadoStock.setTextColor(ContextCompat.getColor(this, R.color.color_stock_ok));
            tvEstadoStock.setBackgroundColor(ContextCompat.getColor(this, R.color.color_stock_ok_bg));
        }
    }

    /**
     * Regla de negocio #5: Sincroniza todas las instancias activas del widget
     * mediante AppWidgetManager cuando cambia el nombre o la cantidad disponible.
     */
    private void sincronizarWidget() {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        ComponentName widgetComponent = new ComponentName(this, WIDGET_CLASS_NAME);
        int[] appWidgetIds = appWidgetManager.getAppWidgetIds(widgetComponent);

        if (appWidgetIds == null || appWidgetIds.length == 0) {
            return;
        }

        Intent updateIntent = new Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        updateIntent.setComponent(widgetComponent);
        updateIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds);
        sendBroadcast(updateIntent);
    }

    private void ocultarTeclado() {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
