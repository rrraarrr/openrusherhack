package org.rusherhack.client.api.utils.objects;

import net.minecraft.core.Holder;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import org.rusherhack.client.api.Globals;

public enum Dimension {
   OVERWORLD("The Overworld"),
   NETHER("The Nether"),
   END("The End");

   private final String displayName;
   private static final Dimension[] $VALUES = $values();

   Dimension(String str) {
      this.displayName = str;
   }

   public boolean isEnd() {
      if (this == END) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isOverworld() {
      if (this == OVERWORLD) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isLoaded() {
      return this.equals(getLoaded());
   }

   static {
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public static Dimension getLoaded() {
      if (Globals.mc.level == null) {
         return null;
      } else {
         Holder holder;
         if ((holder = Globals.mc.level.dimensionTypeRegistration()).is(BuiltinDimensionTypes.NETHER)) {
            return NETHER;
         } else {
            return holder.is(BuiltinDimensionTypes.END) ? END : OVERWORLD;
         }
      }
   }

   private static Dimension[] $values() {
      Dimension[] dimensions = new Dimension[]{OVERWORLD, null, null};
      dimensions[1] = NETHER;
      dimensions[2] = END;
      return dimensions;
   }

   public boolean isNether() {
      if (this == NETHER) {
         return true;
      } else {
         return false;
      }
   }
}
