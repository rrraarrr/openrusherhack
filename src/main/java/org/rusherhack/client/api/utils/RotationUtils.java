package org.rusherhack.client.api.utils;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;

public final class RotationUtils implements Globals {
   public static float[] getRotations(Vec3 vec, Vec3 vec2) {
      float f = Globals.mc.player.getYRot();
      float f2 = Globals.mc.player.getXRot();
      float f3 = (float)(vec2.x - vec.x);
      float f4 = (float)(vec2.y - vec.y);
      float f5 = (float)(vec2.z - vec.z);
      float f6 = Mth.sqrt(f3 * f3 + f5 * f5);
      float f7 = (float)Math.toDegrees(Mth.atan2(f5, f3)) - 90.0F;
      float f8 = (float)(-Math.toDegrees(Mth.atan2(f4, f6)));
      float[] floats = new float[]{f + Mth.wrapDegrees(f7 - f), 0.0F};
      floats[1] = f2 + Mth.wrapDegrees(f8 - f2);
      return floats;
   }

   public static float[] getRotations(Vec3 vec) {
      return getRotations(Globals.mc.player.getEyePosition(), vec);
   }
}
