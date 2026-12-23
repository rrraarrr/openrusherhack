package org.rusherhack.client.impl.module.world;
import java.awt.Color;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class Environment extends ToggleableModule {
   public final BooleanSetting world = new BooleanSetting("World", "Changes the color of the world", false);
   private final BooleanSetting nether = new BooleanSetting("Nether", true);
   public final BooleanSetting end2 = new BooleanSetting("End", true);
   private final BooleanSetting fog = new BooleanSetting("Fog", false);
   private final ColorSetting color = new ColorSetting("Color", Color.CYAN);
   private final BooleanSetting overworld = new BooleanSetting("Overworld", true);
   public final ColorSetting color2 = new ColorSetting("Color", Color.CYAN).setAlphaAllowed(false);
   public final ColorSetting color3 = new ColorSetting("Color", Color.CYAN).setAlphaAllowed(false);
   public final BooleanSetting overworld2 = new BooleanSetting("Overworld", true);
   private final BooleanSetting end = new BooleanSetting("End", true);
   public final BooleanSetting cloud = new BooleanSetting("Cloud", "Changes the color of clouds", false);
   private final ColorSetting color4 = new ColorSetting("Color", Color.CYAN);
   public final ColorSetting color5 = new ColorSetting("Color", Color.CYAN).setAlphaAllowed(false);
   private final ColorSetting color6 = new ColorSetting("Color", Color.CYAN);
   public static Environment INSTANCE;
   public final ColorSetting color7 = new ColorSetting("Color", Color.CYAN).setAlphaAllowed(false);
   public final BooleanSetting nether2 = new BooleanSetting("Nether", true);
   public final BooleanSetting sky = new BooleanSetting("Sky", "Changes the color of the sky", false);
   public final ColorSetting colorSetting = new ColorSetting("Color", Color.CYAN).setAlphaAllowed(false);

   public Environment() {
      super("Environment", "Modifies the environment", ModuleCategory.WORLD);
      INSTANCE = this;
      this.world.addSubSettings(new Setting[]{this.color5});
      this.fog.addSubSettings(this.overworld, this.nether, this.end);
      this.overworld.addSubSettings(new Setting[]{this.color4});
      this.nether.addSubSettings(new Setting[]{this.color});
      this.end.addSubSettings(new Setting[]{this.color6});
      this.sky.addSubSettings(this.overworld2, this.nether2, this.end2);
      this.overworld2.addSubSettings(new Setting[]{this.color2});
      this.nether2.addSubSettings(new Setting[]{this.color3});
      this.end2.addSubSettings(new Setting[]{this.colorSetting});
      this.cloud.addSubSettings(new Setting[]{this.color7});
      this.registerSettings(this.world, this.sky, this.cloud);
   }
}
