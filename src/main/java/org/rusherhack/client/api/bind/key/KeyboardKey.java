package org.rusherhack.client.api.bind.key;

import org.lwjgl.glfw.GLFW;

public final class KeyboardKey extends GLFWKey {
   @Override
   public int hashCode() {
      return this.getLabel(true).hashCode() + this.getKeyCode() + this.getScanCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof KeyboardKey) {
         KeyboardKey keyboardKey;
         if ((keyboardKey = (KeyboardKey)obj).getKeyCode() == this.getKeyCode() && keyboardKey.getScanCode() == this.getScanCode()) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public String getDisplayLabel() {
      return this.getLabel(false).replace("_", "");
   }

   public KeyboardKey(int n) {
      super(n, GLFW.glfwGetKeyScancode(n));
   }

   @Override
   public String getLabel(boolean flag) {
      return GLFWConstants.getKeyboardKeyString(this.getKeyCode(), flag);
   }

   @Override
   public boolean isKeyDown() {
      int n = GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), this.getKeyCode());
      if (n == 1) {
         return true;
      } else {
         return false;
      }
   }
}
