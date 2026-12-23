package org.rusherhack.client.impl.module.chat;
import java.util.Random;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class ChatAppend extends ToggleableModule {
   private final StringSetting separatorText;
   private final BooleanSetting between = new BooleanSetting("Between", false);
   private final BooleanSetting prefix = new BooleanSetting("Prefix", false);
   private final BooleanSetting separator = new BooleanSetting("Separator", true);
   private final BooleanSetting suffix = new BooleanSetting("Suffix", true);
   private final BooleanSetting custom = new BooleanSetting("Custom", "Enable the ability to use custom text", false);
   private final BooleanSetting random = new BooleanSetting("Random", "Append a random number at the end of your message", false);
   private final StringSetting text = new StringSetting("Text", "rusherhack");
   private final String defaultSuffix;

   public ChatAppend() {
      super("ChatAppend", "Automatically adds text to your chat messages", ModuleCategory.CHAT);
      this.separatorText = new StringSetting("Separator text", "|").setVisibility(this.separator::getValue);
      this.defaultSuffix = "ʳᵘˢʰᵉʳʰᵃᶜᵏ";
      this.custom.addSubSettings(new Setting[]{this.text});
      this.separator.addSubSettings(new Setting[]{this.separatorText});
      this.registerSettings(this.custom, this.random, this.prefix, this.suffix, this.between, this.separator);
   }

   private String buildAppendText() {
      String str;
      ChatAppend chatAppend;
      if ((Boolean)this.custom.getValue()) {
         str = (String)this.text.getValue();
         chatAppend = this;
      } else {
         str = "ʳᵘˢʰᵉʳʰᵃᶜᵏ";
         chatAppend = this;
      }

      return str + (chatAppend.random.getValue() ? " " + new Random().nextInt(10000) : "");
   }

   @Subscribe
   private void onChatMessage(EventChatMessage event) {
      if (!event.getMessage().startsWith("#")) {
         String text2 = event.getMessage();
         String str = this.separator.getValue() ? " " + ((String)this.separatorText.getValue()).trim() + " " : " ";
         if ((Boolean)this.between.getValue()) {
            text2 = text2.replace(" ", str + this.buildAppendText() + str);
         }

         if ((Boolean)this.prefix.getValue()) {
            text2 = this.buildAppendText() + str + text2;
         }

         if ((Boolean)this.suffix.getValue()) {
            text2 = text2 + str + this.buildAppendText();
         }

         event.setMessage(text2);
      }
   }
}
