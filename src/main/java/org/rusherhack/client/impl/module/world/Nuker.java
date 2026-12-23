package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.util.BlockListEntry;
import org.rusherhack.client.impl.module.movement.Speed;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class Nuker extends ToggleableModule {
   private final Timer timer = new Timer();
   private final ColorSetting color = new ColorSetting("Color", ColorUtils.transparency(Color.RED, 35));
   private final BooleanSetting flatten = new BooleanSetting("Flatten", false);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final ListSetting<Block> whitelist = new BlockListSetting("Whitelist", "Configure Nuker Whitelist").setVisibility(() -> this.targeting.getValue().equals(NukerTargeting.WHITELIST));
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final EnumSetting<NukerBreakSetting> breakSetting = new EnumSetting<>("Break", NukerBreakSetting.NORMAL).setVisibility(() -> this.clickType.getValue().equals(NukerClickType.LEFT));
   private BlockPos blockPos;
   private final BooleanSetting strict = new BooleanSetting("Strict", true);
   private final EnumSetting<NukerPriority> priority = new EnumSetting<>("Priority", NukerPriority.CLOSEST);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F);
   private final List<BlockPos> blockPosList;
   private Block selectedBlock;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final EnumSetting<NukerTargeting> targeting = new EnumSetting<>("Targeting", NukerTargeting.SELECTIVE);
   private final EnumSetting<NukerMode> mode = new EnumSetting<>("Mode", NukerMode.SURVIVAL);
   private final EnumSetting<NukerClickType> clickType = new EnumSetting<>("ClickType", NukerClickType.LEFT);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.blockPosList.clear();
      this.blockPosList.addAll(this.findTargetBlocks());
      switch ((NukerMode)this.mode.getValue()) {
         case SURVIVAL:
            if (this.timer.ticksPassed(this.delay.getValue())) {
               this.blockPos = this.selectBestBlock();
               this.timer.reset();
            }

            if (this.blockPos == null || Globals.mc.level.isEmptyBlock(this.blockPos)) {
               Globals.mc.gameMode.stopDestroyBlock();
               return;
            }

            if ((Boolean)this.rotate.getValue()) {
               IRotationManager rotationManager;
               (rotationManager = RusherHackAPI.getRotationManager()).updateRotation(this.blockPos, this.speed.getValue());
               BlockHitResult hit;
               if ((hit = rotationManager.getLookRaycast(this.blockPos)).getType() == Type.MISS) {
                  return;
               }

               this.interactBlock(hit);
               return;
            }

            this.interactBlock(new BlockHitResult(Vec3.atCenterOf(this.blockPos), Direction.UP, this.blockPos, false));
            break;
         case CREATIVE:
            Iterator it = this.blockPosList.iterator();

            while (it.hasNext()) {
               BlockPos pos = (BlockPos)it.next();
               this.interactBlock(new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            }
      }
   }

   public Nuker() {
      super("Nuker", "Destroy blocks around you", ModuleCategory.WORLD);
      this.blockPosList = new ArrayList<>();
      this.blockPos = null;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", () -> {
         boolean flag = this.isToggled() && !this.blockPosList.isEmpty();

         return flag;
      });
      this.rotate.addSubSettings(new Setting[]{this.speed});
      this.render.addSubSettings(new Setting[]{this.color});
      this.registerSettings(this.mode, this.targeting, this.whitelist, this.clickType, this.breakSetting, this.priority, this.range, this.delay, this.strict, this.flatten, this.rotate, this.render);
      BlockListConfig blockListConfig;
      if ((blockListConfig = new BlockListConfig("nuker", "whitelist")).getFile().exists()) {
         blockListConfig.read(blockListConfig);
         Iterator it = blockListConfig.getItems().iterator();

         while (it.hasNext()) {
            BlockListEntry blockListEntry = (BlockListEntry)it.next();
            this.whitelist.add(blockListEntry.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.whitelist);
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && !this.blockPosList.isEmpty()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         Iterator it = this.blockPosList.iterator();

         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            boolean flag = pos.equals(this.blockPos);
            renderer.drawBox(pos, flag, true, this.color.getValueRGB());
         }

         renderer.end();
      }
   }

   @Override
   public void onEnable() {
      this.blockPos = null;
      this.selectedBlock = null;
   }

   private List<BlockPos> findTargetBlocks() {
      return WorldUtils.getSphere(Globals.mc.player.blockPosition(), this.range.getValue(), a -> {
         BlockState state;
         BlockState state2 = state = Globals.mc.level.getBlockState(a);
         Block block = state2.getBlock();
         if (state2.isAir() || block instanceof LiquidBlock || state.getShape(Globals.mc.level, a).isEmpty()) {
            return false;
         }

         if ((Boolean)this.strict.getValue() && RaycastHelper.isBlockObstructed(a)) {
            return false;
         }

         if (this.targeting.getValue().equals(NukerTargeting.SELECTIVE) && !block.equals(this.selectedBlock)) {
            return false;
         }

         if (this.targeting.getValue().equals(NukerTargeting.WHITELIST) && !this.whitelist.contains(block)) {
            return false;
         }

         if (Globals.mc.gameMode.getPlayerMode() == GameType.SURVIVAL && state.getDestroySpeed(Globals.mc.level, a) < 0.0F) {
            return false;
         }

         if ((Boolean)this.flatten.getValue() && a.getY() < Globals.mc.player.getY()) {
            return false;
         }

         return true;
      });
   }

   private BlockPos selectBestBlock() {
      BlockPos pos = null;
      float f = 999.0F;
      Iterator it = this.blockPosList.iterator();

      label44:
      while (true) {
         Iterator it2 = it;

         Block block;
         BlockPos pos2;
         while (true) {
            if (!it2.hasNext()) {
               return pos;
            }

            pos2 = (BlockPos)it.next();
            block = Globals.mc.level.getBlockState(pos2).getBlock();
            if (pos == null) {
               pos = pos2;
               it2 = it;
            } else {
               if (!FastBreak.INSTANCE.isToggled()) {
                  break;
               }

               if (FastBreak.INSTANCE.isQueued(pos2)) {
                  continue label44;
               }

               if (!FastBreak.INSTANCE.isMiningPos(pos2)) {
                  break;
               }

               it2 = it;
            }
         }

         switch ((NukerPriority)this.priority.getValue()) {
            case CLOSEST:
               if (pos2.equals(this.blockPos)) {
                  pos = pos2;
               } else if (RotationHelper.distanceToPlayer(pos2) < RotationHelper.distanceToPlayer(pos)) {
                  pos = pos2;
               }
               break;
            case HIGHEST:
               if (pos2.getY() > pos.getY()) {
                  pos = pos2;
               }
               break;
            case FASTEST:
               float f2;
               if ((f2 = block.defaultBlockState().getDestroySpeed(Globals.mc.level, pos2)) < f) {
                  pos = pos2;
                  f = f2;
               }
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.selectedBlock = null;
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      if (key.getButton() == 0) {
         int action = key.getAction();
         if (action == 1 && this.targeting.getValue() == NukerTargeting.SELECTIVE) {
            HitResult hit = Globals.mc.hitResult;
            BlockHitResult hit2;
            if (Globals.mc.hitResult instanceof BlockHitResult && (hit2 = (BlockHitResult)hit).getType() == Type.BLOCK) {
               this.selectedBlock = Globals.mc.level.getBlockState(hit2.getBlockPos()).getBlock();
               this.sendNotification(NotificationType.INFO, "Set Nuker selective block to " + this.selectedBlock.getName().getString(), this.hashCode());
            }

            return;
         }
      }
   }

   private void interactBlock(BlockHitResult hit) {
      label13:
      switch ((NukerClickType)this.clickType.getValue()) {
         case LEFT:
            BlockPos pos = hit.getBlockPos();
            Direction dir = hit.getDirection();
            switch ((NukerBreakSetting)this.breakSetting.getValue()) {
               case NORMAL:
                  Globals.mc.gameMode.continueDestroyBlock(pos, dir);
                  break label13;
               case PACKET:
                  BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
                  int n = blockStatePredictionHandler.startPredicting().currentSequence();
                  blockStatePredictionHandler.close();
                  Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, pos, dir, n));
                  Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, pos, dir, n));
                  this.blockPos = null;
               default:
                  break label13;
            }
         case RIGHT:
            Globals.mc.gameMode.useItemOn(Globals.mc.player, InteractionHand.MAIN_HAND, hit);
            this.blockPos = null;
      }

      Globals.mc.player.swing(InteractionHand.MAIN_HAND);
   }
}
