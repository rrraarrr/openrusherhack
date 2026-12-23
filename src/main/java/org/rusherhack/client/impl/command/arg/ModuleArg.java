package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class ModuleArg implements IArg<IModule> {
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

      return list;
   }

   public IModule parseModule(CommandProcessingSink sink, String str) {
      Optional opt;
      if ((opt = RusherHackAPI.getModuleManager().getFeature(str)).isPresent()) {
         return (IModule)opt.get();
      }

      throw new ArgumentException(String.format("Module \"%s\" not found", new Object[]{str}));
   }
   public org.rusherhack.client.api.feature.module.IModule parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseModule(_a0, _a1); }
}
