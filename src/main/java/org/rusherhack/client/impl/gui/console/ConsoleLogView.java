package org.rusherhack.client.impl.gui.console;
import org.rusherhack.client.impl.module.chat.Timestamps;

import java.text.SimpleDateFormat;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.RichTextView;

public final class ConsoleLogView extends RichTextView {
   public final ConsoleWindow consoleWindow;
   private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss.SSS");

   @Override
   public void add(String str, int n) {
      this.add(Component.literal(str), n);
   }

   public ConsoleLogView(ConsoleWindow consoleWindow2, String str, Window window) {
      super(str, window);
      this.consoleWindow = consoleWindow2;
   }

   public ConsoleLogView(ConsoleWindow consoleWindow2, Window window) {
      super(window);
      this.consoleWindow = consoleWindow2;
   }

   @Override
   public void add(Component component, int n) {
      if (!this.consoleWindow.echoingCommand) {
         if (component.getString().contains("\\u0000")) {
            component = Component.literal("<unable to render this string>");
         }

         if ((Boolean)this.consoleWindow.timestamps.getValue()) {
            component = Timestamps.INSTANCE.formatTimestamp().append(component);
         }

         super.add(component, n);
      }
   }
}
