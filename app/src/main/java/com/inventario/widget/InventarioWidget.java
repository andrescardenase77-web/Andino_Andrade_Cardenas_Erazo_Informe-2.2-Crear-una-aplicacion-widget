package com.inventario.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import androidx.core.content.ContextCompat;

import com.inventario.widget.data.InventarioPreferences;
import com.inventario.widget.model.Producto;

/**
 * Organism (Atomic Design): AppWidgetProvider del widget de Control de Inventario.
 * Responsable: Uriel.
 *
 * <p>Muestra el nombre del producto y la cantidad disponible, atiende los botones
 * + y - mediante PendingIntent y actualiza todas las instancias del widget con
 * AppWidgetManager. La persistencia se delega en InventarioPreferences y las
 * reglas de negocio en Producto.</p>
 */
public class InventarioWidget extends AppWidgetProvider {

    /** Accion del boton +. Compartida con el filtro del receiver en el manifiesto. */
    public static final String ACTION_INCREMENTAR =
            "com.inventario.widget.ACTION_INCREMENTAR";

    /** Accion del boton -. Compartida con el filtro del receiver en el manifiesto. */
    public static final String ACTION_DISMINUIR =
            "com.inventario.widget.ACTION_DISMINUIR";

    /** Mismo umbral que MainActivity para marcar el estado de stock bajo. */
    private static final int UMBRAL_STOCK_BAJO = 5;

    /**
     * Se ejecuta cuando el sistema crea o actualiza el widget. Recorre todas las
     * instancias activas y dibuja cada una con el estado persistido.
     */
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        if (appWidgetIds == null) {
            return;
        }
        for (int widgetId : appWidgetIds) {
            actualizarWidget(context, appWidgetManager, widgetId);
        }
    }

    /**
     * Atiende los broadcasts del widget. Ademas de los eventos propios de
     * AppWidgetProvider, procesa los toques de los botones + y -: actualiza las
     * existencias en SharedPreferences y refresca todas las instancias.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);

        if (intent == null) {
            return;
        }

        String action = intent.getAction();
        boolean esIncrementar = ACTION_INCREMENTAR.equals(action);
        boolean esDisminuir = ACTION_DISMINUIR.equals(action);
        if (!esIncrementar && !esDisminuir) {
            return;
        }

        InventarioPreferences prefs = new InventarioPreferences(context);
        if (esIncrementar) {
            prefs.incrementar();
        } else {
            prefs.disminuir();
        }

        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS);
        if (ids == null || ids.length == 0) {
            ComponentName componente = new ComponentName(context, InventarioWidget.class);
            ids = manager.getAppWidgetIds(componente);
        }

        for (int widgetId : ids) {
            actualizarWidget(context, manager, widgetId);
        }
    }

    /**
     * Construye las RemoteViews de una instancia y registra los PendingIntent de
     * los botones y del nombre del producto (que abre la aplicacion).
     */
    private void actualizarWidget(Context context, AppWidgetManager manager, int widgetId) {
        InventarioPreferences prefs = new InventarioPreferences(context);
        Producto producto = prefs.cargarProducto();

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_inventario);
        views.setTextViewText(R.id.txtNombreWidget, producto.getNombre());
        views.setTextViewText(R.id.txtCantidadWidget, String.valueOf(producto.getCantidad()));

        // Estado visual de existencias, igual que en MainActivity (Regla #1: nunca menos de 0).
        int cantidad = producto.getCantidad();
        int textoEstado;
        int colorEstado;
        int fondoEstado;
        if (cantidad == 0) {
            textoEstado = R.string.estado_sin_existencias;
            colorEstado = R.color.color_stock_agotado;
            fondoEstado = R.drawable.widget_badge_agotado;
        } else if (cantidad <= UMBRAL_STOCK_BAJO) {
            textoEstado = R.string.estado_stock_bajo;
            colorEstado = R.color.color_stock_bajo;
            fondoEstado = R.drawable.widget_badge_bajo;
        } else {
            textoEstado = R.string.estado_disponible;
            colorEstado = R.color.color_stock_ok;
            fondoEstado = R.drawable.widget_badge_ok;
        }
        views.setTextViewText(R.id.txtEstadoWidget, context.getString(textoEstado));
        views.setTextColor(R.id.txtEstadoWidget, ContextCompat.getColor(context, colorEstado));
        views.setInt(R.id.txtEstadoWidget, "setBackgroundResource", fondoEstado);

        // Boton + (Regla #4): broadcast al propio receiver con las instancias afectadas.
        Intent incIntent = new Intent(context, InventarioWidget.class);
        incIntent.setAction(ACTION_INCREMENTAR);
        incIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, new int[]{widgetId});
        PendingIntent incPending = PendingIntent.getBroadcast(
                context,
                widgetId * 10 + 1,
                incIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.btnIncrementar, incPending);

        // Boton - (Regla #4).
        Intent decIntent = new Intent(context, InventarioWidget.class);
        decIntent.setAction(ACTION_DISMINUIR);
        decIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, new int[]{widgetId});
        PendingIntent decPending = PendingIntent.getBroadcast(
                context,
                widgetId * 10 + 2,
                decIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.btnDisminuir, decPending);

        // Al tocar el nombre se abre la aplicacion (Regla #6).
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPending = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.txtNombreWidget, openPending);

        manager.updateAppWidget(widgetId, views);
    }
}
