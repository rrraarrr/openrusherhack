package org.rusherhack.client;

import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.core.utils.MathUtils;

public final class RotationHelper implements Globals {
   public static float distanceToPlayer(Vec3 vec) {
      return distanceBetween(Globals.mc.player.position(), vec);
   }

   public static float distanceBetween(Vec3 vec, Vec3 vec2) {
      float f = (float)(vec2.x - vec.x);
      float f2 = (float)(vec2.y - vec.y);
      float f3 = (float)(vec2.z - vec.z);
      return Mth.sqrt(f * f + f2 * f2 + f3 * f3);
   }

   public static float getAngleDistance(Vec3 vec, boolean flag) {
      RotationManager rotationManager = RusherHackClient.rusherHackClient.getRotationManager();
      float f = flag && rotationManager.isRotating() ? rotationManager.lastSentYaw : Globals.mc.player.getYRot();
      float f2 = flag && rotationManager.isRotating() ? rotationManager.lastSentPitch : Globals.mc.player.getXRot();
      float[] floats;
      float f3 = Mth.degreesDifferenceAbs((floats = RotationUtils.getRotations(vec))[0], f);
      return MathUtils.hypot(f3, f2 - floats[1]);
   }

   public static float eyeDistanceTo(Vec3i vec3i) {
      return eyeDistanceTo(Vec3.atCenterOf(vec3i));
   }

   public static float max(float f, float f2, float f3, float f4) {
      float f5 = f;
      if (f2 > f5) {
         f5 = f2;
      }

      if (f3 > f5) {
         f5 = f3;
      }

      if (f4 > f5) {
         f5 = f4;
      }

      return f5;
   }

   public static float distanceToPlayer(Vec3i vec3i) {
      return distanceToPlayer(Vec3.atCenterOf(vec3i));
   }

   public static float eyeDistanceTo(Vec3 vec) {
      return distanceBetween(Globals.mc.player.getEyePosition(), vec);
   }

   public static Vec3 getDirectionalVec(float f, float f2) {
      return new Vec3(Math.cos(Math.toRadians(f + 90.0F)) * f2, 0.0, Math.sin(Math.toRadians(f + 90.0F)) * f2);
   }
}
