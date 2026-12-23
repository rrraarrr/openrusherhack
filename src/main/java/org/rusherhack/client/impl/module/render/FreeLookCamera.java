package org.rusherhack.client.impl.module.render;
import net.minecraft.client.CameraType;

public enum FreeLookCamera {
   FIRST_PERSON(CameraType.FIRST_PERSON),
   THIRD_PERSON(CameraType.THIRD_PERSON_BACK),
   DYNAMIC(null);

   public final CameraType cameraType;
   private static final FreeLookCamera[] $VALUES = $values();

   private static FreeLookCamera[] $values() {
      FreeLookCamera[] freeLookCameras = new FreeLookCamera[]{FIRST_PERSON, null, null};
      freeLookCameras[1] = THIRD_PERSON;
      freeLookCameras[2] = DYNAMIC;
      return freeLookCameras;
   }

   static {
   }

   FreeLookCamera(CameraType cameraType2) {
      this.cameraType = cameraType2;
   }
}
