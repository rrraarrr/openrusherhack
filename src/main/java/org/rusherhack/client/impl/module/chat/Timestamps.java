package org.rusherhack.client.impl.module.chat;
import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class Timestamps extends ToggleableModule {
   private final ColorSetting timeColor = new ColorSetting("Time Color", new Color(ChatFormatting.GRAY.getColor(), false)).setAlphaAllowed(false);
   private final ColorSetting punctuationColor = new ColorSetting("Punctuation Color", new Color(ChatFormatting.DARK_GRAY.getColor(), false)).setAlphaAllowed(false);
   private final BooleanSetting seconds = new BooleanSetting("Seconds", true).setVisibility(() -> !(Boolean)this.advanced.getValue());
   private final EnumSetting<TimestampsPunctuation> punctuation = new EnumSetting<>("Punctuation", TimestampsPunctuation.ARROW);
   public static Timestamps INSTANCE;
   private final BooleanSetting booleanSetting = new BooleanSetting("24hr", false).setVisibility(() -> !(Boolean)this.advanced.getValue());
   private final StringSetting format = new StringSetting("Format", "HH:mm:ss").setNameVisible(false);
   private final BooleanSetting milliseconds = new BooleanSetting("Milliseconds", false).setVisibility(() -> !(Boolean)this.advanced.getValue());
   private final BooleanSetting space = new BooleanSetting("Space", true);
   private final BooleanSetting aMPM = new BooleanSetting("AM/PM", true).setVisibility(() -> !(Boolean)this.booleanSetting.getValue() && !(Boolean)this.advanced.getValue());
   private final BooleanSetting advanced = new BooleanSetting("Advanced", false);

   @Subscribe(priority = -999)
   private void onAddChat(EventAddChat event) {
      if (!event.getChatComponent().getString().startsWith("[rusherhack]")) {
         event.setChatComponent(this.formatTimestamp().append(event.getChatComponent()));
      }
   }

   public MutableComponent formatTimestamp() {
      MutableComponent component = Component.empty();
      MutableComponent component2 = Component.literal(this.createDateFormat().format(new Date())).setStyle(Style.EMPTY.withColor(this.timeColor.getValueRGB()));
      Style style = Style.EMPTY.withColor(this.punctuationColor.getValueRGB());
      component.append(Component.literal(this.punctuation.getValue().prefix).setStyle(style));
      component.append(component2);
      component.append(Component.literal(this.punctuation.getValue().suffix + (this.space.getValue() ? " " : "")).setStyle(style));
      return component;
   }

   public SimpleDateFormat createDateFormat() {
      if ((Boolean)this.advanced.getValue()) {
         return new SimpleDateFormat((String)this.format.getValue());
      }

      String str = this.booleanSetting.getValue() ? "H:mm" : "h:mm";
      if ((Boolean)this.seconds.getValue()) {
         str = str + ":ss";
      }

      if ((Boolean)this.milliseconds.getValue()) {
         str = str + ".SSS";
      }

      if ((Boolean)this.aMPM.getValue() && !(Boolean)this.booleanSetting.getValue()) {
         str = str + " a";
      }

      return new SimpleDateFormat(str);
   }

   public Timestamps() {
      super("Timestamps", "Adds time stamps to chat messages", ModuleCategory.CHAT);
      this.advanced.addSubSettings(new Setting[]{this.format});
      this.registerSettings(this.timeColor, this.advanced, this.booleanSetting, this.seconds, this.milliseconds, this.aMPM, this.punctuation, this.punctuationColor, this.space);
      INSTANCE = this;
   }
}
