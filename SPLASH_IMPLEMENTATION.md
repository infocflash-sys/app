# Implementación del SplashActivity con Edge-to-Edge

## Descripción General

Esta implementación proporciona un SplashActivity moderno y atractivo que reproduce un video introductorio antes de transitar automáticamente a la pantalla principal de la aplicación. El diseño implementa la configuración edge-to-edge para una experiencia visual moderna y fluida.

## Características Implementadas

### 1. SplashActivity
- **Reproducción de Video**: Utiliza `VideoView` para reproducir `intro.mp4` desde `res/raw/`
- **Transición Automática**: Pasa automáticamente a `MainActivity` después de completar el video
- **Manejo de Errores**: Incluye manejo robusto de errores de video con fallback a transición automática
- **Gestión de Ciclo de Vida**: Maneja correctamente pausa/reanudación del video

### 2. EdgeToEdgeHelper
- **Clase Utilitaria Reutilizable**: Gestiona la configuración edge-to-edge de manera centralizada
- **Compatibilidad**: Compatible con Android API 26-36
- **Métodos Estáticos**: Proporciona métodos fáciles de usar para configurar edge-to-edge

### 3. Configuración Edge-to-Edge
- **Tema Personalizado**: Tema específico para SplashActivity con barras transparentes
- **Insets Automáticos**: Manejo automático de insets del sistema para diferentes tamaños de pantalla
- **Experiencia Inmersiva**: Proporciona una experiencia visual moderna y atractiva

## Estructura de Archivos

```
app/src/main/
├── java/com/rugedit/misenvios/
│   ├── SplashActivity.java          # Actividad principal del splash
│   ├── MainActivity.java            # Actividad principal (actualizada)
│   └── EdgeToEdgeHelper.java        # Clase utilitaria edge-to-edge
├── res/
│   ├── layout/
│   │   └── activity_splash.xml      # Layout del splash
│   ├── raw/
│   │   └── intro.mp4                # Video introductorio
│   └── values/
│       ├── themes.xml               # Temas (actualizado)
│       └── strings.xml              # Strings (actualizado)
└── AndroidManifest.xml              # Manifest (actualizado)
```

## Flujo de Funcionamiento

1. **Inicio**: La aplicación inicia con `SplashActivity`
2. **Configuración Edge-to-Edge**: Se aplica la configuración edge-to-edge
3. **Carga de Video**: Se carga y reproduce `intro.mp4`
4. **Indicador de Carga**: Se muestra mientras se prepara el video
5. **Reproducción**: El video se reproduce automáticamente
6. **Transición**: Al completarse, transita automáticamente a `MainActivity`
7. **Finalización**: `SplashActivity` se finaliza para evitar regresos

## Uso de EdgeToEdgeHelper

### Configuración Básica
```java
EdgeToEdgeHelper.enableEdgeToEdge(activity);
```

### Configuración Completa
```java
EdgeToEdgeHelper.setupCompleteEdgeToEdge(activity, mainView);
```

### Configuración Personalizada
```java
EdgeToEdgeHelper.enableEdgeToEdge(activity);
EdgeToEdgeHelper.setupEdgeToEdgeInsets(mainView);
```

## Consideraciones Técnicas

### Compatibilidad
- **API Mínima**: 26 (Android 8.0)
- **API Objetivo**: 36 (Android 14)
- **Bibliotecas**: Utiliza bibliotecas estándar de AndroidX

### Rendimiento
- **Video**: Optimizado para reproducción fluida
- **Memoria**: Limpieza adecuada de recursos en `onDestroy`
- **Transiciones**: Animaciones suaves entre actividades

### Experiencia de Usuario
- **Edge-to-Edge**: Diseño moderno e inmersivo
- **Responsive**: Adaptable a diferentes tamaños de pantalla
- **Accesibilidad**: Manejo de errores y indicadores visuales

## Personalización

### Cambiar Video
Reemplazar `res/raw/intro.mp4` con tu video deseado.

### Modificar Tiempo de Transición
Ajustar `SPLASH_DELAY` en `SplashActivity.java`.

### Personalizar Tema
Modificar `Theme.Misenvios.Splash` en `themes.xml`.

## Pruebas

### Casos de Prueba Recomendados
1. **Reproducción Normal**: Verificar que el video se reproduzca correctamente
2. **Transición Automática**: Confirmar paso automático a MainActivity
3. **Manejo de Errores**: Probar con video corrupto o inexistente
4. **Orientación**: Verificar comportamiento en diferentes orientaciones
5. **Edge-to-Edge**: Confirmar configuración edge-to-edge en diferentes dispositivos

### Dispositivos de Prueba
- Dispositivos con notch
- Dispositivos con barras de navegación gestuales
- Diferentes densidades de pantalla
- Versiones de Android 8.0+ (API 26+)

## Mantenimiento

### Actualizaciones
- Mantener compatibilidad con nuevas versiones de Android
- Actualizar bibliotecas de soporte según sea necesario
- Revisar cambios en APIs de edge-to-edge

### Debugging
- Logs disponibles en `SplashActivity` para debugging
- Manejo de errores con fallbacks apropiados
- Indicadores visuales para estados de carga y error
