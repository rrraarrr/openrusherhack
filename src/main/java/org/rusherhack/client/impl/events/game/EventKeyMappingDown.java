package org.rusherhack.client.impl.events.game;

import net.minecraft.client.KeyMapping;

public final class EventKeyMappingDown extends EventKeyMappingBase {
   private boolean down;

   public EventKeyMappingDown(KeyMapping keyMapping, boolean flag) {
      super(keyMapping);
      this.down = flag;
   }

   public boolean isDown() {
      return this.down;
   }

   public void setDown(boolean flag) {
      this.down = flag;
   }
}
