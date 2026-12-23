package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.manager.Macro;
import java.util.ArrayList;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.HudElement$Alignment;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class MacroListHud extends ListHudElement {
   final BooleanSetting commands = new BooleanSetting("Commands", true);

   public MacroListHud() {
      super("MacroList");
      this.setDescription("Lists all of your macros and their keybinds");
      this.registerSettings(new Setting[]{this.commands});
   }

   boolean shouldDisplayMacro(Macro macro) {
      IKey key;
      if ((key = (IKey)RusherHackAPI.getBindManager().getBindRegistry().get(macro)) != null && key != NullKey.INSTANCE) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void tick() {
      super.tick();
      ArrayList<Macro> list;
      (list = new ArrayList<>(RusherHackClient.rusherHackClient.getMacroManager().getMacros())).removeIf(a -> {
         if (!this.shouldDisplayMacro(a)) {
            return true;
         } else {
            return false;
         }
      });
      Iterator it = this.getMembers().iterator();

      while (it.hasNext()) {
         ListHudElement$ListItem listItem;
         if ((listItem = (ListHudElement$ListItem)it.next()) instanceof MacroListItem) {
            MacroListItem macroListItem = (MacroListItem)listItem;
            list.remove(macroListItem.macro);
         }
      }

      Iterator it2 = list.iterator();

      while (it2.hasNext()) {
         Macro macro = (Macro)it2.next();
         this.add(new MacroListItem(this, this, macro));
      }
   }

   @Override
   public HudElement$Alignment getAlignment() {
      return super.getAlignment();
   }
}
