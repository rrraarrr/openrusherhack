package org.rusherhack.client.impl.module.render;
import java.awt.Color;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.impl.events.game.render.EventRenderOverlay;
import org.rusherhack.client.impl.events.game.render.RenderOverlayType;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Crosshair extends ToggleableModule {
   private int expandTicks;
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 1.0F, 0.0F, 10.0F).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final NumberSetting<Float> hOffset = new NumberSetting<>("HOffset", 0.0F, -10.0F, 10.0F).incremental(1.0);
   private boolean expanding;
   private final NumberSetting<Float> dynamicGap = new NumberSetting<>("DynamicGap", 2.0F, 0.0F, 10.0F).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO) && (Boolean)this.dynamic.getValue());
   private final NumberSetting<Float> gap = new NumberSetting<>("Gap", 1.0F, 0.0F, 10.0F).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final EnumSetting<CrosshairMode> mode = new EnumSetting<>("Mode", CrosshairMode.CSGO);
   private final NumberSetting<Float> length = new NumberSetting<>("Length", 4.0F, 0.0F, 100.0F).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final BooleanSetting outline = new BooleanSetting("Outline", true).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final ColorSetting color = new ColorSetting("Color", Color.CYAN).setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final BooleanSetting dynamic = new BooleanSetting("Dynamic", "Expands the crosshair while moving", false)
      .setVisibility(() -> this.mode.getValue().equals(CrosshairMode.CSGO));
   private final NumberSetting<Float> vOffset = new NumberSetting<>("VOffset", 0.0F, -10.0F, 10.0F).incremental(1.0);

   public Crosshair() {
      super("Crosshair", "Custom crosshair", ModuleCategory.RENDER);
      this.registerSettings(this.mode, this.dynamic, this.length, this.width, this.gap, this.dynamicGap, this.color, this.outline, this.hOffset, this.vOffset);
   }

   @Subscribe
   private void onRenderOverlay(EventRenderOverlay event) {
      if (event.getRenderOverlayType().equals(RenderOverlayType.CROSSHAIR) && Globals.mc.options.getCameraType().isFirstPerson() && !Globals.mc.getDebugOverlay().showDebugScreen()) {
         event.setCancelled(true);
      }
   }

   @Subscribe(priority = -1)
   public void onUpdate(EventUpdate event) {
      if (Globals.mc.player.isHandsBusy() || Globals.mc.player.swinging || Freecam.freecam.isToggled()) {
         this.expanding = true;
         this.expandTicks = 0;
      }

      if (this.expanding) {
         this.expandTicks++;
      }

      if (this.expandTicks >= 6 && this.expanding) {
         this.expanding = false;
         this.expandTicks = 0;
      }
   }

   @Subscribe(priority = -99)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.options.getCameraType().isFirstPerson() && !Globals.mc.getDebugOverlay().showDebugScreen()) {
         GuiGraphics graphics = event.getGraphics();
         int n = this.color.getValue().getRGB();
         float f = Globals.mc.getWindow().getGuiScaledWidth() / 2.0F + this.hOffset.getValue();
         float f2 = Globals.mc.getWindow().getGuiScaledHeight() / 2.0F + this.vOffset.getValue();
         boolean flag = !(!(Boolean)this.dynamic.getValue() || !PlayerUtils.getInput().hasHorizontalInput() && !this.expanding);

         float f3 = this.gap.getValue() + (flag ? this.dynamicGap.getValue() : 0.0F);
         switch ((CrosshairMode)this.mode.getValue()) {
            case CSGO:
               IRenderer2D renderer = RusherHackAPI.getRenderer2D();
               renderer.begin(graphics);
               IRenderer2D renderer2;
               if ((Boolean)this.outline.getValue()) {
                  renderer.drawOutlinedRectangle(
                     f - this.width.getValue() / 2.0F,
                     f2 - f3 - this.length.getValue(),
                     this.width.getValue().floatValue(),
                     this.length.getValue().floatValue(),
                     0.5F,
                     n,
                     -1442840576
                  );
                  renderer.drawOutlinedRectangle(
                     f - f3 - this.length.getValue(),
                     f2 - this.width.getValue() / 2.0F,
                     this.length.getValue().floatValue(),
                     this.width.getValue().floatValue(),
                     0.5F,
                     n,
                     -1442840576
                  );
                  renderer.drawOutlinedRectangle(
                     f + f3,
                     f2 - this.width.getValue() / 2.0F,
                     this.length.getValue().floatValue(),
                     this.width.getValue().floatValue(),
                     0.5F,
                     n,
                     -1442840576
                  );
                  renderer.drawOutlinedRectangle(
                     f - this.width.getValue() / 2.0F,
                     f2 + f3,
                     this.width.getValue().floatValue(),
                     this.length.getValue().floatValue(),
                     0.5F,
                     n,
                     -1442840576
                  );
                  renderer2 = renderer;
               } else {
                  renderer.drawRectangle(
                     f - this.width.getValue() / 2.0F,
                     f2 - f3 - this.length.getValue(),
                     this.width.getValue().floatValue(),
                     this.length.getValue().floatValue(),
                     n
                  );
                  renderer.drawRectangle(
                     f - f3 - this.length.getValue(),
                     f2 - this.width.getValue() / 2.0F,
                     this.length.getValue().floatValue(),
                     this.width.getValue().floatValue(),
                     n
                  );
                  renderer.drawRectangle(
                     f + f3, f2 - this.width.getValue() / 2.0F, this.length.getValue().floatValue(), this.width.getValue().floatValue(), n
                  );
                  renderer.drawRectangle(
                     f - this.width.getValue() / 2.0F, f2 + f3, this.width.getValue().floatValue(), this.length.getValue().floatValue(), n
                  );
                  renderer2 = renderer;
               }

               renderer2.end();
               break;
            case DEBUG:
               Camera camera = Globals.mc.gameRenderer.getMainCamera();
               Globals.mc.gui.getDebugOverlay().render3dCrosshair(camera);
         }

         if (Globals.mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
            int n2 = graphics.guiWidth() / 2 - 8;
            int n3 = graphics.guiHeight() / 2 + 4 + (int)(this.length.getValue() + f3);
            float f4;
            if ((f4 = Globals.mc.player.getAttackStrengthScale(0.0F)) < 1.0F) {
               graphics.blitSprite(RenderPipelines.CROSSHAIR, Gui.CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, n2, n3, 16, 4);
               graphics.blitSprite(RenderPipelines.CROSSHAIR, Gui.CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, n2, n3, (int)(f4 * 17.0F), 4);
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }
}
