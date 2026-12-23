package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class TriggerBot extends ToggleableModule {
   private final Timer timer = new Timer();
   private final BooleanSetting weaponCheck = new BooleanSetting("WeaponCheck", false);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final NumberSetting<Float> attackSpeed = new NumberSetting<>("AttackSpeed", 5.0F, 1.0F, 20.0F);

   public TriggerBot() {
      super("TriggerBot", "Automatically attack entities that are on your crosshair", ModuleCategory.COMBAT);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withDefaults(true, false);
      this.registerSettings(this.weaponCheck, this.attackSpeed, this.collapsibleSettingGroup);
   }

   @Subscribe
   public void onUpdate(EventUpdate event) {
      if (!Globals.mc.player.isSpectator() && Globals.mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
         if (Globals.mc.screen == null && this.hasRequiredWeapon(Globals.mc.player.getMainHandItem())) {
            HitResult hit = Globals.mc.hitResult;
            EntityHitResult hit2;
            if (Globals.mc.hitResult instanceof EntityHitResult && (hit2 = (EntityHitResult)hit).getType() == Type.ENTITY && this.collapsibleSettingGroup.matches(hit2.getEntity())) {
               if (!this.timer.passed(1000.0F / this.attackSpeed.getValue())) {
                  return;
               }

               Globals.mc.gameMode.attack(Globals.mc.player, hit2.getEntity());
               Globals.mc.player.swing(InteractionHand.MAIN_HAND);
               this.timer.reset();
            }
         }
      }
   }

   private boolean hasRequiredWeapon(ItemStack stack) {
      if (!(Boolean)this.weaponCheck.getValue()) {
         return true;
      } else {
         return ItemUtils.isMeleeWeapon(stack);
      }
   }
}
