package org.rusherhack.core.locale;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.rusherhack.core.interfaces.INamed;

public final class Language implements INamed {
   private final Locale locale;
   private final HashMap<String, String> map = new HashMap<>();
   private final String name;
   private String displayName;

   @Override
   public String getName() {
      return this.name;
   }

   public Language(String str, String str2, Locale locale2) {
      this.name = str;
      this.displayName = str2;
      this.locale = locale2;
   }

   public String translate(String str) {
      return this.map.get(str);
   }

   public Map<String, String> getMap() {
      return this.map;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof Language language && this.name.equals(language.name) && this.locale.equals(language.locale)) {
         return true;
      } else {
         return false;
      }
   }

   public Language(String str, String str2) {
      this(str, str2, Locale.forLanguageTag(str));
   }

   public void add(String str, String str2) {
      this.map.put(str, str2);
   }

   public static Language getDefaultLanguage() {
      return new Language(Locale.getDefault());
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   @Override
   public int hashCode() {
      return this.name.hashCode() ^ this.locale.hashCode();
   }

   public Language(String str, Locale locale2) {
      this(str, locale2.getDisplayLanguage(), locale2);
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   public Language(Locale locale2) {
      this(locale2.toLanguageTag(), locale2.getDisplayLanguage(), locale2);
   }

   public String translate(String str, String str2) {
      return this.map.getOrDefault(str, str2);
   }

   public Locale getLocale() {
      return this.locale;
   }
}
