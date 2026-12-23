package org.rusherhack.client.impl.module.world;
public enum SourceRemoverPriority {
   FURTHEST,
   LOWEST,
   HIGHEST;

   private static final SourceRemoverPriority[] $VALUES = $values();

   private static SourceRemoverPriority[] $values() {
      SourceRemoverPriority[] sourceRemoverPrioritys = new SourceRemoverPriority[]{FURTHEST, null, null};
      sourceRemoverPrioritys[1] = LOWEST;
      sourceRemoverPrioritys[2] = HIGHEST;
      return sourceRemoverPrioritys;
   }

   static {
   }
}
