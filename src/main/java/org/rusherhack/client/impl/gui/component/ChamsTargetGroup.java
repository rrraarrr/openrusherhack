package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.render.Chams;

import net.minecraft.world.entity.Entity;
import org.rusherhack.client.api.Globals;

public final class ChamsTargetGroup extends CollapsibleSettingGroup {
   @Override
   public boolean matches(Entity entity) {
      return entity.equals(Globals.mc.getCameraEntity()) && Globals.mc.options.getCameraType().isFirstPerson() ? false : super.matches(entity);
   }

   public ChamsTargetGroup(Chams chams, String str, String str2) {
      super(str, str2);
   }
}
