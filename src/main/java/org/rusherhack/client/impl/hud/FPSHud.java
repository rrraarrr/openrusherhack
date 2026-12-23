package org.rusherhack.client.impl.hud;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class FPSHud extends TextHudElement {
   private final BooleanSetting quickUpdate = new BooleanSetting("QuickUpdate", "Updates the fps counter at a faster rate", true);
   private int minFps;
   private int currentFps;
   private final BooleanSetting statistics = new BooleanSetting("Statistics", "Shows minimum, maximum, and average", false);
   private static final long ONE_SECOND_NANOS = TimeUnit.SECONDS.toNanos(1L);
   private final LinkedList<Long> longList;
   private final IntList intList;
   private int avgFps;
   private int maxFps;

   @Override
   public String getText() {
      String str = String.valueOf(this.quickUpdate.getValue() ? this.currentFps : Globals.mc.getFps());
      String str2 = "";
      if ((Boolean)this.statistics.getValue()) {
         Object[] args = new Object[]{this.avgFps, null, null};
         args[1] = this.minFps;
         args[2] = this.maxFps;
         str2 = String.format(" [Avg: %s, Min: %s, Max: %s]", args);
      }

      return str + str2;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      int n = Globals.mc.getFps();
      this.intList.add(n);
      if (this.intList.size() > 600) {
         this.intList.removeInt(0);
      }

      this.minFps = n;
      this.maxFps = n;
      int n2 = 0;
      IntListIterator it = this.intList.iterator();

      while (it.hasNext()) {
         int n3 = (Integer)it.next();
         n2 += n3;
         if (n3 > this.maxFps) {
            this.maxFps = n3;
         }

         if (n3 < this.minFps) {
            this.minFps = n3;
         }
      }

      this.avgFps = n2 / this.intList.size();
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.quickUpdate.getValue()) {
         this.updateQuickFps();
      }
   }

   private void updateQuickFps() {
      long l = System.nanoTime();
      FPSHud fpsHud = this;
      this.longList.add(l);

      while (true) {
         long l2 = fpsHud.longList.getFirst();
         if (l - l2 <= ONE_SECOND_NANOS) {
            this.currentFps = this.longList.size();
            return;
         }

         fpsHud = this;
         this.longList.remove();
      }
   }

   public FPSHud() {
      super("FPS");
      this.longList = new LinkedList<>();
      this.intList = new IntArrayList();
      this.currentFps = 0;
      this.setDescription("Frames per second");
      this.setToggled(true);
      this.setSnapPoint(HudElement$SnapPoint.TOP_LEFT);
      this.registerSettings(this.quickUpdate, this.statistics);
   }
}
