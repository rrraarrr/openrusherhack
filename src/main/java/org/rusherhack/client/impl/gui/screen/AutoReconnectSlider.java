package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.module.misc.AutoReconnect;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import org.rusherhack.core.utils.MathUtils;

public final class AutoReconnectSlider extends AbstractSliderButton {
   public final AutoReconnect autoReconnect;

   @Override
   public void updateMessage() {
      this.setMessage(Component.literal("Delay: " + this.autoReconnect.decimalFormat.format(this.autoReconnect.delay.getValue()) + "s"));
   }

   public AutoReconnectSlider(AutoReconnect autoReconnect2, int n, int n2, int n3, int n4, Component component, double d) {
      super(n, n2, n3, n4, component, d);
      this.autoReconnect = autoReconnect2;
   }

   @Override
   public void applyValue() {
      this.autoReconnect.disconnectTime = System.currentTimeMillis();
      double d = this.autoReconnect.delay.getMaximum();
      this.autoReconnect.delay.setValue(MathUtils.clamp(this.value * d, this.autoReconnect.delay.getMinimum(), this.autoReconnect.delay.getMaximum()));
   }
}
