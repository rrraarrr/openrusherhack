package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.feature.hud.TextHudElement;

public final class MemoryHud extends TextHudElement {
   public MemoryHud() {
      super("Memory");

      this.setDescription("Current memory usage of the game");
   }

   private long bytesToMegabytes(long l) {
      return l / 1024L / 1024L;
   }

   @Override
   public String getText() {
      long l = Runtime.getRuntime().maxMemory();
      long l2 = Runtime.getRuntime().totalMemory();
      long l3 = Runtime.getRuntime().freeMemory();
      long l4 = l2 - l3;
      Object[] args = new Object[]{l4 * 100L / l, null, null};
      args[1] = this.bytesToMegabytes(l4);
      args[2] = this.bytesToMegabytes(l);
      return String.format("%2d%% %03d/%03dMB", args);
   }
}
