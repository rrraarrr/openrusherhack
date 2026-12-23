package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.hud.LogoHud;
import org.rusherhack.client.impl.module.movement.Speed;

import com.mojang.blaze3d.platform.Window;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class BackgroundBouncingLogoOption extends BackgroundOptionBase {
   private long lastUpdateTime;
   private final BooleanSetting colorize;
   private double posY;
   private int dirX;
   private double posX;
   private int dirY;
   private int bounceCount;
   private final NumberSetting<Float> scale;
   private final NumberSetting<Double> speed = new NumberSetting<>("Speed", 5.0, 1.0, 10.0);

   public BackgroundBouncingLogoOption() {
      super("BouncingLogo");
      this.scale = new NumberSetting<>("Scale", 1.0F, 0.1F, 1.0F);
      this.colorize = new BooleanSetting("Colorize", true);
      Setting[] settings = new Setting[]{this.speed, null};
      settings[1] = this.scale;
      this.registerSubSettings(settings);
      this.posX = this.posY = 0.0;
      this.dirX = this.dirY = 1;
   }

   @Override
   public void render(int n, int n2, RenderContext context, IRenderer2D renderer) {
      TextureGraphic textureGraphic;
      if ((textureGraphic = LogoHud.INSTANCE.getLogoGraphic()) != null) {
         if (this.bounceCount >= 2147483647) {
            this.bounceCount = 0;
         }

         Window window = Globals.mc.getWindow();
         int n3 = (int)(LogoHud.INSTANCE.logoWidth / window.getGuiScale() * this.scale.getValue());
         int n4 = (int)(LogoHud.INSTANCE.logoHeight / window.getGuiScale() * this.scale.getValue());
         if (this.posX < 0.0) {
            this.posX = 0.0;
         }

         if (this.posY < 0.0) {
            this.posY = 0.0;
         }

         if (this.posX + n3 > window.getGuiScaledWidth()) {
            this.posX = window.getGuiScaledWidth() - n3;
         }

         if (this.posY + n4 >= window.getGuiScaledHeight()) {
            this.posY = window.getGuiScaledHeight() - n4;
         }

         long l = System.currentTimeMillis() - this.lastUpdateTime;
         double d = this.speed.getValue() / 50.0 * l;
         BackgroundBouncingLogoOption backgroundBouncingLogoOption;
         if (!(this.posX + n3 >= window.getGuiScaledWidth()) && !(this.posX <= 0.0)) {
            if (this.posY + n4 >= window.getGuiScaledHeight() || this.posY <= 0.0) {
               this.dirY *= -1;
               this.bounceCount++;
            }

            backgroundBouncingLogoOption = this;
         } else {
            backgroundBouncingLogoOption = this;
            this.dirX *= -1;
            this.bounceCount++;
         }

         backgroundBouncingLogoOption.posX = backgroundBouncingLogoOption.posX + d * this.dirX;
         this.posY = this.posY + d * this.dirY;
         renderer.begin(context.graphics());
         renderer.drawGraphicRectangle(textureGraphic, this.posX, this.posY, n3, n4);
         renderer.end();
         this.lastUpdateTime = System.currentTimeMillis();
      }
   }
}
