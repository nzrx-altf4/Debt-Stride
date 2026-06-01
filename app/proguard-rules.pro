# ProGuard/R8 rules.
#
# Minification is currently disabled (minifyEnabled false), so no keep rules
# are strictly required yet. When you enable R8 for release builds, Firestore
# model POJOs must be kept so reflection-based (de)serialization keeps working:
#
# -keepclassmembers class com.debtstride.app.data.model.** {
#     <init>();
#     <fields>;
#     <methods>;
# }
