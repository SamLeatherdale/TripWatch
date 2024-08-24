# Protobuf
-keep class * extends com.google.protobuf.* { *; }
-keepclassmembers class * extends com.google.protobuf.* { *; }

# OpenAPI
-keep class org.openapitools.client.apis.* { *; }

# With R8 full mode generic signatures are stripped for classes that are not
# kept. Suspend functions are wrapped in continuations where the type argument
# is used.
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation