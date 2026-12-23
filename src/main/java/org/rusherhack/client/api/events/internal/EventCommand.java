package org.rusherhack.client.api.events.internal;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;

public final class EventCommand extends Event {
   private Component component = null;
   private final String input;

   @Nullable
   public Component getOutputAsComponent() {
      return this.component;
   }

   public void setOutput(Component component2) {
      this.component = component2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public String getInput() {
      return this.input;
   }

   @Deprecated
   @Nullable
   public String getOutput() {
      return this.component == null ? null : this.component.getString();
   }

   public EventCommand(String str) {
      this.input = str;
   }
}
