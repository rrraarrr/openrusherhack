package org.rusherhack.client.api.render.graphic;

import java.io.InputStream;
import java.lang.StackWalker.Option;

@Deprecated
public final class VectorGraphic extends AbstractGraphic {
   private int svgWidth;
   private int svgHeight;

   public VectorGraphic(String str, int n, int n2) {
      this(StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE).getCallerClass().getClassLoader().getResourceAsStream(str), n, n2);
   }

   public VectorGraphic(InputStream inputStream, int n, int n2) {
      super(inputStream, n, n2, 0, 0);
   }

   public void setSvgHeight(int n) {
      this.svgHeight = n;
   }

   public void setSvgWidth(int n) {
      this.svgWidth = n;
   }
}
