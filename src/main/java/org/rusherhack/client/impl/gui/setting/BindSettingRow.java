package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.bind.key.MouseKey;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class BindSettingRow extends SettingRowBase<BindSetting> {
   private boolean listening = false;
   private final Animation animation;
   private static final long m = 500L;

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (this.listening) {
         (switch (n) {
            case 256, 259, 261 -> {
               ((BindSetting)super.setting).setValue(NullKey.INSTANCE);
               yield this;
            }
            default -> {
               ((BindSetting)super.setting).setValue(new KeyboardKey(n));
               yield this;
            }
         }).listening = false;
         return true;
      } else {
         return super.keyTyped(n, n2, n3);
      }
   }

   @Override
   public String getLabelText() {
      if (this.listening) {
         double d;
         String str;
         if ((d = this.animation.get()) < 0.25) {
            str = "/";
         } else if (d < 0.5) {
            str = "-";
         } else if (d < 0.75) {
            str = "\\";
         } else {
            str = "|";
         }

         return String.format("Listening  %s", new Object[]{str});
      } else {
         return super.getLabelText();
      }
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      int action = key.getAction();
      if (action == 1 && this.listening) {
         ((BindSetting)super.setting).setValue(new MouseKey(key.getButton()));
         this.listening = false;
         key.setCancelled(true);
      }
   }

   @Override
   public boolean showValueText() {
      return false;
   }

   @Override
   public String getValueText() {
      return this.listening ? "" : ((BindSetting)super.setting).getDisplayValue();
   }

   public BindSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, BindSetting bindSetting) {
      super(panelBase, classicPanelItem, bindSetting);
      Animation animation2 = new Animation(Easing.LINEAR, m);
      this.animation = animation2.setLoop(true).play();
      RusherHackClient.eventBus.subscribe(this);
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      BindSettingRow bindSettingRow;
      if (this.isHeaderHovered(d, d2) && n == 0 && !this.listening) {
         bindSettingRow = this;
         this.listening = true;
      } else {
         if (this.listening) {
            ((BindSetting)super.setting).setValue(new MouseKey(n));
            this.listening = false;
            return true;
         }

         bindSettingRow = this;
      }

      return super.mouseClicked(d, d2, n);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.getPanel().getRenderer();
      this.getPanel().getFontRenderer();
      super.render(context, d, d2);
   }
}
