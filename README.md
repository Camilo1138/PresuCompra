# PresuCompra

**PresuCompra** es una aplicación Android para planificar las compras del hogar y mantener el gasto bajo control. Permite definir un presupuesto, preparar listas de productos y consultar el importe restante mientras se compra.

> Proyecto personal en desarrollo, creado como muestra de trabajo para mi portafolio.

## Funcionalidades

- Configuración de presupuesto semanal o mensual.
- Creación de listas con productos, precios, cantidades y prioridades.
- Seguimiento de artículos seleccionados y cálculo del gasto estimado.
- Guardado local de listas y presupuestos para su consulta posterior.
- Registro e inicio de sesión con correo y contraseña mediante Firebase.
- Flujo de creación y unión a grupos familiares con códigos de invitación.
- Interfaz nativa construida con Jetpack Compose y Material 3.

### Estado del proyecto

La aplicación combina persistencia local con una capa de datos Firebase/Firestore. Algunas experiencias siguen en desarrollo: la pantalla de lista compartida todavía usa datos de ejemplo y no está conectada de extremo a extremo a la sincronización en tiempo real; el acceso con Google y la suscripción Pro tampoco están integrados con autenticación y pagos reales.

## Tecnologías

- **Kotlin** y **Jetpack Compose**
- **Material 3**
- **Room** para persistencia local
- **Firebase Authentication** y **Cloud Firestore**
- **Hilt** para inyección de dependencias
- **Coroutines** y **Flow**
- **Gradle Kotlin DSL**, **KSP** y **JUnit**

## Arquitectura

El código está organizado por funcionalidades y capas:

```text
app/src/main/java/com/example/presucompra/
├── core/                 # Inyección de dependencias, sesión y utilidades
├── data/                 # Room, Firebase y repositorios
├── feature_auth/         # Registro, inicio de sesión y perfil
├── feature_budget/       # Presupuesto, dashboard y ajustes
├── feature_family_sync/  # Flujos de familia y listas compartidas
├── feature_onboarding/   # Introducción a la aplicación
├── feature_shopping/     # Creación y gestión de listas
└── ui/                   # Componentes y tema visual
```

La interfaz Compose se comunica con ViewModels; Room proporciona almacenamiento local y Firebase respalda los flujos de autenticación y las operaciones remotas implementadas.

## Requisitos

- Android Studio con soporte para proyectos Kotlin/Compose.
- Android SDK 34.
- JDK compatible con la versión de Gradle del wrapper del proyecto.
- Un proyecto Firebase para probar autenticación y Firestore.

## Cómo ejecutar

1. Clona el repositorio y ábrelo en Android Studio:

   ```bash
   git clone https://github.com/Camilo1138/PresuCompra.git
   cd PresuCompra
   ```

2. Configura Firebase y coloca el archivo `google-services.json` de tu aplicación en `app/`. El proyecto espera el identificador de aplicación `com.example.presucompra`.
3. Sincroniza Gradle y ejecuta la configuración `app` en un emulador o dispositivo Android.

También puedes compilar desde la terminal:

```bash
# Windows
.\gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

Para ejecutar las pruebas unitarias locales:

```bash
./gradlew :app:testDebugUnitTest
```

## Firebase y seguridad

Activa el proveedor de correo y contraseña en Firebase Authentication y configura Cloud Firestore para tu entorno. Define reglas de Firestore que validen la identidad y los permisos de acceso antes de desplegar o usar datos reales. No publiques credenciales privadas ni reglas abiertas; el archivo `google-services.json` identifica la aplicación Firebase y debe corresponder a tu propio proyecto.

## Próximos pasos

- Conectar las listas familiares a Firestore en todo el flujo de usuario.
- Integrar el inicio de sesión con Google.
- Incorporar compras dentro de la aplicación para la suscripción Pro.
- Ampliar las pruebas unitarias y de interfaz.

## Licencia

No se ha definido una licencia para este repositorio. Consulta al autor antes de reutilizar o distribuir el código.
