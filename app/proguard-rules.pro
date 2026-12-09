# HackKeys R8 rules.
# The IME service is bound by the system through the manifest; keep its public
# surface so the generated input-method entry point stays intact.
-keep class dev.hackkeys.ime.HackIme { *; }
-keep class dev.hackkeys.MainActivity { *; }
# Custom views are inflated reflectively by the platform in a few places.
-keep class dev.hackkeys.ui.** { <init>(android.content.Context, android.util.AttributeSet); }
