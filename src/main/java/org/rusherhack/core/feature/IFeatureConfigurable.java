package org.rusherhack.core.feature;

import java.util.Iterator;
import java.util.List;
import org.rusherhack.core.setting.Setting;

public interface IFeatureConfigurable extends IFeature {
   String eb = "\u001aD";

   default void registerSettings(Setting<?>... setting) {
      Setting[] settings = setting;
      int n = setting.length;

      for (int i = 0; i < n; ) {
         Setting setting2 = settings[i];
         this.getSettings().add(setting2);
         i++;
         setting2.setAttachedFeature(this);
      }
   }

   List<Setting<?>> getSettings();

   default Setting<?> getSetting(String str) {
      String[] strings;
      String str2 = (strings = str.replace(":", ".").split("\\."))[0];
      Iterator it = this.getSettings().iterator();

      while (it.hasNext()) {
         String[] strings2;
         Setting setting;
         int n = (strings2 = (setting = (Setting)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings2[i].equalsIgnoreCase(str2)) {
               int n2 = strings.length;
               if (n2 > 1) {
                  int n3 = str2.length();
                  return setting.getSubSetting(str.substring(n3 + 1));
               }

               return setting;
            }
         }
      }

      return null;
   }

   @Override
   default boolean reset() {

      for (Iterator it = this.getSettings().iterator(); it.hasNext(); ) {
         ((Setting)it.next()).reset();
      }

      return true;
   }
}
