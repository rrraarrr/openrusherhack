package org.rusherhack.client.impl.manager;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.setting.Setting;

public final class MacroManager {
   public boolean removeMacroByName(String str) {
      Macro macro;
      if ((macro = this.getMacro(str)) == null) {
         return false;
      }

      RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().remove(macro);
      return true;
   }

   public List<Macro> getMacros() {
      ArrayList list = new ArrayList();
      ObjectIterator it = RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().keySet().iterator();

      while (it.hasNext()) {
         IBindable bindable;
         if ((bindable = (IBindable)it.next()) instanceof Macro) {
            Macro macro = (Macro)bindable;
            list.add(macro);
         }
      }

      return list;
   }

   public Macro createMacro(String str) {
      if (this.getMacro(str) != null) {
         return null;
      }

      Macro macro;
      (macro = new Macro()).setName(str);
      RusherHackClient.rusherHackClient.getBindManager().register(macro);
      return macro;
   }

   public boolean removeMacro(Macro macro) {
      RusherHackClient.rusherHackClient.getBindManager().unregister(macro);
      return true;
   }

   public Macro getMacro(String str) {
      Iterator it = this.getMacros().iterator();

      while (it.hasNext()) {
         Macro macro;
         if ((macro = (Macro)it.next()).getName().equalsIgnoreCase(str)) {
            return macro;
         }
      }

      return null;
   }
}
