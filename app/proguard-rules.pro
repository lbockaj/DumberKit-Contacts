# ez-vcard
-keep,includedescriptorclasses class ezvcard.property.** { *; }
-keep enum ezvcard.VCardVersion { *; }
-dontwarn ezvcard.io.json.**
-dontwarn freemarker.**
-keep class ezvcard.parameter.** {
    <init>(...);
}

# Customization screen: its themes keep the launcher icon color (helpers/KeepIconColor.kt)
-keepclassmembers class org.fossify.commons.activities.CustomizationActivity {
    private java.util.LinkedHashMap predefinedThemes;
    private int curAppIconColor;
}

# Contacts cache (helpers/ContactsCache.kt): Gson needs the field types of the contact models, including the element
# types of their lists (phone numbers, emails…), else it reads them back as plain maps
-keepattributes Signature
-keepclassmembers,allowobfuscation class org.fossify.commons.models.** {
    <fields>;
}
