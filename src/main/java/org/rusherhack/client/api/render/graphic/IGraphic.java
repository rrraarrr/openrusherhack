package org.rusherhack.client.api.render.graphic;

import java.io.InputStream;

public interface IGraphic {
   @Deprecated
   default InputStream getInputStream() {
      return this.openInputStream();
   }

   InputStream openInputStream();

   int getYOffset();

   int getXOffset();

   int getHeight();

   int getWidth();
}
