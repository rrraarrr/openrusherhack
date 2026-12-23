package org.rusherhack.launcher;

import java.util.HashMap;

public final class Bootstrap {
   private Bootstrap() {
   }

   public static void execMain(Runnable task) {
      Thread thread = Thread.currentThread();
      ClassLoader classLoader = thread.getContextClassLoader();
      thread.setContextClassLoader(Bootstrap.class.getClassLoader());

      try {
         task.run();
      } finally {
         thread.setContextClassLoader(classLoader);
      }
   }

   public static HashMap<Object, ClassLoader> getCorePlugins() {
      return new HashMap<>();
   }
}
