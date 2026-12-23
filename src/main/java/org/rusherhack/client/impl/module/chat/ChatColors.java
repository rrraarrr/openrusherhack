package org.rusherhack.client.impl.module.chat;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ChatColors extends ToggleableModule {
   public ChatColors() {
      super("ChatColors", "Shows chat colors in chat clientside", ModuleCategory.CHAT);
   }

   @Subscribe
   private void onAddChat(EventAddChat event) {
      String str;
      if ((str = event.getChatComponent().getString()).contains("&")) {
         event.setChatComponent(Component.literal(str.replace("&", "§")));
      }
   }
}
