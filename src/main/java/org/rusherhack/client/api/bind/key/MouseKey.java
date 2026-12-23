package org.rusherhack.client.api.bind.key;

import org.lwjgl.glfw.GLFW;

public final class MouseKey extends GLFWKey {
   @Override
   public int hashCode() {
      return this.getLabel(true).hashCode() + this.getKeyCode() + this.getScanCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof MouseKey) {
         MouseKey mouseKey;
         if ((mouseKey = (MouseKey)obj).getKeyCode() == this.getKeyCode() && mouseKey.getScanCode() == this.getScanCode()) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public MouseKey(int n) {
      super(n, -1);
   }

   @Override
   public String getLabel(boolean flag) {
      return GLFWConstants.getMouseKeyString(this.getKeyCode(), flag);
   }

   @Override
   public String getDisplayLabel() {
      return this.getLabel(true).replace("_", "");
   }

   @Override
   public boolean isKeyDown() {
      int n = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), this.getKeyCode());
      if (n == 1) {
         return true;
      } else {
         return false;
      }
   }
}
