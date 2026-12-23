package org.rusherhack.core.notification.type;

import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.utils.Timer;

public abstract class LivingNotification extends Notification implements ITickable {
   private boolean killed = false;
   private final Timer timer = new Timer();
   private final long lifeSpan;

   public void kill() {
      this.killed = true;
   }

   public boolean shouldKillSelf() {
      if (!this.timer.passed(this.lifeSpan) && !this.killed) {
         return false;
      }

      return true;
   }

   public long getLifeSpan() {
      return this.lifeSpan;
   }

   public Timer getTimer() {
      return this.timer;
   }

   public LivingNotification(String str, NotificationType notificationType) {
      super(str, notificationType);
      this.lifeSpan = notificationType.getLifeSpan();
   }

   public LivingNotification(String str, NotificationType notificationType, int n) {
      super(str, notificationType, n);
      this.lifeSpan = notificationType.getLifeSpan();
   }
}
