package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.IHudElement;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.feature.IFeature;

public final class FeatureArg implements IArg<IFeature> {
   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = RusherHackAPI.getModuleManager().getFeatures().iterator();

      while (it.hasNext()) {
         String[] strings;
         int n = (strings = ((IModule)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            String str2;
            if ((str2 = strings[i]).toLowerCase().contains(str.toLowerCase())) {
               list.add(str2);
               break;
            }
         }
      }

      Iterator it2 = RusherHackAPI.getHudManager().getFeatures().iterator();

      while (it2.hasNext()) {
         String[] strings2;
         int n2 = (strings2 = ((IHudElement)it2.next()).getAliases()).length;

         for (int j = 0; j < n2; j++) {
            String str3;
            if ((str3 = strings2[j]).toLowerCase().contains(str.toLowerCase())) {
               list.add(str3);
               break;
            }
         }
      }

      Iterator it3 = RusherHackAPI.getWindowManager().getFeatures().iterator();

      while (it3.hasNext()) {
         String[] strings3;
         int n3 = (strings3 = ((IFeature)it3.next()).getAliases()).length;

         for (int k = 0; k < n3; k++) {
            String str4;
            if ((str4 = strings3[k]).toLowerCase().contains(str.toLowerCase())) {
               list.add(str4);
               break;
            }
         }
      }

      return list;
   }

   public IFeature parseFeature(CommandProcessingSink sink, String str) {
      Optional opt;
      if ((opt = RusherHackAPI.getModuleManager().getFeature(str)).isPresent()) {
         return (IFeature)opt.get();
      }

      Optional opt2;
      if ((opt2 = RusherHackAPI.getHudManager().getFeature(str)).isPresent()) {
         return (IFeature)opt2.get();
      }

      Optional opt3;
      if ((opt3 = RusherHackAPI.getWindowManager().getFeature(str)).isPresent()) {
         return (IFeature)opt3.get();
      }

      Optional opt4;
      if ((opt4 = RusherHackAPI.getCommandManager().getFeature(str)).isPresent()) {
         return (IFeature)opt4.get();
      }

      throw new ArgumentException(String.format("Feature \"%s\" not found", new Object[]{str}));
   }
   public org.rusherhack.core.feature.IFeature parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseFeature(_a0, _a1); }
}
