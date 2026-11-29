# MoneyTrack - Proyecto Base Completo (UPIICSA - 5CM52)

## ¿Qué ya incluye este ZIP?
1. **Arquitectura MVVM + Repository** (`com.ipn.upiicsa.moneytrack`).
2. **Base de datos local Room (SQLite)** + **DataStore** para presupuesto mensual.
3. **Resiliencia Offline-First (Modo Avión)**: Guarda al instante en Room y sincroniza con **Firebase Firestore + Storage** al tener red.
4. **Explotación de Hardware**: Cámara con `FileProvider` y manejo seguro de permisos denegados.
5. **Notificaciones Locales**: Alerta automática al alcanzar el 80% o 100% del presupuesto.
6. **Gráficas**: Medidor circular de Salud Financiera y gráfica de dona por categorías.

## Pasos para ejecutar en Android Studio
1. Descomprime esta carpeta `MoneyTrack` y ábrela en Android Studio (`File > Open`).
2. Entra a Firebase Console, crea el proyecto con el paquete `com.ipn.upiicsa.moneytrack`, activa **Firestore** y **Storage** en modo prueba, descarga `google-services.json` y pégalo dentro de `MoneyTrack/app/`.
3. Presiona `Sync Project with Gradle Files` y córrelo en tu teléfono físico.
4. Para generar el APK firmado: `Build > Generate Signed Bundle / APK > APK`.
