package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.dock.WindowTaskbarDock;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;
import org.rusherhack.client.impl.gui.window.ClassicWindowHandler;
import org.rusherhack.client.impl.util.enums.DockSide;
import org.rusherhack.client.impl.util.enums.ItemIndicatorSide;
import org.rusherhack.client.impl.util.enums.TaskbarSide;
import org.rusherhack.client.impl.module.client.ClickGUI;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.client.Windows;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.theme.ThemeBase;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class ClassicTheme extends ThemeBase {
   private final NumberSetting<Float> delay;
   private final NumberSetting<Float> delay2;
   public static final BooleanSetting outline = new BooleanSetting("Outline", true);
   private final EnumSetting<TaskbarSide> taskbarSide;
   public static final BooleanSetting screen = new BooleanSetting("Screen", false);
   public static final BooleanSetting scrollClamp = new BooleanSetting("ScrollClamp", false);
   public static final BooleanSetting displayScaling = new BooleanSetting("DisplayScaling", "Adjusts scale based on monitor resolution", true)
      .onChange(a -> ClassicTheme.displayScalingChanged = true);
   private Object pendingTooltipTarget;
   private final BooleanSetting tooltips;
   public static final NumberSetting<Integer> height = new NumberSetting<>("Height", 350, 100, 500).incremental(10.0);
   public static final boolean DEBUG_TOOLTIPS = System.getProperty("rusherhack.debugTooltips", "false").equalsIgnoreCase("true");
   private final NullSetting windows;
   public static ClassicTheme INSTANCE;
   public static final BooleanSetting dim = new BooleanSetting("Dim", "Darkens the un-focused parts of the panel", true);
   private Object lastTooltipTarget;
   private final ClassicWindowHandler classicWindowHandler;
   private final BooleanSetting settings;
   public static final NumberSetting<Float> percentage = new NumberSetting<>("Percentage", 0.4F, 0.0F, 1.0F);
   private final Timer timer;
   public static final BooleanSetting booleanSetting;
   private static final NullSetting items = new NullSetting("Items");
   public static final EnumSetting<ItemIndicatorSide> indicator = new EnumSetting<>("Indicator", ItemIndicatorSide.VERTICAL);
   public static final BooleanSetting blur = new BooleanSetting("Blur", false);
   public static final NumberSetting<Integer> strength;
   private final NumberSetting<Integer> opacity;
   private final BooleanSetting outline2;
   private final BooleanSetting textWrap;
   private static final NullSetting panels = new NullSetting("Panels");
   private static boolean displayScalingChanged = false;
   private final HudEditorHandler hudEditorHandler;
   private final ClickGuiPanelHandler clickGuiPanelHandler = new ClickGuiPanelHandler(this);

   @Subscribe(stage = Stage.POST)
   private void onRender2D(EventRender2D event) {
      boolean flag = DEBUG_TOOLTIPS && Globals.mc.screen instanceof RusherHackScreen;

      if (this.pendingTooltipTarget != this.lastTooltipTarget) {
         if (flag) {
            Logger logger = RusherHackClient.logger;
            String str = System.currentTimeMillis() + " TOOLTIP DEBUG 1: " + this.pendingTooltipTarget + " <- " + this.lastTooltipTarget;
            logger.info(str, new Object[]{new Exception()});
         }

         this.timer.reset();
      }

      this.lastTooltipTarget = this.pendingTooltipTarget;
      if (this.pendingTooltipTarget == null) {
         if (flag) {
            RusherHackClient.logger.info(System.currentTimeMillis() + " TOOLTIP DEBUG 2:");
         }
      } else if (!(this.pendingTooltipTarget instanceof Setting) || (Boolean)this.settings.getValue() && this.timer.passed(this.delay2.getValue() * 1000.0F)) {
         if (!this.timer.passed(this.delay.getValue() * 1000.0F)) {
            if (flag) {
               RusherHackClient.logger.info(System.currentTimeMillis() + " TOOLTIP DEBUG 4:");
            }
         } else {
            String str2 = this.pendingTooltipTarget.toString();
            Object obj = this.pendingTooltipTarget;
            if (this.pendingTooltipTarget instanceof IFeature) {
               IFeature feature;
               str2 = (feature = (IFeature)obj).getDescription();
            }

            if (str2 != null && !str2.isBlank()) {
               float f = 1.0F;
               Screen screen2 = Globals.mc.screen;
               if (Globals.mc.screen instanceof RusherHackScreen) {
                  RusherHackScreen rusherHackScreen;
                  f = (rusherHackScreen = (RusherHackScreen)screen2).getGuiScale();
               }

               if (flag) {
                  RusherHackClient.logger.info(System.currentTimeMillis() + " TOOLTIP DEBUG 5: " + str2 + " " + f);
               }

               this.renderTooltip(event.getGraphics(), str2, InputUtils.getMouseX(), InputUtils.getMouseY(), f);
               this.pendingTooltipTarget = null;
            }
         }
      }
   }

   private void renderTooltip(GuiGraphics graphics, String str, double d, double d2, float f) {
      if ((Boolean)this.tooltips.getValue()) {
         Matrix3x2fStack pose = graphics.pose();
         IRenderer2D renderer = RusherHackAPI.getRenderer2D();
         IFontRenderer font = RusherHackAPI.fonts().getFontRenderer();
         double d3 = Globals.mc.getWindow().getGuiScaledWidth();
         List list = this.textWrap.getValue() ? font.splitString(str, d3 / f / 4.0) : List.of(str);
         double d4 = 0.0;
         double d5 = 4.0;

         for (Iterator it = list.iterator(); it.hasNext(); ) {
            String str2 = (String)it.next();
            d4 = Math.max(d4, font.getStringWidth(str2) + 10.0);
            d5 += font.getFontHeight() + 1.0;
         }

         if (d + d4 * f > d3) {
            d -= d + d4 * f - d3;
         }

         pose.pushMatrix();
         pose.translate((float)d, (float)d2);
         pose.scale(f, f);
         pose.translate(0.0F, 6.0F);
         renderer.begin(graphics, font);
         font.setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadowSetting.getValue());
         renderer.drawRectangle(
            0.0, 0.0, d4, d5, 1.0F, ColorUtils.transparency(Color.BLACK.getRGB(), this.opacity.getValue()), this.getPrimaryColor().getRGB()
         );
         pose.translate(6.0F, 3.0F);
         double d6 = 0.0;
         Iterator it2 = list.iterator();

         for (Iterator it3 = it2; it3.hasNext(); d6 += font.getFontHeight() + 1.0) {
            String str3 = (String)it2.next();
            it3 = it2;
            font.drawString(str3, 0.0, d6, -1);
         }

         renderer.end();
         pose.popMatrix();
      }
   }

   public ClickGuiPanelHandler getClickGuiPanelHandler() {
      return this.clickGuiPanelHandler;
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      if (!displayScalingChanged && ClickGUI.scale.getValue() != 1.0F) {
         displayScaling.setValue(false);
      }
   }

   static {
      BooleanSetting setting = new BooleanSetting("ExternalPanelLock", true);
      booleanSetting = setting.setHidden(true);
      Integer n = 3;
      strength = new NumberSetting<>("Strength", n, 1, 5);
      panels.addSubSettings(dim, outline, height, booleanSetting);
      items.addSubSettings(new Setting[]{indicator});
      setting = blur;
      setting.addSubSettings(screen, strength);
      dim.addSubSettings(new Setting[]{percentage});
   }

   @Override
   public WindowHandlerBase getWindowHandler() {
      return this.classicWindowHandler;
   }

   public ClassicTheme() {
      super("Classic", "The default RusherHack theme", new Color(0, 100, 255, 200));
      this.hudEditorHandler = new HudEditorHandler(this);
      this.classicWindowHandler = new ClassicWindowHandler(this);
      this.tooltips = new BooleanSetting("Tooltips", true);
      this.delay = new NumberSetting<>("Delay", 0.0F, 0.0F, 1.0F).incremental(0.1F);
      this.settings = new BooleanSetting("Settings", true);
      this.delay2 = new NumberSetting<>("Delay", 0.5F, 0.0F, 1.0F).incremental(0.1F);
      this.textWrap = new BooleanSetting("TextWrap", true);
      this.opacity = new NumberSetting<>("Opacity", 200, 0, 255);
      this.outline2 = new BooleanSetting("Outline", true);
      this.windows = new NullSetting("Windows");
      this.taskbarSide = new EnumSetting<>("TaskbarSide", TaskbarSide.BOTTOM).onChange(a -> {
         TaskbarSide taskbarSide2 = a;
         WindowHandlerBase windowHandlerBase;
         if ((windowHandlerBase = RusherHackClient.rusherHackClient.getWindowManager().getWindowHandler()) instanceof ClassicWindowHandler) {
            WindowTaskbarDock windowTaskbarDock = ((ClassicWindowHandler)windowHandlerBase).getWindowTaskbarDock();
            if (taskbarSide2 == TaskbarSide.TOP) {
               windowTaskbarDock.setDockSide(DockSide.TOP);
               return;
            }

            windowTaskbarDock.setDockSide(DockSide.BOTTOM);
         }
      });
      this.timer = new Timer();
      this.pendingTooltipTarget = null;
      this.lastTooltipTarget = null;
      INSTANCE = this;
      this.settings.addSubSettings(new Setting[]{this.delay2});
      this.tooltips.addSubSettings(this.delay, this.settings, this.textWrap, this.opacity, this.outline2);
      this.windows.addSubSettings(new Setting[]{this.taskbarSide});
      this.registerSettings(displayScaling, this.tooltips, panels, items, this.windows, scrollClamp, blur);
      RusherHackClient.eventBus.subscribe(this);
   }

   public void requestTooltip(Object obj) {
      if (DEBUG_TOOLTIPS && Globals.mc.screen instanceof RusherHackScreen) {
         RusherHackClient.logger.info(System.currentTimeMillis() + " REQUESTED TOOLTIP: " + obj);
      }

      this.pendingTooltipTarget = obj;
   }

   @Override
   public HudHandlerBase getHudHandler() {
      return this.hudEditorHandler;
   }

   @Override
   public boolean deserialize(JsonElement element) {
      boolean flag;
      JsonObject json;
      if ((flag = super.deserialize(element)) && (json = element.getAsJsonObject()).has("panels")) {
         JsonObject json2;
         if ((json2 = json.getAsJsonObject("panels")).has("clickgui")) {
            this.getClickGuiPanelHandler().deserialize(json2.getAsJsonArray("clickgui"));
         }

         if (json2.has("hud")) {
            this.getHudHandler().getHudManagerPanel().deserialize(json2.getAsJsonArray("hud"));
         }
      }

      return flag;
   }

   @Override
   public org.rusherhack.client.api.ui.panel.PanelHandlerBase<?> getClickGuiHandler() { return this.getClickGuiPanelHandler(); }
}
