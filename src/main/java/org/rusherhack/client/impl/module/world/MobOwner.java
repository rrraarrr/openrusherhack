package org.rusherhack.client.impl.module.world;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.rusherhack.client.PlayerNameResolver;
import org.rusherhack.client.api.accessors.entity.IMixinProjectile;
import org.rusherhack.client.api.events.render.EventRenderEntity$Nametag;
import org.rusherhack.client.api.events.render.EventRenderEntity$Nametag$Check;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class MobOwner extends ToggleableModule {
   public static MobOwner INSTANCE;
   private final BooleanSetting pearls = new BooleanSetting("Pearls", true);

   public MobOwner() {
      super("MobOwner", "Tells you the identity of who tamed a mob", ModuleCategory.WORLD);
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.pearls});
   }

   @Subscribe
   private void onRenderEntityNametagCheck(EventRenderEntity$Nametag$Check check) {
      Entity entity;
      if ((entity = check.getEntity()) instanceof OwnableEntity && ((OwnableEntity)entity).getOwnerReference() != null) {
         check.setShouldShowName(true);
      } else {
         Entity entity2;
         if ((entity2 = check.getEntity()) instanceof ThrownEnderpearl) {
            ThrownEnderpearl thrownEnderpearl = (ThrownEnderpearl)entity2;
            if ((Boolean)this.pearls.getValue()) {
               IMixinProjectile projectile = (IMixinProjectile)thrownEnderpearl;
               check.setShouldShowName(true);
            }
         }
      }
   }

   @Subscribe
   private void onRenderEntityNametag(EventRenderEntity$Nametag nametag) {
      OwnableEntity ownableEntity;
      Entity entity;
      if ((entity = nametag.getEntity()) instanceof OwnableEntity && (ownableEntity = (OwnableEntity)entity).getOwnerReference() != null) {
         nametag.setDisplayName(Component.literal("Owned by " + PlayerNameResolver.resolveUsername(ownableEntity.getOwnerReference().getUUID().toString())));
      } else {
         Entity entity2;
         if ((entity2 = nametag.getEntity()) instanceof ThrownEnderpearl) {
            ThrownEnderpearl thrownEnderpearl = (ThrownEnderpearl)entity2;
            IMixinProjectile projectile;
            if ((Boolean)this.pearls.getValue() && (projectile = (IMixinProjectile)thrownEnderpearl).getOwner() != null) {
               UUID uuid = projectile.getOwner().getUUID();
               nametag.setDisplayName(Component.literal("Thrown by " + PlayerNameResolver.resolveUsername(uuid.toString())));
            }
         }
      }
   }
}
