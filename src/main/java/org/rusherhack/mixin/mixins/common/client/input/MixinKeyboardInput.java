package org.rusherhack.mixin.mixins.common.client.input;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(KeyboardInput.class)
public class MixinKeyboardInput {
   @Shadow
   @Final
   private Options options;

   @WrapMethod(method = "tick")
   private void tick(Operation<Void> operation) {
      KeyMapping keyMapping = this.options.keyUp;
      KeyMapping keyMapping2 = this.options.keyDown;
      KeyMapping keyMapping3 = this.options.keyLeft;
      KeyMapping keyMapping4 = this.options.keyRight;
      KeyMapping keyMapping5 = this.options.keyJump;
      KeyMapping keyMapping6 = this.options.keyShift;
      boolean flag = keyMapping.isDown();
      boolean flag2 = keyMapping2.isDown();
      boolean flag3 = keyMapping3.isDown();
      boolean flag4 = keyMapping4.isDown();
      boolean flag5 = keyMapping5.isDown();
      boolean flag6 = keyMapping6.isDown();
      MixinHelper.onInputTick(KeyboardInput.class.cast(this), 0);
      operation.call(new Object[0]);
      if (keyMapping.isDown() != flag) {
         keyMapping.setDown(flag);
      }

      if (keyMapping2.isDown() != flag2) {
         keyMapping2.setDown(flag2);
      }

      if (keyMapping3.isDown() != flag3) {
         keyMapping3.setDown(flag3);
      }

      if (keyMapping4.isDown() != flag4) {
         keyMapping4.setDown(flag4);
      }

      if (keyMapping5.isDown() != flag5) {
         keyMapping5.setDown(flag5);
      }

      if (keyMapping6.isDown() != flag6) {
         keyMapping6.setDown(flag6);
      }
   }
}
