package org.rusherhack.client.api.feature.hud;

import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;

public abstract class ListHudElement$ListItem {
   private double cachedWidth;
   private final Animation animation;
   private boolean removing;
   public final ListHudElement this$0;
   private Component component;
   private final ListHudElement listHudElement;
   private static final long g = 200L;

   public void tick() {
      this.component = this.getText();
      double d = this.animation.get();
      if (this.shouldRemove()) {
         this.removing = true;
         if (d == 1.0 || this.animation.isPlaying()) {
            this.animation.setDirection(true).play();
            return;
         }
      } else {
         if (d == 0.0 || this.animation.isReversed() || this.animation.isPlaying()) {
            this.animation.setDirection(false).play();
         }

         this.removing = false;
      }
   }

   public abstract boolean shouldRemove();

   Component getCachedText() {
      if (this.component == null) {
         this.component = this.getText();
      }

      return this.component;
   }

   public double getWidth() {
      return this.cachedWidth != -1.0 ? this.cachedWidth : this.getFontRenderer().getStringWidth(this.getCachedText().getString());
   }

   public int getColor(int n) {
      return !this.this$0.colorMode.getValue().equals(ListHudElement$ColorMode.STATIC) && this.this$0.color.isRainbow()
         ? this.this$0.color.getRainbowWithOffset(n * 100)
         : this.this$0.color.getValueRGB();
   }

   public ListHudElement getParent() {
      return this.listHudElement;
   }

   @Override
   public String toString() {
      return ChatUtils.stripFormatting(this.getCachedText().getString());
   }

   public void render(RenderContext context, int n) {
      this.cachedWidth = this.getFontRenderer().drawString(this.getCachedText(), 0.0, 0.0, this.getColor(n));
   }

   public abstract Component getText();

   public IRenderer2D getRenderer() {
      return this.listHudElement.getRenderer();
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof ListHudElement$ListItem listItem && this.getText().equals(listItem.getText())) {
         return true;
      } else {
         return false;
      }
   }

   public Animation getAnimation() {
      return this.animation;
   }

   public double getHeight() {
      return this.getFontRenderer().getFontHeight();
   }

   public IFontRenderer getFontRenderer() {
      return this.listHudElement.getFontRenderer();
   }

   public ListHudElement$ListItem(ListHudElement listHudElement2, ListHudElement listHudElement3) {
      this.this$0 = listHudElement2;
      this.animation = new Animation(Easing.LINEAR, this.this$0.animations.getValue() ? g : 1L);
      this.removing = false;
      this.component = null;
      this.cachedWidth = -1.0;
      this.listHudElement = listHudElement3;
      this.animation.play();
   }

   boolean shouldDelete() {
      if (!this.removing || (Boolean)this.this$0.animations.getValue() && this.animation.isPlaying()) {
         return false;
      }

      return true;
   }
}
