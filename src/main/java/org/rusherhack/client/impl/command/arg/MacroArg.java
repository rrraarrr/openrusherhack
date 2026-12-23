package org.rusherhack.client.impl.command.arg;
import org.rusherhack.client.impl.manager.Macro;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class MacroArg implements IArg<Macro> {

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = RusherHackClient.rusherHackClient.getMacroManager().getMacros().iterator();

      while (it.hasNext()) {
         Macro macro;
         if ((macro = (Macro)it.next()).getName().toLowerCase().contains(str.toLowerCase())) {
            list.add(macro.getName());
         }
      }

      return list;
   }

   public Macro parseMacro(CommandProcessingSink sink, String str) {
      Macro macro;
      if ((macro = RusherHackClient.rusherHackClient.getMacroManager().getMacro(str)) == null) {
         throw new ArgumentException("Unknown macro: " + str);
      } else {
         return macro;
      }
   }
   public org.rusherhack.client.impl.manager.Macro parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseMacro(_a0, _a1); }
}
