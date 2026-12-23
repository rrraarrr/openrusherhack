package org.rusherhack.client.api.events.client.input;

import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.core.event.stage.Stage;

public final class EventMouse$Key extends EventMouse {
   private final int action;
   private final int modifiers;
   private final int button;

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public int getAction() {
      return this.action;
   }

   public int getButton() {
      return this.button;
   }

   public EventMouse$Key(int n, int n2, int n3) {
      super(InputUtils.getMouseX(), InputUtils.getMouseY());
      this.button = n;
      this.action = n2;
      this.modifiers = n3;
   }

   public int getModifiers() {
      return this.modifiers;
   }
}
