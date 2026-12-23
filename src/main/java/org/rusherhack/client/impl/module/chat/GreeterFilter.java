package org.rusherhack.client.impl.module.chat;
public enum GreeterFilter {
   ALL,
   FRIENDS;

   private static final GreeterFilter[] $VALUES = $values();

   static {
   }

   private static GreeterFilter[] $values() {
      GreeterFilter[] greeterFilters = new GreeterFilter[]{ALL, null};
      greeterFilters[1] = FRIENDS;
      return greeterFilters;
   }
}
