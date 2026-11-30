# Project-specific R8 rules. Retrofit, OkHttp, kotlinx.serialization, Room, Hilt and Coil
# ship their own consumer rules, so very little is needed here.

# Keep @Serializable DTO companions/serializers (belt and braces for kotlinx.serialization).
-keepclassmembers @kotlinx.serialization.Serializable class com.adidimri.foody.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# Jsoup references optional re2j classes.
-dontwarn com.google.re2j.**
