# Rules for the shrunk release build.
#
# Room, Hilt and DataStore ship their own consumer rules. The backup file and
# the type-safe navigation routes are kotlinx.serialization models, whose
# generated serializers are reached by name, so they must survive shrinking.

-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# Generated serializers keep their INSTANCE field and their descriptor is built
# from the companion, so both have to stay reachable.
-keepclassmembers class **$$serializer {
    *** INSTANCE;
}

-keepclasseswithmembers class com.mzarmehi1390.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# The navigation routes are looked up by their serializer, not by reflection,
# so keeping the generated serializers is enough; the route classes themselves
# may be renamed.
-dontnote kotlinx.serialization.**

# Optional annotations referenced by Kotlin metadata that R8 cannot see.
-dontwarn org.jetbrains.annotations.**
