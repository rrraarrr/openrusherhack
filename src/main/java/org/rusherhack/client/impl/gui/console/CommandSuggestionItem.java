package org.rusherhack.client.impl.gui.console;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.client.input.EventMouse$Scroll;
import org.rusherhack.client.impl.events.game.render.EventRenderChatInput;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class CommandSuggestionItem {
   private boolean active;
   public final CommandSuggestionPopup commandSuggestionPopup;
   public static boolean suppressNext = false;

   @Subscribe(stage = Stage.ALL)
   private void onKeyboard(EventKeyboard event) {
      Screen screen = Globals.mc.screen;
      if (event.getAction() != 0) {
         GuiEventListener guiEventListener;
         if (screen instanceof ChatScreen && (guiEventListener = screen.getFocused()) instanceof EditBox) {
            EditBox editBox = (EditBox)guiEventListener;
            if (((EditBox)screen.getFocused()).canConsumeInput()) {
               if (event.getStage().equals(Stage.PRE)) {
                  if (!this.active) {
                     if (event.getKey() == 265 || event.getKey() == 264) {
                        return;
                     }

                     this.active = true;
                  }

                  if (this.commandSuggestionPopup.handleKeyPressed(editBox, event.getKey(), event.getScanCode(), event.getModifiers())) {
                     event.setCancelled(true);
                     return;
                  }
               } else if (event.getStage().equals(Stage.POST)) {
                  suppressNext = false;
               }

               return;
            }
         }

         this.active = false;
      }
   }

   public CommandSuggestionItem(CommandSuggestionPopup commandSuggestionPopup2) {
      this.commandSuggestionPopup = commandSuggestionPopup2;
      this.active = false;
   }

   @Subscribe
   private void onRenderChatInput(EventRenderChatInput event) {
      this.commandSuggestionPopup.renderPart(event.getGuiGraphics(), event.getEditBox());
   }

   @Subscribe
   private void onMouseScroll(EventMouse$Scroll scroll) {
      Screen screen = Globals.mc.screen;
      GuiEventListener guiEventListener;
      if (Globals.mc.screen instanceof ChatScreen && (guiEventListener = screen.getFocused()) instanceof EditBox && ((EditBox)screen.getFocused()).canConsumeInput()) {
         this.commandSuggestionPopup.mouseScrolled(scroll.getMouseX(), scroll.getMouseY(), scroll.getScrollDeltaY());
      }
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      Screen screen = Globals.mc.screen;
      GuiEventListener guiEventListener;
      if (Globals.mc.screen instanceof ChatScreen && (guiEventListener = screen.getFocused()) instanceof EditBox && ((EditBox)screen.getFocused()).canConsumeInput()) {
         int action = key.getAction();
         if (action == 1) {
            this.commandSuggestionPopup.mouseClicked(key.getMouseX(), key.getMouseY(), key.getButton());
         }
      }
   }
}
