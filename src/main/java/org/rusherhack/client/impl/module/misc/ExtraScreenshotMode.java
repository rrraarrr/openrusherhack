package org.rusherhack.client.impl.module.misc;
public enum ExtraScreenshotMode {
   UPLOAD,
   COPY;

   private static final ExtraScreenshotMode[] $VALUES = $values();

   static {
   }

   private static ExtraScreenshotMode[] $values() {
      ExtraScreenshotMode[] extraScreenshotModes = new ExtraScreenshotMode[]{UPLOAD, null};
      extraScreenshotModes[1] = COPY;
      return extraScreenshotModes;
   }
}
