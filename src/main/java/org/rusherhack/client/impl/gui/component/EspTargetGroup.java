package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.render.ESP;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.rusherhack.client.api.Globals;

public final class EspTargetGroup extends CollapsibleSettingGroup {
   public final ESP eSP;

   public EspTargetGroup(ESP esp) {
      this.eSP = esp;
   }

   @Override
   public boolean matches(Entity entity) {
      if (entity.equals(Globals.mc.getCameraEntity()) && Globals.mc.options.getCameraType().isFirstPerson()) {
         return false;
      } else {
         return entity instanceof ItemFrame ? (Boolean)this.eSP.itemFrames.getValue() : super.matches(entity);
      }
   }
}
