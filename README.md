# ¿Dónde Está? — App para recuperar objetos perdidos

Aplicación móvil Android (Kotlin) que funciona como tablón de anuncios con mapa: los usuarios crean su cuenta local, publican objetos **perdidos** o **encontrados** con foto, teléfono de contacto y domicilio (con sugerencias y ubicación en mapa), y se comunican para coordinar la devolución.

**Prototipo en Figma:** https://www.figma.com/design/xz4loO4icsT3LabXkIg2UZ/Prototipo-%C2%BFD%C3%B3nde-Est%C3%A1-?node-id=0-1&t=iMjWhEAYXCXO0851-1

**Integrante(s):** Juan Pablo Ibarra Rodríguez

## Pantallas

| Pantalla | Archivo | Qué hace |
|---|---|---|
| Inicio de sesión / Registro | `LoginActivity` | Permite crear cuenta (nombre, correo/usuario, teléfono, contraseña) o iniciar sesión con persistencia local |
| Inicio (mapa) | `InicioFragment` | Buscador, filtros por categoría, mapa interactivo con marcadores de objetos y accesos a "Perdí algo" / "Encontré algo" |
| Objetos | `BuscarFragment` | Lista de reportes con búsqueda por texto y filtro Todos / Perdidos / Encontrados |
| Notificaciones | `NotificacionesFragment` | Últimos reportes registrados |
| Perfil | `PerfilFragment` | Nombre, correo, teléfono del usuario, sus reportes publicados y cierre de sesión |
| Formulario de reporte | `ReporteActivity` | Foto de galería, nombre, categoría, descripción, sugerencias de domicilio (`Calle Número, Ciudad, Estado`), GPS y teléfono de contacto |
| Detalles del objeto | `DetalleActivity` | Ficha completa, teléfono/WhatsApp/llamada, contacto por correo y opción para marcar como resuelto |

## Componentes de Android utilizados

- **Intent explícito**: navegación entre `LoginActivity`, `MainActivity`, `ReporteActivity` y `DetalleActivity` (pasando datos con `putExtra`).
- **Intent implícito**: `ACTION_DIAL`, enlace a WhatsApp (`https://wa.me/...`), `ACTION_SENDTO` para correo y selector de galería (`GetContent`).
- **Fragmentos**: `InicioFragment`, `BuscarFragment` (Objetos), `NotificacionesFragment` y `PerfilFragment` gestionados con `BottomNavigationView`.
- **RecyclerView** con adaptador propio (`ObjetoAdapter`).
- **Toast** y **AlertDialog** para avisos, selección de domicilios, contacto y confirmaciones.
- **ViewBinding**, **Chips** (Material), **permisos en tiempo de ejecución** (ubicación) y **WebView** con mapa interactivo.
- **Persistencia local**: **Room** (`AppDatabase`, `DondeEstaDao`, entidades `Objeto` y `Usuario`) + `SharedPreferences` para sesión activa.

## Estructura

```text
app/src/main/java/com/example/dondeesta/
├── LoginActivity.kt, MainActivity.kt, ReporteActivity.kt, DetalleActivity.kt
├── InicioFragment.kt, BuscarFragment.kt, NotificacionesFragment.kt, PerfilFragment.kt
├── ObjetoAdapter.kt, Util.kt
└── data/ Objeto.kt, Usuario.kt, DondeEstaDao.kt, AppDatabase.kt, Repositorio.kt
app/src/main/res/ layout/, drawable/, values/, menu/, color/