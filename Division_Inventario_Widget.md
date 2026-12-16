# División del Proyecto: Control de Inventario (Caso 6) — Widget de existencias

## 1. Lineamientos Generales

- **Aplicación:** `Control de Inventario` (Caso 6 — Incrementar y disminuir existencias de un producto y mostrar la cantidad disponible).
- **Repositorio GitHub:** [`andrescardenase77-web/Andino_Andrade_Cardenas_Erazo_Informe-2.2-Crear-una-aplicacion-widget`](https://github.com/andrescardenase77-web/Andino_Andrade_Cardenas_Erazo_Informe-2.2-Crear-una-aplicacion-widget.git)
- **Tecnología obligatoria:** Aplicación nativa **Android en Java** y **XML** en **Android Studio**.
- **Componentes nativos obligatorios:**
  - `AppWidgetProvider` (receiver del widget).
  - `RemoteViews` (interfaz del widget).
  - `PendingIntent` (acciones de los botones `+` / `-`).
  - `AppWidgetManager` (actualización del widget).
  - `SharedPreferences` (persistencia de la cantidad disponible).
- **Arquitectura:** separación de responsabilidades con **Atomic Design** (átomos, moléculas, organismos, plantillas/páginas) para que cada integrante trabaje en sus propias clases sin conflictos en Git.
- **Equipo (4 integrantes):** Andrés, David, Isaac, Uriel.

### Requerimientos funcionales del caso
1. Permitir **incrementar** las existencias de un producto.
2. Permitir **disminuir** las existencias de un producto.
3. **Mostrar la cantidad disponible** del producto.
4. Reflejar la cantidad disponible en el **widget de la pantalla de inicio**.

---

## 2. Mapeo de Atomic Design (Nativo Android)

| Nivel Atomic Design | Componentes del proyecto |
| :--- | :--- |
| **Átomos** | `Producto` (modelo), textos/botones en XML (`widget_inventario.xml`, `activity_main.xml`). |
| **Moléculas** | `InventarioPreferences` (acceso a `SharedPreferences`), construcción de `RemoteViews`. |
| **Organismos** | `InventarioWidget` (`AppWidgetProvider`), `MainActivity`. |
| **Plantillas/Páginas** | Layouts XML y flujo de la app principal. |

---

## 3. Árbol de Archivos y Asignación por Integrante

Paquete base sugerido: `com.inventario.widget` (cada archivo tiene un único responsable para evitar conflictos en Git).

```text
Andino_Andrade_Cardenas_Erazo_Informe-2.2-Crear-una-aplicacion-widget/
└── app/
    ├── build.gradle                                                     [Andrés]  # Dependencias base (AppCompat, Material)
    └── src/main/
        ├── AndroidManifest.xml                                          [Andrés]  # Activity + receiver AppWidgetProvider + intents
        ├── java/com/inventario/widget/
        │   ├── MainActivity.java                                        [Andrés]  # Pantalla principal: editar nombre, +/- y sincronizar widget
        │   ├── model/
        │   │   └── Producto.java                                        [Isaac]   # POJO: id, nombre, cantidad + incrementar/disminuir
        │   ├── data/
        │   │   └── InventarioPreferences.java                           [David]   # Acceso a SharedPreferences (cargar/guardar/incrementar/disminuir)
        │   └── InventarioWidget.java                                    [Uriel]   # AppWidgetProvider: RemoteViews, PendingIntent (+/-) y actualización
        └── res/
            ├── layout/
            │   ├── activity_main.xml                                    [Andrés]  # Layout de la app principal
            │   └── widget_inventario.xml                                [Uriel]   # Layout del widget (nombre, cantidad, botones +/-)
            ├── xml/
            │   └── inventario_widget_info.xml                           [Uriel]   # Metadatos del widget (tamaño, categoría)
            └── values/
                ├── strings.xml                                          [Andrés]  # Textos base
                ├── colors.xml                                           [Andrés]  # Paleta de colores
                └── themes.xml                                           [Andrés]  # Tema Material base
```

---

## 4. Responsabilidades por Integrante

| Integrante | Archivos | Qué implementa |
| :--- | :---: | :--- |
| **Andrés** | 7 | Configuración de `build.gradle`, permisos/registro en `AndroidManifest.xml`, recursos XML base (`strings.xml`, `colors.xml`, `themes.xml`), `activity_main.xml` y `MainActivity.java` (editar nombre del producto, botones `+`/`-`, guardar y sincronizar el widget). |
| **David** | 1 | `InventarioPreferences.java`: persistencia en `SharedPreferences`, carga/guardado del producto, métodos `incrementar()` y `disminuir()` reutilizables por la app y el widget. |
| **Isaac** | 1 | `Producto.java`: modelo de dominio con `id`, `nombre`, `cantidad` y reglas (cantidad nunca negativa). |
| **Uriel** | 3 | `InventarioWidget.java` (`AppWidgetProvider`), `widget_inventario.xml` y `inventario_widget_info.xml`: renderizado con `RemoteViews`, botones `+`/`-` con `PendingIntent`, actualización con `AppWidgetManager` y apertura de la app. |

---

## 5. Matriz de Reglas de Negocio

| # | Regla de negocio | Dónde se implementa | Responsable |
| :---: | :--- | :--- | :--- |
| 1 | La cantidad disponible nunca puede ser negativa. | `Producto.java` + `InventarioPreferences.java` | Isaac / David |
| 2 | Las existencias se persisten en `SharedPreferences`. | `InventarioPreferences.java` | David |
| 3 | El widget muestra el nombre del producto y la cantidad disponible. | `InventarioWidget.java` + `widget_inventario.xml` | Uriel |
| 4 | Los botones `+` y `-` del widget actualizan la cantidad disponible. | `InventarioWidget.java` (`PendingIntent` + `onReceive`) | Uriel |
| 5 | La app principal sincroniza el widget al cambiar la cantidad. | `MainActivity.java` + `AppWidgetManager` | Andrés |
| 6 | Al tocar el nombre en el widget se abre la app. | `InventarioWidget.java` (`PendingIntent.getActivity`) | Uriel |

---

## 6. Contratos Compartidos (Para Integrar Sin Bloqueos)

### 6.1 SharedPreferences
- Archivo: `inventario_prefs`
- Claves:
  - `producto_nombre` (`String`): nombre del producto.
  - `producto_cantidad` (`int`): cantidad disponible (mínimo `0`).

### 6.2 Acciones del widget (Broadcasts)
- `com.inventario.widget.ACTION_INCREMENTAR`
- `com.inventario.widget.ACTION_DISMINUIR`
- Extra: `AppWidgetManager.EXTRA_APPWIDGET_IDS` (`int[]`).

### 6.3 Clase compartida
- `Producto` (paquete `com.inventario.widget.model`) es la única fuente de verdad del modelo.

---

## 7. Orden Recomendado de Integración en Git

1. **Paso 1 (Base común):**
   - **Andrés** sube la estructura inicial de Android Studio (`build.gradle`, `AndroidManifest.xml`, `res/values/`, layouts base).
   - **Isaac** sube `Producto.java`.
2. **Paso 2 (Trabajo en paralelo sin bloqueos):**
   - **David** implementa `InventarioPreferences.java`.
   - **Uriel** implementa `InventarioWidget.java`, `widget_inventario.xml` e `inventario_widget_info.xml`.
   - **Andrés** completa `MainActivity.java` y `activity_main.xml`.
3. **Paso 3 (Integración y pruebas):**
   - Conectar `MainActivity` con `InventarioPreferences` y `AppWidgetManager`.
   - Probar en dispositivo/emulador: incrementar, disminuir, cantidad disponible, sincronización app ↔ widget y apertura de la app desde el widget.
}