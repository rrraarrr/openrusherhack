package org.rusherhack.core.interfaces;

public interface IToggleable {
   void toggle();

   void onEnable();

   void onDisable();

   void setToggled(boolean flag);

   boolean isToggled();
}
