package org.rusherhack.client;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class DaemonThreadFactory implements ThreadFactory {
   private final ThreadGroup threadGroup;
   private final String namePrefix;
   private final AtomicInteger atomicInteger;
   private static final AtomicInteger atomicInteger2 = new AtomicInteger(1);

   @Override
   public Thread newThread(Runnable task) {
      Thread thread;
      if ((thread = new Thread(this.threadGroup, task, this.namePrefix + this.atomicInteger.getAndIncrement(), 0L)).isDaemon()) {
         thread.setDaemon(false);
      }

      if (thread.getPriority() != 5) {
         thread.setPriority(5);
      }

      return thread;
   }

   public DaemonThreadFactory(String str) {
      this.atomicInteger = new AtomicInteger(1);
      this.threadGroup = null;
      this.namePrefix = str + atomicInteger2.getAndIncrement() + "-thread-";
   }

   static {
   }
}
