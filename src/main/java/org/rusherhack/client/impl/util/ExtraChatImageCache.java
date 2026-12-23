package org.rusherhack.client.impl.util;

import com.mojang.blaze3d.platform.NativeImage;
import org.rusherhack.client.TextureResource;

public final class ExtraChatImageCache extends TextureResource {
   public boolean failed;
   public long lastUploadTime = System.currentTimeMillis();

   public ExtraChatImageCache() {
      this.failed = false;
   }

   @Override
   public void uploadImage(NativeImage image) {
      if (image == null) {
         this.failed = true;
      } else {
         super.uploadImage(image);
         this.lastUploadTime = System.currentTimeMillis();
      }
   }
}
