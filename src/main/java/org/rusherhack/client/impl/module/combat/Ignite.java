package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.Reach;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Ignite extends ToggleableModule {
   private final NumberSetting<Float> reach = new NumberSetting<>("Reach", 4.5F, 0.0F, 6.0F);
   private final Timer timer = new Timer();
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 5, 0, 20);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting swap = new BooleanSetting("Swap", true);

   public Ignite() {
      super("Ignite", "Light players up on fire with a flint and steel or fire charge", ModuleCategory.COMBAT);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      collapsibleSettingGroup2 = collapsibleSettingGroup2.withDefaults(true, false);
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withPlayers(true, true, true, true, true);
      this.rotate.addSubSettings(new Setting[]{this.speed});
      this.registerSettings(this.reach, this.delay, this.swap, this.rotate, this.collapsibleSettingGroup);
   }

   private Entity findTarget() {
      Entity entity = null;
      float value = this.reach.getValue();
      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         float f2;
         Entity entity2;
         if ((entity2 = (Entity)it.next()) != null && this.collapsibleSettingGroup.matches(entity2) && (f2 = Globals.mc.player.distanceTo(entity2)) <= value) {
            value = f2;
            entity = entity2;
         }
      }

      return entity;
   }

   private boolean isIgniteItem(ItemStack stack) {
      if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.ticksPassed(this.delay.getValue())) {
         int n;
         if ((n = InventoryUtils.findItemHotbar(this::isIgniteItem)) != -1) {
            Entity entity;
            if ((entity = this.findTarget()) == null) {
               return;
            }

            if (!Globals.mc.level.getBlockState(entity.blockPosition()).isAir()) {
               return;
            }

            BlockPos pos = entity.blockPosition().below();
            if (Globals.mc.level.getBlockState(pos).isAir()) {
               return;
            }

            BlockHitResult hit;
            if ((Boolean)this.rotate.getValue()) {
               IRotationManager rotationManager;
               (rotationManager = RusherHackAPI.getRotationManager()).updateRotation(pos, this.speed.getValue());
               if ((hit = rotationManager.getLookRaycast(pos)).getType() == Type.MISS) {
                  return;
               }
            } else {
               hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            }

            int n2 = InventoryUtils.getSelectedHotbarSlot();
            if (!this.isIgniteItem(Globals.mc.player.getMainHandItem()) && (Boolean)this.swap.getValue()) {
               InventoryUtils.setHotbarSlot(n);
            }

            Globals.mc.gameMode.useItemOn(Globals.mc.player, InteractionHand.MAIN_HAND, hit);
            Globals.mc.player.swing(InteractionHand.MAIN_HAND);
            if ((Boolean)this.swap.getValue()) {
               InventoryUtils.setHotbarSlot(n2);
            }

            this.timer.reset();
         }
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.delay.getValue());
   }
}
