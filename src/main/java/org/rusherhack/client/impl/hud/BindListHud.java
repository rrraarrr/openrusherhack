package org.rusherhack.client.impl.hud;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map.Entry;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class BindListHud extends ListHudElement {
   final ColorSetting enabled = new ColorSetting("Enabled", Color.GREEN);
   final ColorSetting disabled = new ColorSetting("Disabled", Color.RED);
   private final EnumSetting<BindListHudFilter> filter = new EnumSetting<>("Filter", BindListHudFilter.NONE);
   private final BooleanSetting showHidden = new BooleanSetting("ShowHidden", true);

   @Override
   public void tick() {
      super.tick();
      ArrayList list = new ArrayList();
      ObjectIterator it = RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().entrySet().iterator();

      label40:
      while (true) {
         ObjectIterator it2 = it;

         while (it2.hasNext()) {
            IBindable bindable;
            if (!((bindable = (IBindable)((Entry)it.next()).getKey()) instanceof ToggleableModule)) {
               continue label40;
            }

            ToggleableModule module = (ToggleableModule)bindable;
            if (!this.shouldDisplayModule(module)) {
               it2 = it;
            } else {
               list.add(module);
               it2 = it;
            }
         }

         Iterator it3 = this.getMembers().iterator();

         while (it3.hasNext()) {
            ListHudElement$ListItem listItem;
            if ((listItem = (ListHudElement$ListItem)it3.next()) instanceof BindListItem) {
               BindListItem bindListItem = (BindListItem)listItem;
               list.remove(bindListItem.toggleableModule);
            }
         }

         Iterator it4 = list.iterator();

         while (it4.hasNext()) {
            ToggleableModule module2 = (ToggleableModule)it4.next();
            this.add(new BindListItem(this, this, module2));
         }

         return;
      }
   }

   public BindListHud() {
      super("BindList");
      this.setDescription("Lists all of the registered keybinds");
      super.color.setHidden(true);
      super.colorMode.setHidden(true);
      this.registerSettings(this.enabled, this.disabled, this.showHidden, this.filter);
   }

   boolean shouldDisplayModule(ToggleableModule module) {
      if (module.getCategory().equals(ModuleCategory.CLIENT)) {
         return false;
      }

      if (!module.isDrawn() && !(Boolean)this.showHidden.getValue()) {
         return false;
      }

      IKey key;
      if ((key = (IKey)RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().get(module)) != null && !(key instanceof NullKey)) {
         switch ((BindListHudFilter)this.filter.getValue()) {
            case NONE:
               return true;
            case ENABLED:
               return module.isToggled();
            case DISABLED:
               if (!module.isToggled()) {
                  return true;
               }

               return false;
            default:
               throw new MatchException(null, null);
         }
      } else {
         return false;
      }
   }
}
