package org.rusherhack.core.event.stage;

public enum Stage {
   PRE(-1),
   ON(0),
   POST(1),
   ALL((int)532538157581729693L),
   DEFAULT((int)-5865807715716038755L);

   private static final Stage[] $VALUES = $values();
   private final int id;

   public int getId() {
      return this.id;
   }

   private static Stage[] $values() {
      Stage[] stages = new Stage[]{PRE, null, null, null, null};
      stages[1] = ON;
      stages[2] = POST;
      stages[3] = ALL;
      stages[4] = DEFAULT;
      return stages;
   }

   Stage(int n) {
      this.id = n;
   }

   public static Stage getStage(int n) {
      switch (n) {
         case -1:
            return PRE;
         case 0:
            return ON;
         case 1:
            return POST;
         default:
            return null;
      }
   }
}
