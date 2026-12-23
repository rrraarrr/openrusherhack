package org.rusherhack.client.impl.module.world;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventMove$Mount;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.impl.events.game.EventBlockCollisionShape;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class Avoid extends ToggleableModule {
   private final BooleanSetting portal = new BooleanSetting("Portal", false);
   private final BooleanSetting fire = new BooleanSetting("Fire", true);
   private final EnumSetting<AvoidEndermen> endermen = new EnumSetting<>("Endermen", "Avoid looking into the eyes of endermen", AvoidEndermen.OFF);
   public boolean stoppedForUnloaded;
   private final BooleanSetting web = new BooleanSetting("Web", true);
   public static Avoid INSTANCE;
   private final BooleanSetting cactus = new BooleanSetting("Cactus", true);
   private final BooleanSetting unloaded = new BooleanSetting("Unloaded", true);

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      switch ((AvoidEndermen)this.endermen.getValue()) {
         case AVOID:
            Iterator it = Globals.mc.level.entitiesForRendering().iterator();

            while (it.hasNext()) {
               Entity entity;
               if ((entity = (Entity)it.next()) instanceof EnderMan && this.isLookingAtEnderman(Globals.mc.player, (EnderMan)entity)) {
                  event.setPitch(90.0F);
                  return;
               }
            }
            break;
         case AGGRAVATE:
            EnderMan enderMan = null;
            double d = 200.0;

            for (Entity entity2 : Globals.mc.level.entitiesForRendering()) {
               double d2;
               if (Globals.mc.player.hasLineOfSight(entity2)
                  && entity2 instanceof EnderMan
                  && !((EnderMan)entity2).isAggressive()
                  && (d2 = Globals.mc.player.distanceTo(entity2)) < d) {
                  enderMan = (EnderMan)entity2;
                  d = d2;
               }
            }

            if (enderMan != null) {
               float[] floats;
               float[] floats2 = floats = RotationUtils.getRotations(enderMan.getEyePosition());
               event.setYaw(floats[0]);
               event.setPitch(floats2[1]);
               return;
            }
      }
   }

   @Subscribe
   private void onBlockCollisionShape(EventBlockCollisionShape event) {
      Globals.mc.player.getBoundingBox();
      Block block = event.getBlockState().getBlock();
      if ((Boolean)this.portal.getValue() && (block instanceof NetherPortalBlock || block instanceof EndPortalBlock)) {
         event.setVoxelShape(Shapes.block());
      }

      if (Globals.mc.player.onGround() || !(Globals.mc.player.getDeltaMovement().y < 0.0)) {
         if ((Boolean)this.fire.getValue() && block instanceof BaseFireBlock) {
            event.setVoxelShape(Shapes.block());
         } else if ((Boolean)this.cactus.getValue() && block.equals(Blocks.CACTUS)) {
            event.setVoxelShape(Shapes.block());
         } else {
            if ((Boolean)this.web.getValue() && block.equals(Blocks.COBWEB)) {
               event.setVoxelShape(Shapes.block());
            }
         }
      }
   }

   private boolean isLookingAtEnderman(Player player, EnderMan enderMan) {
      if (Globals.mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem().equals(Blocks.CARVED_PUMPKIN.asItem())) {
         return false;
      } else {
         Vec3 vec = player.getLookAngle().normalize();
         Vec3 vec2 = new Vec3(
            enderMan.getX() - player.getX(), enderMan.getBoundingBox().minY + enderMan.getEyeHeight() - (player.getY() + player.getEyeHeight()), enderMan.getZ() - player.getZ()
         );
         double d = vec2.length();
         Vec3 vec3 = vec2.normalize();
         if (vec.dot(vec3) > 1.0 - 0.025 / d && player.hasLineOfSight(enderMan)) {
            return true;
         } else {
            return false;
         }
      }
   }

   @Subscribe(priority = -999)
   private void onMove(EventMove event) {
      this.stoppedForUnloaded = false;
      if ((Boolean)this.unloaded.getValue()) {
         BlockPos pos = BlockPos.containing(Globals.mc.player.position().add(event.getMotion()));
         if (Globals.mc.level.getChunkAt(pos).isEmpty()) {
            Globals.mc.player.setDeltaMovement(Vec3.ZERO);
            event.setMotion(Vec3.ZERO);
            this.stoppedForUnloaded = true;
         }
      }
   }

   public Avoid() {
      super("Avoid", "Avoid dangerous stuff", ModuleCategory.WORLD);
      int n = 6;
      this.stoppedForUnloaded = false;
      INSTANCE = this;
      Setting[] settings = new Setting[n];
      settings[0] = this.fire;
      settings[1] = this.cactus;
      settings[2] = this.web;
      settings[3] = this.portal;
      settings[4] = this.endermen;
      settings[5] = this.unloaded;
      this.registerSettings(settings);
   }

   @Subscribe(priority = -900)
   private void onMoveMount(EventMove$Mount mount) {
      if ((Boolean)this.unloaded.getValue()) {
         Entity entity;
         if ((entity = mount.getEntity()) != null) {
            BlockPos pos = BlockPos.containing(entity.position().add(mount.getMotion()));
            if (Globals.mc.level.getChunkAt(pos).isEmpty()) {
               entity.setDeltaMovement(Vec3.ZERO);
               mount.setMotion(Vec3.ZERO);
               this.stoppedForUnloaded = true;
            }
         }
      }
   }
}
