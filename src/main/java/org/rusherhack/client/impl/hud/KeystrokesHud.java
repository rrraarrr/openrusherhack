package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.KeystrokesColorSetting;

import java.awt.Color;
import net.minecraft.client.KeyMapping;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class KeystrokesHud extends ResizeableHudElement {
   private final BooleanSetting spaceButton;
   private final BooleanSetting mouseButtons;
   private final ColorSetting colorSetting = new KeystrokesColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> {
      if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
         return true;
      } else {
         return false;
      }
   }).setAlphaAllowed(false);

   @Override
   public double getHeight() {
      return 129.0;
   }

   private int getKeyColor(KeyMapping keyMapping) {
      return keyMapping.isDown() ? 2097152000 : 838860800;
   }

   public KeystrokesHud() {
      super("Keystrokes");
      this.mouseButtons = new BooleanSetting("MouseButtons", true);
      this.spaceButton = new BooleanSetting("SpaceButton", true);
      this.setDescription("Shows what movement keys are being pressed");
      this.registerSettings(this.colorSetting, this.mouseButtons, this.spaceButton);
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      double d3 = (this.getWidth() - 12.0) / 3.0;
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      int color = this.colorSetting.getValueRGB();
      if ((Boolean)this.mouseButtons.getValue()) {
         renderer.drawRectangle(3.0, 3.0, d3, d3, this.getKeyColor(Globals.mc.options.keyAttack));
         font.drawString("LMB", 3.0 + d3 / 2.0 - font.getStringWidth("LMB") / 2.0, 3.0 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      }

      String name = Globals.mc.options.keyUp.getTranslatedKeyMessage().getString();
      renderer.drawRectangle(6.0 + d3, 3.0, d3, d3, this.getKeyColor(Globals.mc.options.keyUp));
      font.drawString(name, 6.0 + d3 + d3 / 2.0 - font.getStringWidth(name) / 2.0, 3.0 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      if ((Boolean)this.mouseButtons.getValue()) {
         renderer.drawRectangle(9.0 + d3 * 2.0, 3.0, d3, d3, this.getKeyColor(Globals.mc.options.keyUse));
         font.drawString("RMB", 9.0 + d3 * 2.0 + d3 / 2.0 - font.getStringWidth("RMB") / 2.0, 3.0 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      }

      String name2 = Globals.mc.options.keyLeft.getTranslatedKeyMessage().getString();
      renderer.drawRectangle(3.0, 6.0 + d3, d3, d3, this.getKeyColor(Globals.mc.options.keyLeft));
      font.drawString(name2, 3.0 + d3 / 2.0 - font.getStringWidth(name2) / 2.0, 6.0 + d3 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      String name3 = Globals.mc.options.keyDown.getTranslatedKeyMessage().getString();
      renderer.drawRectangle(6.0 + d3, 6.0 + d3, d3, d3, this.getKeyColor(Globals.mc.options.keyDown));
      font.drawString(name3, 6.0 + d3 + d3 / 2.0 - font.getStringWidth(name3) / 2.0, 6.0 + d3 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      String name4 = Globals.mc.options.keyRight.getTranslatedKeyMessage().getString();
      renderer.drawRectangle(9.0 + d3 * 2.0, 6.0 + d3, d3, d3, this.getKeyColor(Globals.mc.options.keyRight));
      font.drawString(name4, 9.0 + d3 * 2.0 + d3 / 2.0 - font.getStringWidth(name4) / 2.0, 6.0 + d3 + d3 / 2.0 - font.getFontHeight() / 2.0, color);
      if ((Boolean)this.spaceButton.getValue()) {
         renderer.drawRectangle(3.0, 9.0 + d3 * 2.0, d3 * 3.0 + 6.0, d3, this.getKeyColor(Globals.mc.options.keyJump));
         font.drawString(
            "SPACE", 3.0 + (d3 * 3.0 + 6.0) / 2.0 - font.getStringWidth("SPACE") / 2.0, 9.0 + d3 * 2.0 + d3 / 2.0 - font.getFontHeight() / 2.0, color
         );
      }
   }

   @Override
   public double getWidth() {
      return 129.0;
   }
}
