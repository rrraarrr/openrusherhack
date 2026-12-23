package org.rusherhack.client.api.bind.key;

import net.minecraft.client.input.KeyEvent;
import org.rusherhack.core.bind.key.IKey;

public abstract class GLFWKey implements IKey {
   private final int scanCode;
   private final int keyCode;

   public int getScanCode() {
      return this.scanCode;
   }

   public GLFWKey(int n, int n2) {
      this.keyCode = n;
      this.scanCode = n2;
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public GLFWKey(int n) {
      this(-1, n);
   }

   public KeyEvent toKeyEvent() {
      return new KeyEvent(this.keyCode, this.scanCode, -1);
   }
}
