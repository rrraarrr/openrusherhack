package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class GreenText extends ToggleableModule {
   private final BooleanSetting space = new BooleanSetting("Space", true);

   @Subscribe(priority = -999)
   private void onChatMessage(EventChatMessage event) {
      if (!event.getMessage().startsWith("#")) {
         String str;
         EventChatMessage event2;
         if ((Boolean)this.space.getValue()) {
            str = " ";
            event2 = event;
         } else {
            str = "";
            event2 = event;
         }

         event.setMessage(">" + str + event2.getMessage());
      }
   }

   public GreenText() {
      super("GreenText", "Puts '>' in front of your messages", ModuleCategory.CHAT);
      this.registerSettings(new Setting[]{this.space});
   }
}
