# 🐾 HuellitasApp

Aplicación Android que desarrollé para la **Fundación Huellitas**, un refugio de animales. Permite a los voluntarios registrar, consultar, actualizar y eliminar en tiempo real las mascotas disponibles para adopción, con los datos almacenados en **Firebase Cloud Firestore**.

Este proyecto corresponde a la Evaluación Práctica de la Unidad III de Programación Android (IEI-093).

---

## Tecnologías utilizadas

- **Lenguaje:** Java
- **IDE:** Android Studio
- **Base de datos:** Firebase Cloud Firestore (modo de prueba)
- **Interfaz:** RecyclerView, CardView y componentes de Material Design 3
- **Control de versiones:** Git y GitHub

---

## Esquema de datos

Colección **`mascotas`**. El ID de cada documento lo genera Firestore automáticamente.

| Campo | Tipo | Valores |
|---|---|---|
| `nombre` | String | Ej: "Canela" |
| `especie` | String | Perro \| Gato \| Otro |
| `edad` | Number | Años (entero) |
| `vacunado` | Boolean | true \| false |
| `estado` | String | Disponible \| En proceso \| Adoptado |
| `descripcion` | String | Texto libre |
| `sexo` | String | Macho \| Hembra *(campo adicional)* |
| `otraEspecie` | String | Ej: "Conejo", solo cuando la especie es Otro *(campo adicional)* |

---

## Requerimientos de la evaluación

| # | Requerimiento | Cómo lo implementé |
|---|---|---|
| 1 | **Configuración de Firebase** | Creé el proyecto en Firebase Console, registré la app con el package `com.example.huellitasapp`, incluí `google-services.json` y configuré el plugin de Google Services y la dependencia de Cloud Firestore en Gradle. Creé la clase modelo `Mascota` con constructor vacío, getters/setters y atributo `id`. |
| 2 | **Crear** | `AgregarActivity` tiene un formulario con todos los campos, valida los obligatorios y registra la mascota con `add()`, informando al usuario el resultado. |
| 3 | **Leer** | `ListarActivity` es la pantalla principal. Usa un `RecyclerView` con `CardView` y un adapter propio (`MascotaAdapter`). Los datos se actualizan en tiempo real con `addSnapshotListener`. Tiene un botón para agregar nuevas mascotas. |
| 4 | **Detalle** | Al presionar una tarjeta envío el ID del documento con `putExtra`. `VerActivity` lo recibe, consulta el documento y muestra todos los campos junto a los botones **Editar** y **Eliminar**. |
| 5 | **Actualizar** | `EditarActivity` recibe el ID por Intent, carga los datos actuales en el formulario y guarda los cambios con `update()`, volviendo luego al listado. |
| 6 | **Eliminar** | Elimino el documento con `delete()` usando su ID, previa confirmación con un `AlertDialog`, y redirecciono a `ListarActivity`. |
| 7 | **Control de versiones** | Subí el proyecto a GitHub con commits que muestran el avance de cada etapa del CRUD. |

---

## Mejoras adicionales que implementé

Además de lo solicitado, agregué funciones que no pedía la evaluación pero que consideré útiles para el trabajo real del refugio:

### 1. Campo Sexo (Macho / Hembra)
Lo agregué porque es un dato básico que cualquier persona interesada en adoptar quiere conocer. Lo implementé con dos botones de opción (`RadioButton`) para que se elija con un solo toque, y es obligatorio.

### 2. Especificar la especie cuando es "Otro"
La evaluación pide las opciones Perro, Gato u Otro. Mantuve esas tres opciones, pero cuando se elige **Otro** aparece un cuadro de texto para indicar qué animal es (por ejemplo, conejo o tortuga). Así el campo `especie` respeta el esquema pedido, y el dato extra se guarda aparte en `otraEspecie`.

### 3. Portada de bienvenida
Agregué una pantalla inicial (`SplashActivity`) con el logo y el nombre de la Fundación, que después de 2 segundos abre el listado. Le da identidad a la aplicación. `ListarActivity` sigue siendo la pantalla principal del CRUD.

### 4. Diseño visual propio
- Encabezados con degradado café y naranjo en todas las pantallas.
- Un ícono según la especie: 🐶 perro, 🐱 gato, 🐾 otro.
- Etiquetas de color para el estado: **verde** Disponible, **naranjo** En proceso y **gris** Adoptado.
- Estado de vacunas en **verde** (al día) o **rojo** (pendientes), para identificarlo rápido.
- Formularios con campos redondeados de Material Design 3 e ícono propio para la app.

### 5. Navegación más cómoda
- Flecha para volver en el encabezado de cada pantalla.
- Botón **Salir** en el listado, que pide confirmación antes de cerrar la app.

### 6. Respuesta inmediata al guardar
Al guardar, editar o eliminar, la app vuelve de inmediato al listado sin esperar la confirmación del servidor. Firestore guarda primero en el dispositivo y sincroniza en segundo plano, por lo que la app se siente más rápida. Si ocurre un error, igual se muestra un mensaje al usuario.

---

## Estructura del proyecto

```
app/src/main/java/com/example/huellitasapp/
├── SplashActivity.java     → Portada de bienvenida
├── ListarActivity.java     → Listado en tiempo real (pantalla principal)
├── AgregarActivity.java    → Formulario para registrar
├── VerActivity.java        → Detalle, editar y eliminar
├── EditarActivity.java     → Formulario para actualizar
├── Mascota.java            → Clase modelo
└── MascotaAdapter.java     → Adapter del RecyclerView
```

---

## Cómo ejecutar el proyecto

1. Clonar el repositorio y abrirlo en Android Studio.
2. Verificar que el archivo `app/google-services.json` esté presente.
3. Sincronizar Gradle (**Sync Project with Gradle Files**).
4. Ejecutar en un emulador o dispositivo con conexión a internet.

---

**Autora:** Paula Leticia Aguilera Labraña
Ingeniería en Informática, Santo Tomás, Sede Arica
