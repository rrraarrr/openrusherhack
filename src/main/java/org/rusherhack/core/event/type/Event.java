package org.rusherhack.core.event.type;

import org.rusherhack.core.event.stage.IStageable;
import org.rusherhack.core.event.stage.Stage;

public abstract class Event implements IStageable {
   private Stage stage;

   public void setStage(Stage stage2) {
      this.stage = stage2;
   }

   public Event(Stage stage2) {
      this.stage = stage2;
   }

   public Stage getPreferredStage() {
      return Stage.ON;
   }

   @Override
   public Stage getStage() {
      return this.stage;
   }

   public Event() {
      this.stage = Stage.ON;
   }
}
