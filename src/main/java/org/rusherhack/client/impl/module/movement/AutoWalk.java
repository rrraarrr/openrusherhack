package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.baritone.BaritoneController;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.module.player.AutoEat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoWalk extends ToggleableModule {
   private final NumberSetting<Float> delay = new NumberSetting<>("Delay", 2.0F, 0.0F, 5.0F);
   private final BooleanSetting pauseOnLag = new BooleanSetting("PauseOnLag", false);
   private final BooleanSetting pauseWhileEating = new BooleanSetting("PauseWhileEating", true);
   private final EnumSetting<AutoWalkMode> mode = new EnumSetting<>("Mode", AutoWalkMode.NORMAL);
   private final BooleanSetting onlyElytra = new BooleanSetting("OnlyElytra", false);
   public static AutoWalk INSTANCE;
   private final BooleanSetting booleanSetting;

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if (this.shouldWalk() && this.mode.getValue().equals(AutoWalkMode.NORMAL)) {
         PlayerInput$Builder text = event.getInput();
         text.forward(true);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.mode.getValue().equals(AutoWalkMode.BARITONE)) {
         if (this.shouldWalk()) {
            if (Globals.mc.player.tickCount % 20 == 0) {
               Vec3 vec = RotationHelper.getDirectionalVec(Math.round(Globals.mc.player.getYRot() / 45.0F) * 45, 10.0F);
               Vec3 vec2 = Globals.mc.player.position().add(0.0, 0.2, 0.0);
               BlockPos pos = new BlockPos(Mth.floor(vec2.x), Mth.floor(vec2.y), Mth.floor(vec2.z)).offset((int)vec.x, 0, (int)vec.z);
               BaritonePathHelper.baritoneController.pathTo(pos);
            }
         }
      }
   }

   public AutoWalk() {
      super("AutoWalk", "Automatically walks", ModuleCategory.MOVEMENT);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      INSTANCE = this;
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.mode});
      }

      this.pauseOnLag.addSubSettings(new Setting[]{this.delay});
      this.registerSettings(this.onlyElytra, this.pauseWhileEating, this.pauseOnLag, this.booleanSetting);
   }

   public boolean shouldWalk() {
      if (!this.isToggled()) {
         return false;
      }

      if (Globals.mc.player != null && !this.isServerLagging()) {
         if (this.mode.getValue().equals(AutoWalkMode.NORMAL) && BaritonePathHelper.baritoneController.isPathing()) {
            if ((Boolean)this.booleanSetting.getValue()) {
               ChatUtils.print("baritone active " + BaritoneController.getStatusInfo());
            }

            return false;
         } else {
            ItemStack stack = Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST);
            if ((Boolean)this.onlyElytra.getValue() && ItemUtils.isGlideable(stack)) {
               return false;
            }

            if ((Boolean)this.pauseWhileEating.getValue() && AutoEat.INSTANCE.isEating()) {
               return false;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean isServerLagging() {
      if ((Boolean)this.pauseOnLag.getValue() && (float)(System.currentTimeMillis() - ServerState.serverState.getLastUpdate()) > this.delay.getValue() * 1000.0F) {
         return true;
      } else {
         return false;
      }
   }
}
