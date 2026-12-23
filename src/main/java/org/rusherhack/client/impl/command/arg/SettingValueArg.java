package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.Setting$SettingCommand;
import org.rusherhack.core.setting.Setting$ValueHolder;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.StringUtils;

public final class SettingValueArg implements IArg<Setting$ValueHolder> {
   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Setting setting;
      if ((setting = this.resolveSetting(sink)) == null) {
         return list;
      }

      if (setting instanceof BooleanSetting) {
         list.add("true");
         list.add("false");
         return list;
      }

      if (setting instanceof EnumSetting) {
         Enum[] enums;
         int n = (enums = (Enum[])((Enum)((EnumSetting)setting).getValue()).getClass().getEnumConstants()).length;

         for (int i = 0; i < n; i++) {
            String str2;
            if ((str2 = StringUtils.toTitleCase(enums[i].name())).toLowerCase().contains(str.toLowerCase())) {
               list.add(str2);
            }
         }
      } else if (setting instanceof StringSetting) {
         Iterator it = ((StringSetting)setting).getOptions().iterator();

         while (it.hasNext()) {
            String str3;
            if ((str3 = (String)it.next()).toLowerCase().contains(str.toLowerCase())) {
               list.add(str3);
            }
         }
      } else if (setting instanceof ColorSetting) {
         Iterator it2 = ColorUtils.COLOR_MAP.keySet().iterator();

         while (it2.hasNext()) {
            String[] strings;
            if ((strings = (String[])it2.next())[0].toLowerCase().contains(str.toLowerCase())) {
               list.add(strings[0]);
            }
         }
      }

      return list;
   }

   public Setting$ValueHolder parseValueHolder(CommandProcessingSink sink, String str) {
      Setting setting = this.resolveSetting(sink);
      Object obj = null;
      if (setting == null) {
         throw new ArgumentException("No setting found");
      }

      int n;
      label65: {
         if (str.isEmpty()) {
            if (setting instanceof BooleanSetting) {
               BooleanSetting setting2 = (BooleanSetting)setting;
               obj = !(Boolean)setting2.getValue();
               break label65;
            }

            if (!(setting instanceof EnumSetting)) {
               throw new ArgumentException("No setting value was provided");
            }

            EnumSetting setting3;
            Enum[] enums = (Enum[])((Enum)(setting3 = (EnumSetting)setting).getValue()).getClass().getEnumConstants();
            n = ((Enum)setting3.getValue()).ordinal();
            int n2;
            n = n2 = n + 1;
            int n3 = enums.length;
            if (n > n3 - 1) {
               obj = enums[0];
            } else {
               obj = enums[n2];
            }
         } else {
            if (setting instanceof EnumSetting setting4 && str.contains(",")) {
               String[] strings = str.split(",");
               int n4 = 0;
               int n5;
               n = n5 = 0;

               while (true) {
                  if (n < strings.length) {
                     if (!((Enum)setting4.getValue()).name().equalsIgnoreCase(strings[n5]) && !setting4.getDisplayValue().equalsIgnoreCase(strings[n5])) {
                        n = ++n5;
                        continue;
                     }

                     n = n4 = n5 + 1;
                     break;
                  }

                  n = n4;
                  break;
               }

               if (n >= strings.length) {
                  n4 = 0;
               }

               obj = setting4.parseValue(strings[n4], false);
            }

            if (obj == null) {
               obj = setting.parseValue(str, false);
            }
         }

         Object obj2 = obj;
      }

      if (obj != null) {
         return new Setting$ValueHolder(setting, obj);
      } else {
         throw new ArgumentException("Failed to set " + setting.getName() + " to " + str);
      }
   }

   private Setting<?> resolveSetting(CommandProcessingSink sink) {
      Setting setting = null;
      Iterator it = sink.getCurrentEntry().getParsedArguments().values().iterator();

      while (it.hasNext()) {
         Object obj;
         if ((obj = it.next()) instanceof Setting) {
            setting = (Setting)obj;
         }
      }

      Setting$SettingCommand settingCommand;
      AbstractCommand cmd;
      return (cmd = sink.getCommandData().getCommand()) instanceof Setting$SettingCommand ? (settingCommand = (Setting$SettingCommand)cmd).getSetting() : setting;
   }
   public org.rusherhack.core.setting.Setting$ValueHolder parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseValueHolder(_a0, _a1); }
}
