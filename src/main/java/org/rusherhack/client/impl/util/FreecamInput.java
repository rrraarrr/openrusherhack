package org.rusherhack.client.impl.util;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public final class FreecamInput extends ClientInput {
   public FreecamInput() {
   }

   @Override
   public void tick() {
      this.keyPresses = Input.EMPTY;
      this.moveVector = Vec2.ZERO;
      super.tick();
   }
}
