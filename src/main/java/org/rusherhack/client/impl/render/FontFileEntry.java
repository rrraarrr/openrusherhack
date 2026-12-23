package org.rusherhack.client.impl.render;

import java.awt.Font;
import java.nio.file.Path;
import org.rusherhack.core.interfaces.INamed;

public record FontFileEntry(Font font, Path path) implements INamed {

   @Override
   public String getName() {
      return this.font.getFontName();
   }

   public Path getPath() {
      return this.path;
   }

   public Font getFont() {
      return this.font;
   }
}
