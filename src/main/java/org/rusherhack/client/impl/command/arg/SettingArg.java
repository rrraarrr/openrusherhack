package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import org.rusherhack.client.api.feature.command.FeatureCommand;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.Setting;

public final class SettingArg implements IArg<Setting<?>> {
   private IFeatureConfigurable resolveFeature(CommandProcessingSink sink) {
      AbstractCommand cmd;
      if ((cmd = sink.getCommandData().getCommand()) instanceof FeatureCommand) {
         FeatureCommand featureCommand;
         return (featureCommand = (FeatureCommand)cmd).getFeature();
      }

      IFeatureConfigurable featureConfigurable = null;
      Iterator it = sink.getCurrentEntry().getParsedArguments().entrySet().iterator();

      while (it.hasNext()) {
         CommandData$ArgumentData argumentData;
         Entry entry;
         Object obj;
         if ((
               (argumentData = (CommandData$ArgumentData)(entry = (Entry)it.next()).getKey()).type().equals(IFeature.class)
                  || argumentData.type().equals(IFeatureConfigurable.class)
            )
            && (obj = entry.getValue()) instanceof IFeatureConfigurable) {
            featureConfigurable = (IFeatureConfigurable)obj;
         }
      }

      return featureConfigurable;
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      IFeatureConfigurable featureConfigurable;
      if ((featureConfigurable = this.resolveFeature(sink)) != null) {
         String str2 = str.toLowerCase().replace(":", ".").replace(" ", "_");
         Iterator it = featureConfigurable.getSettings().iterator();

         while (it.hasNext()) {
            Setting setting;
            if (!((setting = (Setting)it.next()) instanceof NullSetting) && setting.getName().toLowerCase().contains(str2)) {
               list.add(setting.getName());
            }

            Iterator it2 = this.collectSubSettings(setting).iterator();

            while (it2.hasNext()) {
               Setting setting2;
               if (!((setting2 = (Setting)it2.next()) instanceof NullSetting) && setting2.getFullName().toLowerCase().contains(str2)) {
                  list.add(setting2.getFullName());
               }
            }
         }
      }

      return list;
   }

   private List<Setting<?>> collectSubSettings(Setting<?> setting) {
      ArrayList list = new ArrayList();
      Iterator it = setting.getSubSettings().iterator();

      while (it.hasNext()) {
         Setting setting2 = (Setting)it.next();
         list.add(setting2);
         list.addAll(this.collectSubSettings(setting2));
      }

      return list;
   }

   public Setting<?> parseSetting(CommandProcessingSink sink, String str) {
      IFeatureConfigurable featureConfigurable;
      if ((featureConfigurable = this.resolveFeature(sink)) == null) {
         throw new ArgumentException("Unknown context");
      }

      Setting setting;
      if ((setting = featureConfigurable.getSetting(str)) != null) {
         return setting;
      }

      Object[] args = new Object[]{str, null};
      args[1] = featureConfigurable.getName();
      throw new ArgumentException(String.format("Setting %s not found for feature %s", args));
   }
   public org.rusherhack.core.setting.Setting parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseSetting(_a0, _a1); }
}
