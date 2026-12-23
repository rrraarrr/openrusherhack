package org.rusherhack.client.impl.util.enums;

public enum FakePlayerMarkerMode {
   OFF,
   CIRCLE,
   DIRECTION;

   private static final FakePlayerMarkerMode[] $VALUES = $values();

   private static FakePlayerMarkerMode[] $values() {
      FakePlayerMarkerMode[] fakePlayerMarkerModes = new FakePlayerMarkerMode[]{OFF, null, null};
      fakePlayerMarkerModes[1] = CIRCLE;
      fakePlayerMarkerModes[2] = DIRECTION;
      return fakePlayerMarkerModes;
   }

   static {
   }
}
