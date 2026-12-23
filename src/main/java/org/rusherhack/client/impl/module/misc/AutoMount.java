package org.rusherhack.client.impl.module.misc;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Donkey;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.equine.Mule;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoMount extends ToggleableModule {
   private final BooleanSetting minecarts = new BooleanSetting("Minecarts", true);
   private final BooleanSetting pigs = new BooleanSetting("Pigs", true);
   private final BooleanSetting boats = new BooleanSetting("Boats", true);
   private final BooleanSetting horses = new BooleanSetting("Horses", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting llamas = new BooleanSetting("Llamas", true);
   private final BooleanSetting beds = new BooleanSetting("Beds", false);
   private final BooleanSetting camels = new BooleanSetting("Camels", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private final NullSetting targets = new NullSetting("Targets");
   private BedBlockEntity bedBlockEntity;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 1.0F, 6.0F);
   private Entity entity;
   private final BooleanSetting donkeys = new BooleanSetting("Donkeys", true);
   private final Timer timer = new Timer();
   private final BooleanSetting tamed = new BooleanSetting("Tamed", true);

   private boolean isBedInReach(BlockPos pos) {
      Vec3 vec = Vec3.atBottomCenterOf(pos);
      if (Math.abs(Globals.mc.player.getX() - vec.x()) <= 3.0
         && Math.abs(Globals.mc.player.getY() - vec.y()) <= 2.0
         && Math.abs(Globals.mc.player.getZ() - vec.z()) <= 3.0) {
         return true;
      } else {
         return false;
      }
   }

   private void tryUseBed() {
      if ((Boolean)this.beds.getValue() && this.isValidBed(this.bedBlockEntity)) {
         if (this.bedBlockEntity == null) {
            Iterator it = WorldUtils.getBlockEntities(true).iterator();

            AutoMount autoMount;
            while (true) {
               if (!it.hasNext()) {
                  autoMount = this;
                  break;
               }

               BlockEntity blockEntity;
               if ((blockEntity = (BlockEntity)it.next()) instanceof BedBlockEntity) {
                  BedBlockEntity bedBlockEntity2 = (BedBlockEntity)blockEntity;
                  if (RotationHelper.eyeDistanceTo(blockEntity.getBlockPos()) > this.range.getValue()) {
                     autoMount = this;
                     break;
                  }

                  if (this.isValidBed(bedBlockEntity2)) {
                     autoMount = this;
                     this.bedBlockEntity = bedBlockEntity2;
                     break;
                  }
               }
            }

            if (autoMount.bedBlockEntity == null) {
               return;
            }
         }

         BlockPos pos = this.bedBlockEntity.getBlockPos();
         BlockHitResult hit;
         if ((Boolean)this.rotate.getValue()) {
            RusherHackAPI.getRotationManager().updateRotation(pos);
            if ((hit = RusherHackAPI.getRotationManager().getLookRaycast(pos)).getType() == Type.MISS) {
               return;
            }
         } else {
            hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
         }

         Globals.mc.gameMode.useItemOn(Globals.mc.player, InteractionHand.MAIN_HAND, hit);
         Globals.mc.player.swing(InteractionHand.MAIN_HAND);
         this.timer.reset();
         this.bedBlockEntity = null;
      } else {
         this.bedBlockEntity = null;
      }
   }

   private boolean isBedPartInReach(BlockPos pos, Direction dir) {
      if (!this.isBedInReach(pos) && !this.isBedInReach(pos.relative(dir.getOpposite()))) {
         return false;
      }

      return true;
   }

   private boolean isBedObstructed(BlockState state, BlockPos pos, Direction dir) {
      BlockPos pos2 = pos.above();
      if (this.isNotSuffocating(state, pos2) && this.isNotSuffocating(state, pos2.relative(dir.getOpposite()))) {
         return false;
      }

      return true;
   }

   private boolean isValidBed(BedBlockEntity bedBlockEntity2) {
      if (bedBlockEntity2 == null) {
         return false;
      }

      BedRule bedRule;
      if (!(bedRule = Globals.mc.level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, bedBlockEntity2.getBlockPos())).explodes()
         && bedRule.canSleep().test(Globals.mc.level)) {
         BlockPos pos = bedBlockEntity2.getBlockPos();
         BlockState state;
         Direction dir = (state = Globals.mc.level.getBlockState(pos)).getValue(HorizontalDirectionalBlock.FACING);
         if (bedBlockEntity2.isRemoved()) {
            return false;
         } else if (!this.isBedPartInReach(pos, dir) || RotationHelper.eyeDistanceTo(pos) > this.range.getValue()) {
            return false;
         } else if (this.isBedObstructed(state, pos, dir)) {
            return false;
         } else if (!Globals.mc.player.isCreative()) {
            Vec3 vec = Vec3.atBottomCenterOf(pos);
            return Globals.mc
               .level
               .getEntitiesOfClass(Monster.class, new AABB(vec.x() - 8.0, vec.y() - 5.0, vec.z() - 8.0, vec.x() + 8.0, vec.y() + 5.0, vec.z() + 8.0))
               .isEmpty();
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private boolean isValidMount(Entity entity2) {
      if (!((IMixinEntity)entity2).invokeCanAddPassenger(Globals.mc.player)) {
         return false;
      }

      if (entity2 instanceof AbstractHorse abstractHorse) {
         if ((Boolean)this.tamed.getValue() && !abstractHorse.isTamed()) {
            return false;
         } else if (abstractHorse.isBaby()) {
            return false;
         } else if (entity2 instanceof Donkey || entity2 instanceof Mule) {
            return (Boolean)this.donkeys.getValue();
         } else if (entity2 instanceof Llama) {
            return (Boolean)this.llamas.getValue();
         } else {
            return entity2 instanceof Camel ? (Boolean)this.camels.getValue() : (Boolean)this.horses.getValue();
         }
      } else {
         if (entity2 instanceof Boat) {
            return (Boolean)this.boats.getValue();
         }

         if (entity2 instanceof Minecart) {
            Minecart minecart;
            if ((minecart = (Minecart)entity2).isRideable() && (Boolean)this.minecarts.getValue()) {
               return true;
            } else {
               return false;
            }
         } else {
            Pig pig;
            return entity2 instanceof Pig && (pig = (Pig)entity2).isSaddled() ? (Boolean)this.pigs.getValue() : false;
         }
      }
   }

   public AutoMount() {
      super("AutoMount", "Automatically mount entities", ModuleCategory.MISC);
      this.targets.addSubSettings(this.horses, this.donkeys, this.llamas, this.boats, this.minecarts, this.pigs, this.beds);
      this.registerSettings(this.targets, this.range, this.delay, this.tamed, this.rotate);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (!Globals.mc.player.isPassenger() && !Globals.mc.player.isShiftKeyDown() && !Globals.mc.player.isSleeping()) {
         if (this.timer.ticksPassed(this.delay.getValue())) {
            if (!this.tryMountEntity()) {
               this.tryUseBed();
            }
         }
      } else {
         this.timer.reset();
         this.entity = null;
         this.bedBlockEntity = null;
      }
   }

   private boolean tryMountEntity() {
      if (this.entity != null && (this.entity.isRemoved() || !this.entity.isAlive() || RaycastHelper.getDistanceToEntity(this.entity) > this.range.getValue())) {
         this.entity = null;
      }

      if (this.entity == null) {
         Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player).iterator();

         AutoMount autoMount;
         while (true) {
            if (!it.hasNext()) {
               autoMount = this;
               break;
            }

            Entity entity2;
            if (RaycastHelper.getDistanceToEntity(entity2 = (Entity)it.next()) > this.range.getValue()) {
               autoMount = this;
               break;
            }

            if (this.isValidMount(entity2)) {
               autoMount = this;
               this.entity = entity2;
               break;
            }
         }

         if (autoMount.entity == null) {
            return false;
         }
      }

      if ((Boolean)this.rotate.getValue()) {
         RusherHackAPI.getRotationManager().updateRotation(this.entity);
         if (!RusherHackAPI.getRotationManager().isLookingAt(this.entity)) {
            return true;
         }
      }

      InteractionHelper.interactEntity(this.entity, InteractionHand.MAIN_HAND);
      this.timer.reset();
      this.entity = null;
      return true;
   }

   private boolean isNotSuffocating(BlockState state, BlockPos pos) {
      if (!state.isSuffocating(Globals.mc.level, pos)) {
         return true;
      } else {
         return false;
      }
   }
}
