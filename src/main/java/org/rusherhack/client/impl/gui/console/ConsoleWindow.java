package org.rusherhack.client.impl.gui.console;
import org.rusherhack.client.impl.module.chat.Timestamps;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.events.internal.EventCommand;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.view.RichTextView;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class ConsoleWindow extends ResizeableWindow {
   private final ConsoleLogView consoleLogView;
   final ConsoleCommandInput consoleCommandInput;
   int historyIndex;
   final BooleanSetting timestamps;
   final List<String> stringList;
   public static ConsoleWindow INSTANCE;
   private final TabbedView tabbedView;
   public boolean echoingCommand = false;

   @Subscribe(stage = Stage.ALL)
   private void onCommand(EventCommand event) {
      if (event.getStage() == Stage.ON) {
         this.consoleLogView.add("> " + event.getInput(), Color.WHITE.getRGB());
         this.stringList.add(event.getInput());
         this.historyIndex = this.stringList.size();
      } else {
         if (event.getStage() == Stage.POST && event.getOutputAsComponent() != null) {
            this.consoleLogView.add(event.getOutputAsComponent(), Color.LIGHT_GRAY.getRGB());
         }
      }
   }

   public ConsoleWindow() {
      super("Console", 150.0, 100.0, 300.0, 200.0);
      this.stringList = new ArrayList<>();
      this.historyIndex = 0;
      this.timestamps = new BooleanSetting("Timestamps", true);
      this.registerSettings(new Setting[]{this.timestamps});
      this.consoleLogView = new ConsoleLogView(this, "Log", this);
      if (INSTANCE != null) {
         this.consoleLogView.getContent().addAll(INSTANCE.consoleLogView.getContent());
      }

      INSTANCE = this;

      ConsoleWindow consoleWindow;
      label15: {
         try {
            this.setIcon(new VectorGraphic("rusherhack/graphics/windows/console_window.svg", 64, 64));
         } catch (Exception e) {
            RusherHackClient.logger.error("Failed to load console window icon", new Object[]{e});
            consoleWindow = this;
            break label15;
         }

         consoleWindow = this;
      }

      consoleWindow.setMinWidth(100.0);
      this.setMinHeight(100.0);
      ComboContent comboContent = new ComboContent(this);
      this.consoleCommandInput = new ConsoleCommandInput(this, this, "Command Input", 100.0);
      ButtonComponent buttonComponent = new ButtonComponent(this, "Submit", () -> {
         ConsoleWindow consoleWindow2 = this;
         String str;
         if (!(str = consoleWindow2.consoleCommandInput.getValue()).isEmpty()) {
            EventCommand event;
            if ((event = RusherHackClient.rusherHackClient.getClientCommandManager().executeCommand(str, false)).getOutputAsComponent() != null) {
               consoleWindow2.echoingCommand = true;
               RusherHackClient.logger.info(event.getOutputAsComponent().getString());
               consoleWindow2.echoingCommand = false;
            }

            consoleWindow2.consoleCommandInput.setValue("");
         }
      });
      this.consoleCommandInput.setReturnCallback(a -> {
         ButtonComponent buttonComponent2 = buttonComponent;
         buttonComponent2.onClick();
      });
      comboContent.addContent(this.consoleCommandInput, ComboContent$AnchorSide.LEFT);
      comboContent.addContent(buttonComponent, ComboContent$AnchorSide.RIGHT);
      this.tabbedView = new TabbedView(this, List.of(this.consoleLogView, comboContent));
      RusherHackClient.eventBus.subscribe(this);
   }

   @Override
   public void onKeybindEvent() {
      super.onKeybindEvent();
      this.consoleCommandInput.setFocused(true);
   }

   public RichTextView getConsoleLogView() {
      return this.consoleLogView;
   }

   @Override
   public void setFocused(boolean flag) {
      super.setFocused(flag);
      if (flag) {
         this.consoleCommandInput.setFocused(true);
      }
   }

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }
}
