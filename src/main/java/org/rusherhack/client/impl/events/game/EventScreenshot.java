package org.rusherhack.client.impl.events.game;

import com.mojang.blaze3d.platform.NativeImage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventScreenshot extends EventCancellable {
   private final NativeImage nativeImage;

   public EventScreenshot(NativeImage image) {
      this.nativeImage = image;
   }

   public NativeImage getNativeImage() {
      return this.nativeImage;
   }
}
