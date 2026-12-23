package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.gui.screen.ClickGuiScreen;
import org.rusherhack.client.impl.setting.ClickGuiScaleSetting;
import org.rusherhack.client.impl.command.ClickGUICommand;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ClickGUI extends ToggleableModule {
   public static ClickGUI INSTANCE;
   public static final BooleanSetting booleanSetting;
   public static final NumberSetting<Float> scale = new ClickGuiScaleSetting("Scale", "Change how big the ClickGUI is", 1.0F, 0.0F, 1.0F);

   static {
      BooleanSetting setting = new BooleanSetting("AllowExternalModulesInDefaultCategories", false);
      booleanSetting = setting.setHidden(true);
   }

   @Override
   public void onEnable() {
      ClickGuiScreen clickGuiScreen = RusherHackClient.rusherHackClient.getThemeManager().getOrCreateClickGuiScreen();
      clickGuiScreen.setParentScreen(Globals.mc.screen);
      Globals.mc.setScreen(clickGuiScreen);
      this.toggle();
   }

   public ClickGUI() {
      super("ClickGUI", "Screen to configure modules", ModuleCategory.CLIENT);
      String[] strings = new String[]{"gui", null, null};
      strings[1] = "click";
      strings[2] = "menu";
      this.addAliases(strings);
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getBindManager().setBind(this, new KeyboardKey(80));
      this.setNotify(false);
      this.registerSettings(scale, booleanSetting);
   }

   @Override
   public boolean reset() {
      boolean flag = super.reset();
      RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().setDefaultPositions();
      return flag;
   }

   public ModuleCommand createClickGuiCommand() {
      return new ClickGUICommand(this, this);
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createClickGuiCommand(); }
}
