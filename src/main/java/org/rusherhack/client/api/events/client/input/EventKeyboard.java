package org.rusherhack.client.api.events.client.input;

import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventKeyboard extends EventCancellable {
   private final int modifiers;
   private final int action;
   private final int scanCode;
   private final int key;

   public int getKey() {
      return this.key;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public int getAction() {
      return this.action;
   }

   public EventKeyboard(int n, int n2, int n3, int n4) {
      this.key = n;
      this.scanCode = n2;
      this.action = n3;
      this.modifiers = n4;
   }

   public int getScanCode() {
      return this.scanCode;
   }

   public int getModifiers() {
      return this.modifiers;
   }
}
