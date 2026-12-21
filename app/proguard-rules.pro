# Spend & Do — R8 rules for the release build (minify + resource shrinking).
#
# Most libraries ship their own consumer rules, so they need nothing here:
#   - Hilt / Dagger: generated components and @HiltViewModel factories
#   - Room: generated AppDatabase_Impl and DAO implementations (entities don't need @Keep)
#   - Kotlin coroutines, Compose, AndroidX Lifecycle / Navigation
#   - kotlinx.serialization: keeps serializer() and companions of @Serializable classes
# Only add a rule here when something is accessed by reflection or by name and no library covers it.

# --- Crash reports ---------------------------------------------------------
# Keep line numbers so release stack traces can be de-obfuscated with mapping.txt
# (app/build/outputs/mapping/release/), and hide the original source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Kotlin metadata / generics --------------------------------------------
# Needed by kotlinx.serialization and Kotlin reflection on generic signatures and annotations.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# --- Type-safe navigation routes -------------------------------------------
# Compose Navigation builds route strings from each @Serializable route's serial name, which defaults
# to its class name, and looks up serializers for route classes at runtime. Keeping the route names
# stable avoids broken back stacks restored from saved state, and keeps the serializers and object
# INSTANCE fields that navigation resolves by reflection.
-keep,allowoptimization class com.example.spenddo.navigation.Route { *; }
-keep,allowoptimization class com.example.spenddo.navigation.Route$* { *; }

# Enums (values()/valueOf()) and annotations are already kept by proguard-android-optimize.txt.
