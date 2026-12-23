package org.rusherhack.client.impl.hud;
import com.google.gson.JsonObject;
import java.net.URI;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class QueueHud extends ShortListHudElement {
   private final BooleanSetting normal = new BooleanSetting("Normal", true);
   private final Timer timer = new Timer(0L);
   private int priorityQueueLength;
   private final BooleanSetting priority = new BooleanSetting("Priority", true);
   private int normalQueueLength;
   private static final long q = 5L;

   public QueueHud() {
      super("Queue");
      this.normalQueueLength = -1;
      this.priorityQueueLength = -1;
      this.setDescription("Tracks the number of players in 2b2t's queue");
      this.registerSettings(this.normal, this.priority);
   }

   private void updateQueueAsync() {
      CryptoUtils.executorService2.execute(() -> {

         try {
            int[] ints;
            int[] ints2 = ints = fetchQueueLengths();
            this.normalQueueLength = ints[0];
            this.priorityQueueLength = ints2[1];
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            Object[] args = new Object[]{e.getMessage(), null};
            args[1] = e;
            logger.warn("Unable to update queue length: {0}", args);
         }
      });
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.passed(TimeUnit.MINUTES.toMillis(q))) {
         this.updateQueueAsync();
         this.timer.reset();
      }
   }

   public static int[] fetchQueueLengths() {
      JsonObject json = WebUtils.sendGetRequest(URI.create("https://api.2b2t.vc/queue"), WebUtils.ofJson(JsonObject.class)).body();
      int[] ints = new int[]{json.get("regular").getAsInt(), 0};
      ints[1] = json.get("prio").getAsInt();
      return ints;
   }

   @Override
   public Component[] getComponents() {
      ArrayList list = new ArrayList();
      if ((Boolean)this.normal.getValue()) {
         list.add(Component.literal(this.normalQueueLength == -1 ? "Grabbing normal queue length" : "Queue: " + this.normalQueueLength));
      }

      if ((Boolean)this.priority.getValue()) {
         list.add(Component.literal(this.priorityQueueLength == -1 ? "Grabbing priority queue length" : "Priority Queue: " + this.priorityQueueLength));
      }

      return (Component[])list.toArray(new Component[0]);
   }
}
