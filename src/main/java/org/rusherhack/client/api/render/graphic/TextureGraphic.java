package org.rusherhack.client.api.render.graphic;

import java.io.InputStream;
import java.lang.StackWalker.Option;

public final class TextureGraphic extends AbstractGraphic {
   public TextureGraphic(String str, int n, int n2) {
      this(StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE).getCallerClass().getClassLoader().getResourceAsStream(str), n, n2);
   }

   public TextureGraphic(InputStream inputStream, int n, int n2, int n3, int n4) {
      super(inputStream, n3, n4, n, n2);
   }

   public TextureGraphic(InputStream inputStream, int n, int n2) {
      this(inputStream, 0, 0, n, n2);
   }
}
