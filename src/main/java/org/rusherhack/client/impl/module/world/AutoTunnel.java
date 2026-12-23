package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.util.AutoTunnelHelper;
import org.rusherhack.client.impl.module.combat.AutoTotem;
import org.rusherhack.client.impl.module.movement.AutoWalk;
import org.rusherhack.client.impl.module.player.AutoEat;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoTunnel extends ToggleableModule {
   private final Timer timer = new Timer();
   private BlockPos blockPos;
   private final NumberSetting<Integer> angles = new NumberSetting<>("Angles", 4, 4, 24);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 4.5F, 1.0F, 4.5F);
   private List<BlockPos> blockPosList;
   private final BooleanSetting whileMoving = new BooleanSetting("WhileMoving", true);
   private final NumberSetting<Integer> width;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final NumberSetting<Integer> height;
   private EnumSetting<AutoTunnelC> mode = new EnumSetting<>("Mode", AutoTunnelC.NORMAL);
   private BlockPos blockPos2;
   private final BooleanSetting autoWalk = new BooleanSetting("AutoWalk", false);
   private final Timer timer2 = new Timer();
   private BlockPos blockPos3;

   private List<BlockPos> findBlocksToMine() {
      ArrayList list = new ArrayList();
      int n = 360 / this.angles.getValue();
      float f = Math.round(Globals.mc.player.getYRot() / n) * n;
      Vec3 vec = ((IMixinEntity)Globals.mc.player).invokeCalculateViewVector(0.0F, f).scale(this.range.getValue().floatValue());
      int[] ints = getWidthOffsets(this.width.getValue());
      BlockPos pos = Globals.mc.player.blockPosition();
      if (Math.abs(Globals.mc.player.getY() - Math.floor(Globals.mc.player.getY())) > 0.2) {
         pos = pos.above();
      }

      int n2;
      int n3 = n2 = -ints[0];

      while (true) {
         if (n3 > ints[1]) {
            return (List<BlockPos>)list.stream().distinct().collect(Collectors.toList());
         }

         for (int i = 0; i < this.height.getValue(); i++) {
            int n4;
            int n5 = n4 = -ints[0];

            while (true) {
               if (n5 > ints[1]) {
                  break;
               }

               for (float f2 = 1.0F; f2 <= this.range.getValue(); f2++) {
                  Vec3 vec2 = RotationHelper.getDirectionalVec(f, f2);
                  BlockPos pos2 = pos.offset((int)vec2.x + n2, (int)vec2.y + i, (int)vec2.z + n4);
                  if (this.canMineBlock(pos2)) {
                     list.add(pos2);
                  }
               }

               if (this.angles.getValue() > 4) {
                  Vec3 vec3;
                  Vec3 vec4 = (vec3 = Globals.mc.player.position().add(n2, i, n4)).add(vec);
                  BlockHitResult hit;
                  if ((hit = RaycastHelper.clip(new ClipContext(vec3, vec4, Block.OUTLINE, Fluid.NONE, Globals.mc.player))).getType() == Type.BLOCK
                     && this.canMineBlock(hit.getBlockPos())) {
                     list.add(hit.getBlockPos());
                  }
               }

               n5 = ++n4;
            }
         }

         n3 = ++n2;
      }
   }

   private boolean canMineBlock(BlockPos pos) {
      BlockState state;
      BlockState state2 = state = Globals.mc.level.getBlockState(pos);
      net.minecraft.world.level.block.Block block = state2.getBlock();
      if (!state2.isAir() && !(block instanceof LiquidBlock) && !state.getShape(Globals.mc.level, pos).isEmpty()) {
         if (state.getDestroySpeed(Globals.mc.level, pos) > -1.0F) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static int[] getWidthOffsets(int n) {
      int n2 = n / 2;
      boolean flag = n % 2 == 0;

      int[] ints = new int[2];
      byte b;
      if (flag) {
         b = 1;
      } else {
         b = 0;
      }

      ints[0] = n2 - b;
      ints[1] = n2;
      return ints;
   }

   public AutoTunnel() {
      super("AutoTunnel", "Automatically tunnels through blocks", ModuleCategory.WORLD);
      Integer n = 2;
      this.height = new NumberSetting<>("Height", n, 1, 5);
      Integer n2 = 1;
      this.width = new NumberSetting<>("Width", n2, 1, 5);
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.mode});
      }

      this.registerSettings(this.height, this.width, this.range, this.delay, this.whileMoving, this.rotate, this.render, this.autoWalk);
   }

   @Override
   public void onDisable() {
      if (this.mode.getValue().equals(AutoTunnelC.BARITONE)) {
         AutoTunnelHelper.clearGoal();
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && this.blockPosList != null && !this.blockPosList.isEmpty() && !this.mode.getValue().equals(AutoTunnelC.BARITONE)) {
         event.getMatrixStack().pushPose();
         event.getRenderer().begin(event.getMatrixStack());
         event.getRenderer().setLineWidth(2.0F);
         Iterator it = this.blockPosList.iterator();

         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            if (Globals.mc.level.isEmptyBlock(pos)) {
            } else {
               int n = ColorUtils.transparency(pos.equals(this.blockPos3) ? Color.RED : Color.CYAN, 50).getRGB();
               IRenderer3D renderer = event.getRenderer();
               renderer.drawBox(pos, true, true, n);
            }
         }

         event.getRenderer().end();
         event.getMatrixStack().popPose();
      }
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if ((Boolean)this.autoWalk.getValue() && !this.mode.getValue().equals(AutoTunnelC.BARITONE)) {
         PlayerInput$Builder text = event.getInput();
         text.forward(true);
      }
   }

   @Override
   public void onEnable() {
      if (this.mode.getValue().equals(AutoTunnelC.BARITONE)) {
         AutoTunnelHelper.resetState();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.mode.getValue().equals(AutoTunnelC.BARITONE)) {
         AutoTunnelHelper.startTunnel(this.height.getValue(), this.width.getValue());
      } else if (AutoEat.INSTANCE.isEating() || AutoTotem.INSTANCE.isActive()) {
         Globals.mc.gameMode.stopDestroyBlock();
         this.blockPos = this.blockPos2 = this.blockPos3 = null;
      } else if (!(Boolean)this.whileMoving.getValue() || PlayerUtils.getInput().hasHorizontalInput()) {
         this.blockPosList = this.findBlocksToMine();
         AutoTunnel autoTunnel;
         if (this.timer.ticksPassed(this.delay.getValue())) {
            this.blockPos = null;
            this.blockPosList.sort(Comparator.comparing(RaycastHelper::getDistanceToBlock));
            Iterator it = this.blockPosList.iterator();

            while (true) {
               if (!it.hasNext()) {
                  autoTunnel = this;
                  break;
               }

               BlockPos pos;
               if (!RaycastHelper.isBlockObstructed(pos = (BlockPos)it.next())) {
                  autoTunnel = this;
                  this.blockPos = pos;
                  break;
               }
            }

            autoTunnel.timer.reset();
            autoTunnel = this;
         } else {
            if (this.blockPos2 != null && this.blockPosList.contains(this.blockPos2)) {
               this.blockPos = this.blockPos2;
            }

            autoTunnel = this;
         }

         autoTunnel.blockPos3 = this.blockPos;
         if (this.blockPos == null || Globals.mc.level.isEmptyBlock(this.blockPos)) {
            Globals.mc.gameMode.stopDestroyBlock();
            this.blockPos = null;
         } else if (!FastBreak.INSTANCE.isMiningPos(this.blockPos)) {
            if ((Boolean)this.rotate.getValue()) {
               RusherHackAPI.getRotationManager().updateRotation(this.blockPos);
            }

            BlockHitResult hit;
            if ((hit = RusherHackAPI.getRotationManager().getLookRaycast(this.blockPos)).getType() == Type.MISS) {
               if ((Boolean)this.rotate.getValue()) {
                  return;
               }

               Direction dir = Globals.mc.player.getDirection().getOpposite();
               hit = new BlockHitResult(RaycastHelper.getFaceCenter(this.blockPos, dir), dir, this.blockPos, false);
            }

            Globals.mc.gameMode.continueDestroyBlock(this.blockPos, hit.getDirection());
            Globals.mc.player.swing(InteractionHand.MAIN_HAND);
            this.blockPos2 = this.blockPos;
            this.blockPos = null;
         }
      }
   }
}
