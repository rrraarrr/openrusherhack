package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.gui.screen.HudEditorScreen;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import org.rusherhack.client.impl.util.enums.ChatFilterMode;
import org.rusherhack.client.impl.util.enums.NotificationDisplayMode;
import java.awt.Color;
import java.util.Iterator;
import net.minecraft.util.profiling.Profiler;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class HUD extends ToggleableModule {
   public static final BooleanSetting macroOutput = new BooleanSetting("MacroOutput", "Toggle whether macro command's output gets printed to chat", true);
   public static final BooleanSetting snapping = new BooleanSetting("Snapping", "Snapping to screen corners", true);
   public static final BooleanSetting global = new BooleanSetting("Global", "Sync all hud colors", false).setVisibility(() -> {
      if (!(Boolean)HUD.themeSync.getValue()) {
         return true;
      } else {
         return false;
      }
   });
   private final NullSetting colors = new NullSetting("Colors");
   public static final NumberSetting<Integer> strength;
   public static final NumberSetting<Double> scale = new NumberSetting<>("Scale", "Scale of the entire HUD", 1.0, 0.5, 2.0).incremental(0.1);
   public static final BooleanSetting blur = new BooleanSetting("Blur", false);
   public static final ColorSetting disableColor = new ColorSetting("DisableColor", Color.WHITE);
   public static final BooleanSetting typeColors = new BooleanSetting("TypeColors", "Toggle displaying notification type colors in chat notifications", true);
   public static final ColorSetting primary = new ColorSetting("Primary", new Color(255, 255, 255));
   public static final ColorSetting secondary = new ColorSetting("Secondary", new Color(0, 100, 255));
   public static final BooleanSetting themeSync = new BooleanSetting("ThemeSync", "Sync HUD colors with theme", false);
   public static final NumberSetting<Float> scale2 = new NumberSetting<>("Scale", 1.0F, 0.1F, 2.0F).incremental(0.1F);
   public static final BooleanSetting moduleToggle = new BooleanSetting("ModuleToggle", "Show notifications when modules are toggled", true);
   public static final BooleanSetting background = new BooleanSetting("Background", "Background behind HUD elements", false);
   public static final EnumSetting<NotificationDisplayMode> mode = new EnumSetting<>("Mode", NotificationDisplayMode.HUD);
   public static final BooleanSetting typePrefix = new BooleanSetting("TypePrefix", "Toggle displaying notification type prefix in chat notifications", true);
   public static final BooleanSetting clamping = new BooleanSetting("Clamping", "Clamp to screen edges", false);
   public static final EnumSetting<ChatFilterMode> filter = new EnumSetting<>("Filter", ChatFilterMode.OFF);
   public static final ColorSetting color = new ColorSetting("Color", new Color(0, 0, 0, 50));
   public static final ColorSetting enableColor = new ColorSetting("EnableColor", Color.WHITE);
   public static final NumberSetting<Integer> range = new NumberSetting<>("Range", 50, 10, 50);
   private final BooleanSetting notifications = new BooleanSetting("Notifications", true);

   @Override
   public AbstractCommand createCommand() {
      AbstractCommand cmd = super.createCommand();
      Iterator it = RusherHackClient.rusherHackClient.getHudManager().getElements().iterator();

      while (it.hasNext()) {
         AbstractCommand cmd2;
         if ((cmd2 = ((HudElement)it.next()).createCommand()) != null) {
            cmd.registerSubCommand(cmd2);
         }
      }

      return cmd;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().tick();
   }

   @Override
   public boolean isListening() {
      return true;
   }

   @Override
   public void onKeybindEvent() {
      HudEditorScreen hudEditorScreen;
      (hudEditorScreen = RusherHackClient.rusherHackClient.getThemeManager().getOrCreateHudEditorScreen()).setParentScreen(Globals.mc.screen);
      Globals.mc.setScreen(hudEditorScreen);
   }

   @Override
   public boolean reset() {
      RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().setDefaultPositions();
      RusherHackClient.rusherHackClient.getHudManager().getElements().forEach(IFeatureConfigurable::reset);
      return super.reset();
   }

   public HUD() {
      super("HUD", "In-Game Heads up Display", ModuleCategory.CLIENT);
      this.setToggled(true);
      RusherHackClient.rusherHackClient.getBindManager().setBind(this, new KeyboardKey(44));
      this.colors.addSubSettings(themeSync, global);
      this.notifications.addSubSettings(mode, scale2, filter, moduleToggle, macroOutput, typePrefix, typeColors);
      this.registerSettings(scale, this.colors, background, clamping, snapping, this.notifications);
   }

   private boolean isDebugOverlayVisible() {
      if (!Globals.mc.debugEntries.isOverlayVisible() || Globals.mc.options.hideGui && Globals.mc.screen == null) {
         return false;
      }

      return true;
   }

   @Subscribe(priority = -9999)
   private void onRender2D(EventRender2D event) {
      if (this.isToggled()) {
         Profiler.get().push("rusherhack_hud");
         if (!this.isDebugOverlayVisible() && !(Globals.mc.screen instanceof HudEditorScreen)) {
            RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().renderElements(event.getRenderContext(), -1.0, -1.0);
         }

         if (!(Globals.mc.screen instanceof WindowsScreen) && !RusherHackClient.rusherHackClient.getWindowManager().getVisibleWindows().isEmpty()) {
            RusherHackClient.rusherHackClient.getThemeManager().getWindowsTheme().getWindowHandler().render(event.getRenderContext(), -1.0, -1.0);
         }

         RusherHackClient.rusherHackClient.getNotificationManager().render(event.getRenderContext());
         Profiler.get().pop();
      }
   }

   static {
      Integer n = 3;
      strength = new NumberSetting<>("Strength", n, 1, 5);
      global.addSubSettings(primary, secondary);
      background.addSubSettings(color, blur);
      snapping.addSubSettings(range);
      blur.addSubSettings(strength);
      moduleToggle.addSubSettings(enableColor, disableColor);
   }
}
