package org.rusherhack.mixin.duck;

public interface ExtEntityRenderState {
   float rusherhack$getPartialTick();

   int rusherhack$getEntityId();

   void rusherhack$setPartialTick(float f);

   void rusherhack$setEntityId(int n);

   boolean rusherhack$shouldRenderModel();

   void rusherhack$setShouldRenderModel(boolean flag);
}
