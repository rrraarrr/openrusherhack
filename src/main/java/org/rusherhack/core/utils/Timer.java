package org.rusherhack.core.utils;

public final class Timer {
   private long time;

   public void reset() {
      this.time = System.currentTimeMillis();
   }

   public long getTime() {
      return System.currentTimeMillis() - this.time;
   }

   public boolean ticksPassed(int n) {
      if (System.currentTimeMillis() - this.time >= n * 50L) {
         return true;
      } else {
         return false;
      }
   }

   public void setTime(long l) {
      this.time = l;
   }

   public Timer() {
      this(System.currentTimeMillis());
   }

   public int getTicksPassed() {
      return (int)((System.currentTimeMillis() - this.time) / 50L);
   }

   public boolean passed(double d) {
      if (System.currentTimeMillis() - this.time >= d) {
         return true;
      } else {
         return false;
      }
   }

   public Timer(long l) {
      this.time = l;
   }
}
