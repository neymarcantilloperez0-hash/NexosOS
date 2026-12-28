# NEXOS OS — app (Fase 1)

Esta es la versión **app** de NEXOS OS: la ruta que sí es viable sin desbloquear el
bootloader de tu OPPO A79 5G (ver el diagnóstico de viabilidad que hicimos antes). No es
la ROM completa que describe el prompt maestro — es un launcher real con identidad visual
"Liquid Glass", que corre encima de ColorOS.

## Novedades de esta vuelta

- **Ícono real**: el logo que mandaste (`nexos_logo.png`) ahora es el ícono de la app de
  verdad — generé las versiones adaptativas, legacy y redondas a partir de ese archivo,
  ya no es el placeholder geométrico.
- **Animación de entrada "Liquid Glass"**: al abrir la app aparece el logo con un rebote
  suave y un brillo diagonal recorriendo un panel de cristal detrás, y se desvanece hacia
  la app (`ui/intro/IntroScreen.kt`). Antes de eso, el splash nativo del sistema
  (`androidx.core:core-splashscreen`) evita el parpadeo en blanco del arranque.
- **Build de GitHub Actions corregido**: saqué `material-icons-extended` (una librería
  enorme que probablemente era la causa del build fallido) y la reemplacé por dos íconos
  propios (`ic_bolt.xml`, `ic_speed.xml`); también subí la memoria de Gradle en CI.

## Qué funciona de verdad en esta Fase 1

- **Inicio (NEXOS HOME):** reloj en vivo, grid con tus apps instaladas reales (no una lista
  inventada), tema oscuro Liquid Glass. Se puede poner como launcher por defecto.
- **Centro (NEXOS CONTROL, versión dentro de la app):**
  - Linterna: real, usa la cámara de verdad.
  - Brillo: real, con el permiso `WRITE_SETTINGS` que Android pide explícitamente.
  - Wi-Fi / Bluetooth / Ubicación: abren el ajuste real del sistema. **No los enciende o
    apaga directamente** — desde Android 10, ninguna app normal (sin ser el launcher del
    sistema ni tener root) puede hacer eso, así que no se finge un switch que no hace nada.
- **Optimizador (NEXOS PERFORMANCE / NEXOS BATTERY, recortado):** RAM, almacenamiento y
  batería reales (leídos de `ActivityManager`, `StatFs` y `BatteryManager`). El botón
  "Optimizar ahora" le pide al sistema que libere procesos en segundo plano de otras apps
  (`killBackgroundProcesses`) y muestra la memoria realmente liberada — nunca un número
  inventado. Android ya gestiona la memoria solo, así que el efecto puede ser chico; el
  prompt maestro pide explícitamente no prometer rendimiento artificial, y esto lo respeta.

## Qué queda para fases siguientes (no está en esta versión)

- Centro de control como panel flotante sobre cualquier app (necesita permiso de
  superposición + un servicio de accesibilidad para el gesto y para abrir los ajustes
  rápidos reales del sistema).
- Pantalla de bloqueo propia: Android no permite reemplazar el keyguard real para apps
  normales. Lo que sí es viable más adelante es un "overlay" que se dibuja justo después
  de que el sistema desbloquea de verdad (PIN/patrón/huella) — nunca reemplazando la
  seguridad real, tal como pide el prompt maestro.
- Motor de temas con paquetes de iconos/fondos guardables, carpetas inteligentes,
  widgets redimensionables, Dock configurable.
- Modo gaming, monitor de CPU/temperatura más fino (en Android moderno, una app normal ya
  no puede leer el uso de CPU de *otras* apps; solo se puede mostrar lo que el sistema sí
  expone de forma fiable).

## Permisos que pide y por qué

| Permiso | Para qué |
|---|---|
| `CAMERA` | Encender/apagar la linterna desde el Centro |
| `WRITE_SETTINGS` | Mover el slider de brillo real |
| `KILL_BACKGROUND_PROCESSES` | El botón "Optimizar ahora" |
| `QUERY_ALL_PACKAGES` | Poder listar todas tus apps en el grid de Inicio (Android 11+ lo exige para esto) |

## Cómo compilarla (mismo flujo que ya usas con NEYBOOSTER)

1. Sube esta carpeta a un repo de GitHub (desde Termux: `git init`, `git add .`,
   `git commit`, `git push`).
2. El workflow `.github/workflows/build.yml` ya está listo: cada `push` a `main` compila
   un APK debug y lo deja como artefacto descargable en la pestaña **Actions** del repo.
3. Descarga el `.apk` desde ahí a tu OPPO A79 5G e instálalo (origen desconocido
   habilitado, como ya haces).
4. Al abrirlo, Android te va a preguntar si querés usarlo como pantalla de inicio —
   decile que sí para que reemplace el launcher de ColorOS (se puede revertir cuando
   quieras desde Ajustes > Apps > Apps predeterminadas > App de inicio).

No se generó el `gradle-wrapper.jar` local porque este entorno de chat no tiene acceso a
internet para descargarlo; el workflow de GitHub Actions no lo necesita porque instala
Gradle directamente (acción `gradle/actions/setup-gradle`). Si en algún momento querés
compilar localmente desde Termux en vez de con Actions, avisame y lo resolvemos aparte.

## Icono y colores

El icono (`ic_launcher_foreground.xml`) es un placeholder geométrico (un anillo azul
eléctrico) — reemplazalo cuando tengas el logo definitivo de NEXOS OS. Los colores están
centralizados en `ui/theme/Color.kt`, tal como pide el prompt maestro ("permitir cambiar
completamente la paleta").
