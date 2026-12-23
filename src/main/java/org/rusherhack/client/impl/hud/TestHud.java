package org.rusherhack.client.impl.hud;
import java.awt.Color;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class TestHud extends TextHudElement {
   private final BooleanSetting idkAnymore = new BooleanSetting("idk anymore", true);
   private final BooleanSetting test1 = new BooleanSetting("Test1", true);
   private final NumberSetting<Double> scale = new NumberSetting<>("Scale", 1.0, 0.5, 2.0);
   private final ColorSetting testColor = new ColorSetting("test color", Color.CYAN);
   private final BooleanSetting test2ButSubSetting = new BooleanSetting("Test2 but sub setting", true);
   private final EnumSetting<TestHudF> testEnum = new EnumSetting<>("TestEnum", TestHudF.ONE);
   private final BooleanSetting aNOTHERONELOL = new BooleanSetting("ANOTHER ONE LOL", true);
   private final StringSetting testString = new StringSetting("test string", "test");

   @Override
   public double getScale() {
      return super.getScale() * this.scale.getValue();
   }

   public TestHud() {
      super("Test");
      this.test2ButSubSetting.addSubSettings(new Setting[]{this.aNOTHERONELOL});
      this.test1.addSubSettings(this.test2ButSubSetting, this.idkAnymore);
      this.registerSettings(this.scale, this.testEnum, this.test1, this.testColor, this.testString);
      this.setToggled(true);
   }

   @Override
   public String getText() {
      return "this is an epic test";
   }
}
