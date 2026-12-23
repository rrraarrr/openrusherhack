package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.setting.Setting;

public final class Windows extends ToggleableModule {
   public static Windows INSTANCE;

   @Override
   public void onEnable() {
      WindowsScreen windowsScreen;
      (windowsScreen = RusherHackClient.rusherHackClient.getThemeManager().getOrCreateWindowsScreen()).setParentScreen(Globals.mc.screen);
      Globals.mc.setScreen(windowsScreen);
      if (!ConsoleWindow.INSTANCE.isHidden()) {
         RusherHackClient.rusherHackClient.getWindowManager().moveToTop(ConsoleWindow.INSTANCE);
      }

      this.toggle();
   }

   public Windows() {
      super("Windows", "Opens the rusherhack window manager", ModuleCategory.CLIENT);
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getBindManager().setBind(this, new KeyboardKey(96));
      this.setNotify(false);
   }

   @Override
   public boolean reset() {
      RusherHackClient.rusherHackClient.getWindowManager().getFeatures().forEach(Window::reset);
      return super.reset();
   }

   @Override
   public boolean isListening() {
      return true;
   }

   @Override
   public AbstractCommand createCommand() {
      AbstractCommand cmd = super.createCommand();
      Iterator it = RusherHackClient.rusherHackClient.getWindowManager().getFeatures().iterator();

      while (it.hasNext()) {
         AbstractCommand cmd2;
         if ((cmd2 = ((Window)it.next()).createCommand()) != null) {
            cmd.registerSubCommand(cmd2);
         }
      }

      return cmd;
   }
}
