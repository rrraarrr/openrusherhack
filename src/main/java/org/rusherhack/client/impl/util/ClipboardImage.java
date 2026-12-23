package org.rusherhack.client.impl.util;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;

public final class ClipboardImage implements Transferable {
   public final BufferedImage image;

   @Override
   public Object getTransferData(DataFlavor dataFlavor) throws UnsupportedFlavorException {
      if (DataFlavor.imageFlavor.equals(dataFlavor)) {
         return this.image;
      } else {
         throw new UnsupportedFlavorException(dataFlavor);
      }
   }

   @Override
   public DataFlavor[] getTransferDataFlavors() {
      return new DataFlavor[]{DataFlavor.imageFlavor};
   }

   public ClipboardImage(BufferedImage image) {
      this.image = image;
   }

   @Override
   public boolean isDataFlavorSupported(DataFlavor dataFlavor) {
      return DataFlavor.imageFlavor.equals(dataFlavor);
   }
}
