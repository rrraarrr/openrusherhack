package org.rusherhack.client.api.render.graphic;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public abstract class AbstractGraphic implements IGraphic {
   private final int height;
   private final int yOffset;
   private final int width;
   private final byte[] bytes;
   private final int xOffset;

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public int getYOffset() {
      return this.yOffset;
   }

   @Override
   public InputStream openInputStream() {
      return new ByteArrayInputStream(this.bytes);
   }

   @Override
   public int getXOffset() {
      return this.xOffset;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   public AbstractGraphic(InputStream inputStream, int n, int n2, int n3, int n4) {
      if (inputStream == null) {
         throw sneaky(new IOException("InputStream is null"));
      }

      try (InputStream inputStream2 = inputStream) {
         this.bytes = inputStream2.readAllBytes();
      } catch (IOException e) {
         throw sneaky(e);
      }

      this.width = n;
      this.height = n2;
      this.xOffset = n3;
      this.yOffset = n4;
   }
}
