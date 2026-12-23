package org.rusherhack.client;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import org.rusherhack.client.impl.gui.console.ConsoleWindow;
import org.rusherhack.core.logging.ILog;

public final class RusherHackLogSink implements ILog {
   private AtomicBoolean atomicBoolean;
   private final List<Runnable> runnableList = new CopyOnWriteArrayList<>();

   @Override
   public void error(String str) {
      if (ConsoleWindow.INSTANCE != null) {
         this.flushPendingLogs();
         ConsoleWindow.INSTANCE.getConsoleLogView().add(str, Color.RED.getRGB());
      } else {
         this.runnableList.add(() -> this.error(str));
      }
   }

   public RusherHackLogSink() {
      this.atomicBoolean = new AtomicBoolean();
   }

   private void flushPendingLogs() {
      if (!this.runnableList.isEmpty() && !this.atomicBoolean.get()) {
         this.atomicBoolean.set(true);
         this.runnableList.forEach(Runnable::run);
         this.runnableList.clear();
         this.atomicBoolean.set(false);
      }
   }

   @Override
   public void warn(String str) {
      if (ConsoleWindow.INSTANCE != null) {
         this.flushPendingLogs();
         ConsoleWindow.INSTANCE.getConsoleLogView().add(str, Color.ORANGE.getRGB());
      } else {
         this.runnableList.add(() -> this.warn(str));
      }
   }

   @Override
   public void debug(String str) {
      if (ConsoleWindow.INSTANCE != null) {
         this.flushPendingLogs();
         ConsoleWindow.INSTANCE.getConsoleLogView().add(str, Color.BLUE.getRGB());
      } else {
         this.runnableList.add(() -> this.debug(str));
      }
   }

   @Override
   public void info(String str) {
      if (ConsoleWindow.INSTANCE != null) {
         this.flushPendingLogs();
         ConsoleWindow.INSTANCE.getConsoleLogView().add(str, Color.LIGHT_GRAY.getRGB());
      } else {
         this.runnableList.add(() -> this.info(str));
      }
   }
}
