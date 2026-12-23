package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.render.HoleESP;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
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

public final class AutoWeb extends ToggleableModule {
   private final NumberSetting<Integer> height;
   private final EnumSetting<AutoWebTiming> timing = new EnumSetting<>("Timing", "Rotation timing method used for placements", AutoWebTiming.VANILLA);
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swaps to obsidian", true);
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", false);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting ignoreOwnHole = new BooleanSetting("IgnoreOwnHole", true).setVisibility(() -> this.target.getValue() == AutoWebTarget.HOLES);
   private int previousSlot;
   private final BooleanSetting silent = new BooleanSetting("Silent", "Swap server side only", true);
   private BlockHitResult blockHitResult;
   private final EnumSetting<AutoWebMode> mode = new EnumSetting<>("Mode", AutoWebMode.ACTIVE);
   private final ColorSetting colorSetting;
   private final NumberSetting<Float> webDistance = new NumberSetting<>("WebDistance", 2.5F, 1.0F, 6.0F).setVisibility(() -> this.target.getValue() == AutoWebTarget.HOLES);
   private BlockPos blockPos;
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private List<BlockPos> blockPosList;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   private final EnumSetting<AutoWebTarget> target = new EnumSetting<>("Target", AutoWebTarget.HOLES);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final Timer timer = new Timer();

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   private void placeWeb(BlockHitResult hit, int n) {
      if (RusherHackAPI.getRotationManager().isLookingAt(hit) && this.timer.ticksPassed(this.delay.getValue())) {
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

   @Nullable
   private Player findTarget() {
      if (this.target.getValue() == AutoWebTarget.SELF) {
         return Globals.mc.player;
      }

      Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player).iterator();

      while (it.hasNext()) {
         Entity entity;
         Player player;
         if ((entity = (Entity)it.next()) instanceof Player
            && !(player = (Player)entity).equals(Globals.mc.player)
            && !RusherHackAPI.getRelationManager().isFriend(player.getName().getString())) {
            return player;
         }
      }

      return null;
   }

   private List<BlockPos> findPositions() {
      Player player = this.findTarget();
      BlockPos pos = null;
      if (player != null) {
         switch ((AutoWebTarget)this.target.getValue()) {
            case PLAYERS:
            case SELF:
               pos = player.blockPosition();
               break;
            case HOLES:
               double d = this.range.getValue().floatValue();
               BlockPos pos2 = null;
               Iterator it = WorldUtils.getSphere(player.blockPosition(), this.webDistance.getValue()).iterator();

               label45:
               while (true) {
                  for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                     BlockPos pos3;
                     if (!HoleESP.isSingleHole(pos3 = (BlockPos)it.next())) {
                        continue label45;
                     }

                     if (!(Boolean)this.ignoreOwnHole.getValue() || !(RotationHelper.distanceToPlayer(pos3) <= 1.0F)) {
                        double d2;
                        if ((d2 = player.position().distanceTo(Vec3.atCenterOf(pos3))) <= d) {
                           d = d2;
                           pos2 = pos3;
                        }
                        continue label45;
                     }
                  }

                  pos = pos2;
                  break;
               }
         }
      }

      ArrayList list = new ArrayList();
      if (pos == null) {
         return list;
      }

      list.add(pos);
      int value = this.height.getValue();
      if (value > 1 && this.target.getValue() != AutoWebTarget.HOLES) {
         list.add(pos.above());
         if (this.height.getValue() > 2) {
            list.add(pos.above(2));
         }
      }

      list.sort(Comparator.comparingDouble(p -> RotationHelper.eyeDistanceTo((BlockPos)p)));
      return list;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      int n;
      if ((n = InventoryUtils.findItem(Items.COBWEB, true, true)) < 36) {
         if (this.mode.getValue() == AutoWebMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You have no webs in your hotbar!");
            this.toggle();
         }
      } else if (!(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
         if (this.mode.getValue() == AutoWebMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You are not holding a web!");
            this.toggle();
         }
      } else {
         this.blockPosList = this.findPositions();
         this.blockHitResult = null;
         if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive() && !AutoEat.INSTANCE.isEating()) {
            Iterator it = this.blockPosList.iterator();

            AutoWeb autoWeb;
            while (true) {
               if (it.hasNext()) {
                  BlockPos pos;
                  this.blockHitResult = InteractionHelper.getPlaceBlockHit(
                     pos = (BlockPos)it.next(),
                     Shapes.empty(),
                     (Boolean)this.strictDir.getValue(),
                     (Boolean)this.raytrace.getValue(),
                     this.range.getValue().floatValue()
                  );
                  if (this.blockHitResult == null) {
                     continue;
                  }

                  autoWeb = this;
                  this.blockPos = pos;
                  break;
               }

               autoWeb = this;
               break;
            }

            if (autoWeb.blockHitResult == null) {
               if ((Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
                  InventoryUtils.setHotbarSlot(this.previousSlot);
                  this.previousSlot = -1;
               }

               if (this.mode.getValue() == AutoWebMode.MACRO) {
                  this.toggle();
               }

               this.blockPos = null;
            } else {
               if ((Boolean)this.rotate.getValue()) {
                  RusherHackAPI.getRotationManager().updateRotation(this.blockHitResult, this.speed.getValue());
               }

               if (this.timing.getValue() == AutoWebTiming.VANILLA) {
                  this.placeWeb(this.blockHitResult, n);
               }
            }
         } else {
            this.blockPos = null;
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && this.blockPos != null) {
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

   public AutoWeb() {
      super("AutoWeb", "Automatically places web", ModuleCategory.COMBAT);
      Integer n = 1;
      this.height = new NumberSetting<>("Height", n, 1, 3).setVisibility(() -> {
         if (this.target.getValue() != AutoWebTarget.HOLES) {
            return true;
         } else {
            return false;
         }
      });
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.blockPosList = new ArrayList<>();
      this.previousSlot = -1;
      this.swap.addSubSettings(this.silent, this.returnSetting);
      this.rotate.addSubSettings(this.speed, this.timing);
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.registerSettings(this.mode, this.target, this.webDistance, this.ignoreOwnHole, this.height, this.range, this.delay, this.strictDir, this.raytrace, this.rotate, this.swap, this.render);
   }

   @Subscribe(stage = Stage.POST)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.timing.getValue() == AutoWebTiming.SEQUENTIAL && this.blockHitResult != null) {
         int n;
         if ((n = InventoryUtils.findItem(Items.COBWEB, true, true)) < 36
            || !(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
            return;
         }

         this.placeWeb(this.blockHitResult, n);
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && (Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
         InventoryUtils.setHotbarSlot(this.previousSlot);
      }
   }

   @Override
   public void onEnable() {
      this.blockPosList.clear();
      this.blockPos = null;
      this.previousSlot = -1;
   }
}
