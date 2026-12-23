package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.render.HoleESP;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.TargetUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class HoleFiller extends ToggleableModule {
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final EnumSetting<HoleFillerMode> mode = new EnumSetting<>("Mode", HoleFillerMode.ACTIVE);
   private BlockHitResult blockHitResult;
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swaps to obsidian", true);
   private final BooleanSetting whileIdle = new BooleanSetting("WhileIdle", "Only fill holes while you aren't moving", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   private final ColorSetting colorSetting;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F);
   private final BooleanSetting doubles = new BooleanSetting("Doubles", "Fill double holes", false);
   private final NumberSetting<Float> wallRange = new NumberSetting<>("WallRange", 3.0F, 1.0F, 6.0F);
   private final NumberSetting<Float> safeRange = new NumberSetting<>("SafeRange", "Minimum distance to target holes", 1.0F, 0.0F, 3.0F);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final Timer timer = new Timer();
   private List<BlockPos> blockPosList;
   private final BooleanSetting silent = new BooleanSetting("Silent", "Swap server side only", true);
   private BlockPos blockPos;
   private final NumberSetting<Float> distance = new NumberSetting<>("Distance", 5.0F, 1.0F, 6.0F);
   private final BooleanSetting smart = new BooleanSetting("Smart", "Only fill holes near players", false);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final EnumSetting<HoleFillerG> timing = new EnumSetting<>("Timing", "Rotation timing method used for placements", HoleFillerG.VANILLA);
   private int previousSlot;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);

   @Subscribe
   public void onUpdate(EventUpdate event) {
      int n;
      if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36) {
         if (this.mode.getValue() == HoleFillerMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You have no obsidian in your hotbar!");
            this.toggle();
         }
      } else if (!(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
         if (this.mode.getValue() == HoleFillerMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You are not holding obsidian!");
            this.toggle();
         }
      } else {
         this.blockPosList = this.findHoles();
         this.blockHitResult = null;
         if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive() && !AutoEat.INSTANCE.isEating()) {
            if (!(Boolean)this.whileIdle.getValue() || !PlayerUtils.getInput().hasHorizontalInput()) {
               Iterator it = this.blockPosList.iterator();

               HoleFiller holeFiller;
               while (true) {
                  if (it.hasNext()) {
                     BlockPos pos;
                     this.blockHitResult = InteractionHelper.getPlaceBlockHit(
                        pos = (BlockPos)it.next(), (Boolean)this.strictDir.getValue(), this.range.getValue().floatValue(), this.wallRange.getValue().floatValue()
                     );
                     if (this.blockHitResult == null) {
                        continue;
                     }

                     holeFiller = this;
                     this.blockPos = pos;
                     break;
                  }

                  holeFiller = this;
                  break;
               }

               if (holeFiller.blockHitResult == null) {
                  if ((Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
                     InventoryUtils.setHotbarSlot(this.previousSlot);
                     this.previousSlot = -1;
                  }

                  if (this.mode.getValue() == HoleFillerMode.MACRO) {
                     this.toggle();
                  }

                  this.blockPos = null;
               } else {
                  if ((Boolean)this.rotate.getValue()) {
                     RusherHackAPI.getRotationManager().updateRotation(this.blockHitResult, this.speed.getValue());
                  }

                  if (this.timing.getValue() == HoleFillerG.VANILLA) {
                     this.placeBlock(this.blockHitResult, n);
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         Iterator it = this.blockPosList.iterator();

         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            boolean flag = pos.equals(this.blockPos);
            renderer.drawBox(pos, flag, true, this.colorSetting.getValueRGB());
         }

         renderer.end();
      }
   }

   public HoleFiller() {
      super("HoleFiller", "Automatically places blocks in holes", ModuleCategory.COMBAT);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.blockPosList = new ArrayList<>();
      this.previousSlot = -1;
      this.smart.addSubSettings(new Setting[]{this.distance});
      this.rotate.addSubSettings(this.speed, this.timing);
      this.swap.addSubSettings(this.silent, this.returnSetting);
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.registerSettings(this.mode, this.smart, this.whileIdle, this.doubles, this.safeRange, this.range, this.delay, this.wallRange, this.strictDir, this.rotate, this.swap, this.render);
   }

   @Override
   public void onEnable() {
      this.blockPosList.clear();
      this.blockPos = null;
      this.previousSlot = -1;
   }

   private void placeBlock(BlockHitResult hit, int n) {
      if (this.timer.ticksPassed(this.delay.getValue())) {
         BlockHitResult hit2;
         if ((hit2 = RusherHackAPI.getRotationManager().getLookRaycast(hit.getBlockPos())).getType() == Type.MISS) {
            if ((Boolean)this.rotate.getValue()) {
               return;
            }
         } else if (hit.getDirection() == hit2.getDirection()) {
            hit = hit2;
         }

         InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if (this.previousSlot == -1 || (Boolean)this.silent.getValue()) {
            this.previousSlot = InventoryUtils.getSelectedHotbarSlot();
         }

         if (hand == InteractionHand.MAIN_HAND) {
            InventoryUtils.setHotbarSlot(n - 36);
         }

         InteractionHelper.placeBlock(hit, hand, true);
         this.timer.reset();
         if ((Boolean)this.silent.getValue()) {
            InventoryUtils.setHotbarSlot(this.previousSlot);
            this.previousSlot = -1;
         }
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.timing.getValue() == HoleFillerG.SEQUENTIAL && this.blockHitResult != null) {
         int n;
         if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36
            || !(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
            return;
         }

         this.placeBlock(this.blockHitResult, n);
      }
   }

   private List<BlockPos> findHoles() {
      ArrayList list = new ArrayList();
      if ((Boolean)this.smart.getValue()) {
         Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player).iterator();

         label31:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Entity entity;
               Player player;
               if (!((entity = (Entity)it.next()) instanceof Player) || (player = (Player)entity).equals(Globals.mc.player)) {
                  continue label31;
               }

               if (!RusherHackAPI.getRelationManager().isFriend(player.getName().getString())) {
                  if (Globals.mc.player.distanceTo(player) < this.distance.getValue()) {
                     this.collectHolesAround(player, list);
                  }
                  continue label31;
               }
            }

            return list;
         }
      } else {
         this.collectHolesAround(Globals.mc.player, list);
         return list;
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && (Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
         InventoryUtils.setHotbarSlot(this.previousSlot);
      }
   }

   public void collectHolesAround(Player player, List<BlockPos> list) {
      Iterator it = WorldUtils.getSphere(player.blockPosition(), this.range.getValue()).iterator();

      label31:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            BlockPos pos;
            if (!TargetUtils.isUnobstructed(pos = (BlockPos)it.next())) {
               it2 = it;
            } else {
               if (!(RotationHelper.distanceToPlayer(pos) < this.safeRange.getValue())) {
                  if (HoleESP.isSingleHole(pos) || (Boolean)this.doubles.getValue() && HoleESP.isDoubleHole(pos)) {
                     list.add(pos);
                  }
                  continue label31;
               }

               it2 = it;
            }
         }

         return;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }
}
