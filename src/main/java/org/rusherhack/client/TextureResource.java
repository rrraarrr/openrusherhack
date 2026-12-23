package org.rusherhack.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.rusherhack.client.api.Globals;

public class TextureResource implements AutoCloseable {
   public static int nextTextureId = 0;
   public Identifier identifier;
   public int height;
   public int width;
   public DynamicTexture dynamicTexture = null;

   public DynamicTexture getDynamicTexture() {
      return this.dynamicTexture;
   }

   public TextureResource() {
      this.identifier = null;
      this.width = 0;
      this.height = 0;
   }

   public int getHeight() {
      return this.height;
   }

   public Identifier getIdentifier() {
      return this.identifier;
   }

   public void uploadImage(NativeImage image) {
      long l = 76592904717646L;
      if (this.dynamicTexture != null) {
         this.dynamicTexture.close();
      }

      this.dynamicTexture = null;
      this.identifier = null;
      this.width = this.height = 0;
      if (image != null) {
         this.width = image.getWidth();
         this.height = image.getHeight();
         int n = nextTextureId;
         nextTextureId++;
         String str = "rusherhack-dynamic-texture/" + n;
         long l2 = 166047815760168094L ^ l;
         this.dynamicTexture = new DynamicTexture(str, this.width, this.height, true);
         this.identifier = Identifier.fromNamespaceAndPath("rusherhack", str);
         Globals.mc.getTextureManager().register(this.identifier, this.dynamicTexture);
         this.dynamicTexture.setPixels(image);
         this.dynamicTexture.upload();
      }
   }

   @Override
   public void close() {
      if (this.dynamicTexture != null) {
         this.dynamicTexture.close();
      }

      this.width = this.height = 0;
   }

   public int getWidth() {
      return this.width;
   }
}
