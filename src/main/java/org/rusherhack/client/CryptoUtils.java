package org.rusherhack.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public final class CryptoUtils {
   public static final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(3, new DaemonThreadFactory("RusherHack"));
   public static final ExecutorService executorService = Executors.newFixedThreadPool(3, new DaemonThreadFactory("RusherHack"));
   public static final ExecutorService executorService2 = Executors.newFixedThreadPool(3, new DaemonThreadFactory("RusherHack-Web"));

   static {
      scheduledThreadPoolExecutor.setRemoveOnCancelPolicy(true);
   }

   public static Future<?> submitTask(Runnable task) {
      return executorService2.submit(task);
   }

   public static Future<?> submitIoTask(Runnable task) {
      return executorService.submit(task);
   }
}
