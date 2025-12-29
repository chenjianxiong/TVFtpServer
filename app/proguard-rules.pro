# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep FTP server classes
-keep class org.apache.ftpserver.** { *; }
-keep class org.apache.mina.** { *; }

# Keep reflection-based classes
-keepattributes Signature
-keepattributes *Annotation*
