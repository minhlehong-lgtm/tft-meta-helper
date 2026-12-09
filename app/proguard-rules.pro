# ProGuard rules for TFT Meta Helper
# Add project specific keep rules here if needed.
-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
