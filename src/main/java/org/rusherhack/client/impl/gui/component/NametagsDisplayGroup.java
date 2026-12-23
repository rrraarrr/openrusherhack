package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.render.Nametags;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.rusherhack.client.api.Globals;

public final class NametagsDisplayGroup extends CollapsibleSettingGroup {
   public final Nametags nametags;

   public NametagsDisplayGroup(Nametags nametags2) {
      this.nametags = nametags2;
   }

   @Override
   public boolean matches(Entity entity) {
      if (entity.equals(Globals.mc.getCameraEntity()) && Globals.mc.options.getCameraType().isFirstPerson()) {
         return false;
      } else {
         return entity instanceof ArmorStand ? (Boolean)this.nametags.armorStands.getValue() : super.matches(entity);
      }
   }
}
