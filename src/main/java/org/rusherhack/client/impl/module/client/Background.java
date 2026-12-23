package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.gui.screen.ClickGuiScreen;
import org.rusherhack.client.impl.gui.screen.HudEditorScreen;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import org.rusherhack.client.impl.setting.BackgroundBouncingLogoOption;
import org.rusherhack.client.impl.setting.BackgroundGradientOption;
import org.rusherhack.client.impl.setting.BackgroundParticlesOption;
import org.rusherhack.client.impl.command.BackgroundCommand;

import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRenderScreen;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.Setting;

public final class Background extends ToggleableModule {
   private final BooleanSetting chat = new BooleanSetting("Chat", true);
   private final BooleanSetting alwaysOn = new BooleanSetting("AlwaysOn", false);
   private final BooleanSetting clickGui = new BooleanSetting("ClickGui", true);
   private final BooleanSetting hudEditor = new BooleanSetting("HudEditor", true);
   private final BooleanSetting others = new BooleanSetting("Others", true);
   private final BackgroundParticlesOption backgroundParticlesOption = new BackgroundParticlesOption();
   private final BooleanSetting mainMenu = new BooleanSetting("MainMenu", true);
   private final NullSetting visibility = new NullSetting("Visibility");
   private final BackgroundBouncingLogoOption backgroundBouncingLogoOption = new BackgroundBouncingLogoOption();
   private final BooleanSetting windows = new BooleanSetting("Windows", true);
   private final BackgroundGradientOption backgroundGradientOption;

   public ModuleCommand createBackgroundCommand() {
      return new BackgroundCommand(this, this);
   }

   @Subscribe(priority = 1000)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.level != null) {
         IRenderer2D renderer = RusherHackAPI.getRenderer2D();
         if ((Boolean)this.backgroundGradientOption.getValue() && this.isScreenVisible(Globals.mc.screen)) {
            this.backgroundGradientOption.render(0, 0, event.getRenderContext(), renderer);
         }

         if ((Boolean)this.backgroundBouncingLogoOption.getValue() && ((Boolean)this.alwaysOn.getValue() || this.isScreenVisible(Globals.mc.screen))) {
            this.backgroundBouncingLogoOption.render(0, 0, event.getRenderContext(), renderer);
         }

         if ((Boolean)this.backgroundParticlesOption.getValue() && this.isScreenVisible(Globals.mc.screen)) {
            Globals.mc.getWindow();
            int n = (int)InputUtils.getMouseX();
            int n2 = (int)InputUtils.getMouseY();
            this.backgroundParticlesOption.render(n, n2, event.getRenderContext(), renderer);
         }
      }
   }

   @Subscribe(stage = Stage.ON)
   private void onRenderScreen(EventRenderScreen event) {
      if (Globals.mc.level == null && Globals.mc.screen != null && this.isScreenVisible(event.getScreen()) && Globals.mc.screen.equals(event.getScreen())) {
         IRenderer2D renderer = RusherHackAPI.getRenderer2D();
         RenderContext context = new RenderContext(event.getGraphics(), event.getPartialTick());
         if ((Boolean)this.backgroundGradientOption.getValue()) {
            this.backgroundGradientOption.render(0, 0, context, renderer);
         }

         if ((Boolean)this.backgroundBouncingLogoOption.getValue()) {
            this.backgroundBouncingLogoOption.render(0, 0, context, renderer);
         }

         if ((Boolean)this.backgroundParticlesOption.getValue()) {
            this.backgroundParticlesOption.render(event.getMouseX(), event.getMouseY(), context, renderer);
         }
      }
   }

   public Background() {
      super("Background", "Cool additions to the background of GUIs", ModuleCategory.CLIENT);
      this.backgroundGradientOption = new BackgroundGradientOption();
      this.backgroundBouncingLogoOption.addSubSettings(new Setting[]{this.alwaysOn});
      NullSetting nullSetting = this.visibility;
      Setting[] settings = new Setting[6];
      settings[0] = this.clickGui;
      settings[1] = this.hudEditor;
      settings[2] = this.windows;
      settings[3] = this.chat;
      settings[4] = this.mainMenu;
      settings[5] = this.others;
      nullSetting.addSubSettings(settings);
      this.registerSettings(this.backgroundParticlesOption, this.backgroundBouncingLogoOption, this.backgroundGradientOption, this.visibility);
   }

   private boolean isScreenVisible(Screen screen) {
      if (screen == null) {
         return false;
      } else if (screen instanceof ClickGuiScreen) {
         return (Boolean)this.clickGui.getValue();
      } else if (screen instanceof HudEditorScreen) {
         return (Boolean)this.hudEditor.getValue();
      } else if (screen instanceof WindowsScreen) {
         return (Boolean)this.windows.getValue();
      } else if (screen instanceof ChatScreen) {
         return (Boolean)this.chat.getValue();
      } else {
         return screen instanceof TitleScreen ? (Boolean)this.mainMenu.getValue() : (Boolean)this.others.getValue();
      }
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createBackgroundCommand(); }
}
