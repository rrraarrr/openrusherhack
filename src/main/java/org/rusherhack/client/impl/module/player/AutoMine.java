package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.world.FastBreak;

import java.util.Comparator;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoMine extends ToggleableModule {
   private Entity entity;
   private final BooleanSetting throughEntities = new BooleanSetting("ThroughEntities", true).setVisibility(() -> this.mode.getValue() == AutoMineMode.CONTINUOUS);
   private final EnumSetting<AutoMineMode> mode = new EnumSetting<>("Mode", AutoMineMode.CONTINUOUS);
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", false).setVisibility(() -> this.mode.getValue() == AutoMineMode.FEET);
   private final BooleanSetting focused = new BooleanSetting("Focused", false).setVisibility(() -> {
      if (this.mode.getValue() == AutoMineMode.CONTINUOUS) {
         return true;
      } else {
         return false;
      }
   });
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true).setVisibility(() -> this.mode.getValue() == AutoMineMode.FEET);
   private BlockPos blockPos;
   private final BooleanSetting requirePickaxe = new BooleanSetting("RequirePickaxe", true).setVisibility(() -> this.mode.getValue() == AutoMineMode.FEET);
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", false).setVisibility(() -> this.mode.getValue() == AutoMineMode.FEET);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting switchSetting = new BooleanSetting("Switch", true);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (AutoEat.INSTANCE.isEating()) {
         Globals.mc.gameMode.stopDestroyBlock();
      } else {
         switch ((AutoMineMode)this.mode.getValue()) {
            case CONTINUOUS:
               HitResult hit;
               HitResult hit2;
               if ((Boolean)this.throughEntities.getValue()) {
                  Vec3 vec;
                  Vec3 vec2 = (vec = Globals.mc.player.getEyePosition())
                     .add(
                        ((IMixinEntity)Globals.mc.player)
                           .invokeCalculateViewVector(Globals.mc.player.getXRot(), Globals.mc.player.getYRot())
                           .scale(PlayerUtils.getBlockReach())
                     );
                  hit2 = hit = RaycastHelper.clip(new ClipContext(vec, vec2, Block.OUTLINE, Fluid.NONE, Globals.mc.player));
               } else {
                  hit2 = hit = Globals.mc.hitResult;
               }

               BlockHitResult hit3;
               if (!(hit2 instanceof BlockHitResult)
                  || (hit3 = (BlockHitResult)hit).getType() != Type.BLOCK
                  || (Boolean)this.focused.getValue() && !Globals.mc.isWindowActive()) {
                  Globals.mc.gameMode.stopDestroyBlock();
                  return;
               }

               Globals.mc.gameMode.continueDestroyBlock(hit3.getBlockPos(), hit3.getDirection());
               Globals.mc.player.swing(InteractionHand.MAIN_HAND);
               return;
            case FEET:
               int n = InventoryUtils.findItemHotbar(ItemUtils::isPickaxe);
               if ((Boolean)this.requirePickaxe.getValue() && (n == -1 || n != InventoryUtils.getSelectedHotbarSlot() && !(Boolean)this.switchSetting.getValue())) {
                  return;
               } else {
                  if (this.blockPos != null && Globals.mc.level.isEmptyBlock(this.blockPos)) {
                     this.blockPos = null;
                  }

                  BlockHitResult hit4 = null;
                  double d = PlayerUtils.getBlockReach();
                  Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player, this.collapsibleSettingGroup::matches).iterator();

                  BlockHitResult hit5;
                  label106:
                  while (true) {
                     for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                        Entity entity2 = (Entity)it.next();
                        if (Globals.mc.player.distanceTo(entity2) > 7.0F) {
                           hit5 = hit4;
                           break label106;
                        }

                        BlockPos pos = entity2.blockPosition();
                        BlockState state;
                        if ((state = Globals.mc.level.getBlockState(pos)).getDestroySpeed(Globals.mc.level, pos) == -1.0F
                           && !state.getCollisionShape(Globals.mc.level, pos).isEmpty()) {
                           continue label106;
                        }

                        if (this.isSurrounded(pos)) {
                           BlockPos[] positions;
                           int n2 = (positions = ExplosionDamageHelper.getCrystalOffsets(pos, true)).length;

                           for (int i = 0; i < n2; i++) {
                              BlockPos pos2 = positions[i];
                              BlockState state2;
                              double d2;
                              BlockHitResult hit6;
                              if (!(state2 = Globals.mc.level.getBlockState(pos2)).isAir()
                                 && state2.getDestroySpeed(Globals.mc.level, pos2) != -1.0F
                                 && (
                                       hit6 = InteractionHelper.getInteractBlockHit(
                                          pos2, (Boolean)this.strictDir.getValue(), (Boolean)this.raytrace.getValue(), PlayerUtils.getBlockReach()
                                       )
                                    )
                                    != null
                                 && (d2 = RotationHelper.distanceToPlayer(pos2)) <= d) {
                                 d = d2;
                                 hit4 = hit6;
                                 this.entity = entity2;
                              }
                           }
                           continue label106;
                        }
                     }

                     hit5 = hit4;
                     break;
                  }

                  if (hit5 == null) {
                     return;
                  } else {
                     BlockPos pos3 = hit4.getBlockPos();
                     if (FastBreak.INSTANCE.isMiningPos(pos3)) {
                        return;
                     } else {
                        int n3 = InventoryUtils.findItemHotbar(ItemUtils::isPickaxe, Comparator.comparingDouble(a -> {
                           ItemStack stack = a;
                           return AutoTool.INSTANCE.getBreakSpeed(stack, Globals.mc.level.getBlockState(pos3));
                        }));
                        if ((Boolean)this.requirePickaxe.getValue() && (Boolean)this.switchSetting.getValue()) {
                           InventoryUtils.setHotbarSlot(n3);
                        }

                        if ((Boolean)this.rotate.getValue()) {
                           RusherHackAPI.getRotationManager().updateRotation(hit4, 180.0F);
                           if (!RusherHackAPI.getRotationManager().isLookingAt(hit4, (Boolean)this.strictDir.getValue())) {
                              return;
                           }
                        }

                        Globals.mc.gameMode.continueDestroyBlock(pos3, hit4.getDirection());
                        Globals.mc.player.swing(InteractionHand.MAIN_HAND);
                        this.blockPos = pos3;
                     }
                  }
               }
         }
      }
   }

   @Override
   public void onDisable() {
      Globals.mc.options.keyAttack.setDown(false);
      this.blockPos = null;
   }

   private boolean isSurrounded(BlockPos pos) {
      if (Globals.mc.level.getBlockState(pos.below()).isAir()) {
         return false;
      }

      BlockState state;
      if (!(state = Globals.mc.level.getBlockState(pos)).isAir() && state.getBlock().getExplosionResistance() >= 1200.0F) {
         return true;
      }

      BlockPos[] positions;
      int n = (positions = ExplosionDamageHelper.getCrystalOffsets(pos, false)).length;

      for (int i = 0; i < n; i++) {
         BlockPos pos2 = positions[i];
         BlockState state2;
         if ((state2 = Globals.mc.level.getBlockState(pos2)).isAir() || state2.getBlock().getExplosionResistance() < 1200.0F) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onEnable() {
      this.blockPos = null;
   }

   public AutoMine() {
      super("AutoMine", "Automatically mines", ModuleCategory.PLAYER);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withPlayers(true, false, true, true, true).setVisibilityGroup(() -> {
         if (this.mode.getValue() == AutoMineMode.FEET) {
            return true;
         } else {
            return false;
         }
      });
      this.requirePickaxe.addSubSettings(new Setting[]{this.switchSetting});
      this.registerSettings(this.mode, this.focused, this.throughEntities, this.collapsibleSettingGroup, this.requirePickaxe, this.strictDir, this.raytrace, this.rotate);
   }

   @Override
   public String getMetadata() {
      if (this.mode.getValue() == AutoMineMode.FEET) {
         return this.entity != null ? this.entity.getName().getString() : "";
      } else {
         return this.mode.getDisplayValue();
      }
   }
}
