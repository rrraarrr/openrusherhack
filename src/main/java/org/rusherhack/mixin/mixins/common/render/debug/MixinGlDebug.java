package org.rusherhack.mixin.mixins.common.render.debug;

import com.mojang.blaze3d.opengl.GlDebug;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GLDebugMessageCallback;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlDebug.class)
public class MixinGlDebug {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Unique
   private static long lastMessage = 0L;

   @Inject(method = "printDebugLog", at = @At("HEAD"), cancellable = true)
   private void printDebugLog(int n, int n2, int n3, int n4, int n5, long l, long l2, CallbackInfo ci) {
      if (System.currentTimeMillis() - lastMessage > 1000L) {
         lastMessage = System.currentTimeMillis();
         String text = GLDebugMessageCallback.getMessage(n5, l);
         String str = String.format("OpenGL debug message (id=%d) (type=%s): %s", n3, GlDebug.typeToString(n2), text);
         LOGGER.error(str);
         StackTraceElement[] stackTraceElements = RenderSystem.renderThread.getStackTrace();

         for (StackTraceElement stackTraceElement : stackTraceElements) {
            LOGGER.error("\tat " + stackTraceElement);
         }
      }

      ci.cancel();
   }

   @ModifyVariable(method = "enableDebugCallback", at = @At("HEAD"), argsOnly = true)
   private static boolean enableSynchronous(boolean flag) {
      return System.getProperty("rusherhack.debug.opengl", "false").equalsIgnoreCase("true");
   }
}
