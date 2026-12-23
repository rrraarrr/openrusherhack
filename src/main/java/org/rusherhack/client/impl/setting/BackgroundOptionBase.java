package org.rusherhack.client.impl.setting;

import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public abstract class BackgroundOptionBase extends BooleanSetting {
   public BackgroundOptionBase(String str) {
      super(str, false);
   }

   public void registerSubSettings(Setting<?>... setting) {
      this.addSubSettings(setting);
   }

   public abstract void render(int n, int n2, RenderContext context, IRenderer2D renderer);
}
