package org.rusherhack.client.api.render;

public interface IScissorable {
   @Deprecated
   default void endScissor() {
   }

   void scissorBox(double d, double d2, double d3, double d4);

   @Deprecated
   default void beginScissor() {
   }

   void popScissorBox();
}
