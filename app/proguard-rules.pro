# Firestore crea y lee el modelo por reflexión: se conserva completo (además de @Keep).
-keep class com.sergio.prototipohabitos.data.Habito { *; }
-keepattributes *Annotation*, Signature

# Elimina del release las llamadas a logs de depuración.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
