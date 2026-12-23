package org.rusherhack.client.impl.hud;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.bind.key.IKey;

public final class BindListItem extends ListHudElement$ListItem {
   final ToggleableModule toggleableModule;
   public final BindListHud bindListHud;

   @Override
   public int getColor(int n) {
      return this.toggleableModule.isToggled() ? this.bindListHud.enabled.getValue().getRGB() : this.bindListHud.disabled.getValue().getRGB();
   }

   @Override
   public boolean shouldRemove() {
      if (!this.bindListHud.shouldDisplayModule(this.toggleableModule)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Component getText() {
      String name = this.toggleableModule.getName();
      IKey key;
      if ((key = (IKey)RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().get(this.toggleableModule)) != null) {
         boolean flag = !(key instanceof KeyboardKey);

         name = name.concat(" [" + key.getLabel(flag) + "]");
      }

      return Component.literal(name);
   }

   public BindListItem(BindListHud bindListHud2, ListHudElement listHudElement, ToggleableModule module) {
      super(bindListHud2, listHudElement);
      this.bindListHud = bindListHud2;
      this.toggleableModule = module;
   }
}
