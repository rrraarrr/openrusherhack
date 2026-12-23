package org.rusherhack.core.animation;

import org.rusherhack.core.utils.MathUtils;

public final class Animation {
   private boolean loop;
   private boolean reversed;
   private long durationNanos;
   private double value;
   private boolean playing;
   private long elapsedNanos;
   private long lastTimeNanos;
   private Easing easing;

   public Animation restart() {
      this.lastTimeNanos = System.nanoTime();
      this.elapsedNanos = 0L;
      return this;
   }

   public Animation play() {
      this.playing = true;
      this.lastTimeNanos = System.nanoTime();
      return this;
   }

   public Animation setDirection(boolean flag) {
      this.reversed = flag;
      return this;
   }

   public boolean isReversed() {
      return this.reversed;
   }

   public double get() {
      if (this.playing) {
         long l = System.nanoTime() - this.lastTimeNanos;
         if (this.reversed) {
            l *= -1L;
         }

         Animation animation;
         label31: {
            this.elapsedNanos += l;
            if (this.elapsedNanos >= this.durationNanos || this.elapsedNanos <= 0L) {
               if (this.loop) {
                  animation = this;
                  this.elapsedNanos = 0L;
                  break label31;
               }

               this.elapsedNanos = MathUtils.clamp(this.elapsedNanos, 0L, this.durationNanos);
               this.playing = false;
            }

            animation = this;
         }

         double d = (double)animation.elapsedNanos / this.durationNanos;
         this.value = this.easing.apply(d);
         this.lastTimeNanos = System.nanoTime();
      }

      return this.value;
   }

   public Animation setDuration(long l) {
      this.durationNanos = l * 1000000L;
      return this;
   }

   public boolean isPlaying() {
      return this.playing;
   }

   public Animation() {
      super();

      this.easing = Easing.LINEAR;
      this.playing = false;
      this.reversed = false;
      this.loop = false;
      this.durationNanos = 0L;
      this.lastTimeNanos = 0L;
      this.elapsedNanos = 0L;
      this.value = 0.0;
   }

   public Animation setLoop(boolean flag) {
      this.loop = flag;
      return this;
   }

   public Animation(Easing easing2, long l) {
      super();

      this.easing = Easing.LINEAR;
      this.playing = false;
      this.reversed = false;
      this.loop = false;
      this.durationNanos = 0L;
      this.lastTimeNanos = 0L;
      this.elapsedNanos = 0L;
      this.value = 0.0;
      this.easing = easing2;
      this.durationNanos = l * 1000000L;
   }

   public Animation setTween(Easing easing2) {
      this.easing = easing2;
      return this;
   }

   public Animation reverse() {
      boolean flag = !this.reversed;

      this.reversed = flag;
      return this;
   }

}
