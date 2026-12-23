package org.rusherhack.client.impl.render;

import org.rusherhack.client.impl.module.client.LanguageModule;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.locale.Language;

public record FontFamily(String name, FontFileEntry r, FontFileEntry fontFileEntry, FontFileEntry fontFileEntry2, FontFileEntry fontFileEntry3) implements INamed, IHideable {
   public FontFileEntry getDefaultEntry() {
      if (this.getR() != null) {
         return this.getR();
      } else if (this.getFontFileEntry() != null) {
         return this.getFontFileEntry();
      } else if (this.getFontFileEntry2() != null) {
         return this.getFontFileEntry2();
      } else {
         return this.getFontFileEntry3() != null ? this.getFontFileEntry3() : null;
      }
   }

   public FontFileEntry getFontFileEntry() {
      return this.fontFileEntry;
   }

   @Override
   public boolean isHidden() {
      Language language = LanguageModule.INSTANCE.language.getValue();
      FontFileEntry fontFileEntry4;
      if ((fontFileEntry4 = this.getDefaultEntry()) != null) {
         char[] chars;
         int n = (chars = language.getLocale().getDisplayLanguage(language.getLocale()).toCharArray()).length;

         for (int i = 0; i < n; i++) {
            char ch = chars[i];
            if (!fontFileEntry4.font().canDisplay(ch)) {
               return true;
            }
         }
      }

      return false;
   }

   public String getFamilyName() {
      return this.name;
   }

   public FontFileEntry getFontFileEntry2() {
      return this.fontFileEntry2;
   }

   public FontFileEntry getR() {
      return this.r;
   }

   public FontFileEntry getFontFileEntry3() {
      return this.fontFileEntry3;
   }

   @Override
   public String getName() {
      return this.name;
   }
}
