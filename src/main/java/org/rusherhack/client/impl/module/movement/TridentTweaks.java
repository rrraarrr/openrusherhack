package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.manager.ServerState;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMinecraft;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class TridentTweaks extends ToggleableModule {
   private final Timer timer = new Timer();
   private final NumberSetting<Integer> delay2;
   private final BooleanSetting inventory = new BooleanSetting("Inventory", true);
   public static TridentTweaks INSTANCE;
   public final BooleanSetting anywhere = new BooleanSetting("Anywhere", "Allows you to use tridents out of water", true);
   private final NumberSetting<Float> pitch = new NumberSetting<>("Pitch", 0.0F, -90.0F, 90.0F);
   private final BooleanSetting booleanSetting;
   public final BooleanSetting instant = new BooleanSetting("Instant", "Allows you to instantly use tridents", true);
   private final BooleanSetting pitchSpoof = new BooleanSetting("PitchSpoof", false);
   private final BooleanSetting autoBoost = new BooleanSetting("AutoBoost", "Automatically use trident boost while moving", false);
   private final BooleanSetting grimDisabler = new BooleanSetting("GrimDisabler", "Bypass grim movement checks when a trident is in your inventory", true);
   private final NumberSetting<Integer> delay;
   private final BooleanSetting spam = new BooleanSetting("Spam", "Automatically use a trident while right clicking", false);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.anywhere.getValue() || Globals.mc.player.isInWaterOrRain()) {
         if ((Boolean)this.spam.getValue()
            && Globals.mc.player.isUsingItem()
            && ItemUtils.isTrident(Globals.mc.player.getUseItem())
            && this.timer.ticksPassed(this.delay.getValue())) {
            Globals.mc.gameMode.releaseUsingItem(Globals.mc.player);
            ((IMixinMinecraft)Globals.mc).setRightClickDelay(0);
            this.timer.reset();
         }

         PlayerInput text = PlayerUtils.getInput();
         if ((!Globals.mc.player.isUsingItem() || ItemUtils.isTrident(Globals.mc.player.getUseItem()))
            && (!Globals.mc.player.onGround() || text.hasHorizontalInput() || !(Globals.mc.player.getDeltaMovement().y < 0.0))) {
            if (!BaritonePathHelper.baritoneController.isPathing()) {
               if ((Boolean)this.autoBoost.getValue() && text.forward() && this.timer.ticksPassed(this.delay2.getValue())) {
                  float f = Globals.mc.player.getXRot();
                  if ((Boolean)this.pitchSpoof.getValue()) {
                     Globals.mc.player.setXRot(this.pitch.getValue());
                  }

                  this.useRiptideTrident(true);
                  if ((Boolean)this.pitchSpoof.getValue()) {
                     Globals.mc.player.setXRot(f);
                  }

                  this.timer.reset();
               } else {
                  if ((Boolean)this.grimDisabler.getValue()) {
                     this.useRiptideTrident(false);
                  }
               }
            }
         }
      }
   }

   public TridentTweaks() {
      super("TridentTweaks", "Tweak the way that Tridents work", ModuleCategory.MOVEMENT);
      Integer n = 3;
      this.delay = new NumberSetting<>("Delay", n, 1, 20);
      Integer n2 = 3;
      this.delay2 = new NumberSetting<>("Delay", n2, 1, 20);
      BooleanSetting setting = new BooleanSetting("Test", true);
      this.booleanSetting = setting.setHidden(true);
      INSTANCE = this;
      this.spam.addSubSettings(new Setting[]{this.delay});
      this.autoBoost.addSubSettings(this.delay2, this.pitchSpoof);
      this.pitchSpoof.addSubSettings(new Setting[]{this.pitch});
      this.grimDisabler.addSubSettings(this.inventory, this.booleanSetting);
      this.registerSettings(this.anywhere, this.instant, this.spam, this.autoBoost, this.grimDisabler);
   }

   public void useRiptideTrident(boolean flag) {
      Predicate<ItemStack> predicate = a -> {
         if (ItemUtils.isTrident(a) && a.isEnchanted() && ItemEnchantHelper.hasRiptide(a)) {
            return true;
         } else {
            return false;
         }
      };
      int n;
      int n2;
      int n3;
      if ((n2 = InventoryUtils.findItem(predicate, true, true)) < 36) {
         if (!(Boolean)this.inventory.getValue() || n2 == -1) {
            return;
         }

         int n4;
         if ((n4 = InventoryUtils.findItemHotbar(Items.AIR)) == -1) {
            n4 = 8;
         }

         InventoryUtils.swapSlots(n2, n4);
         n3 = n = n4 + 36;
      } else {
         n3 = n = n2;
      }

      InteractionHand hand = n3 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      int n5 = InventoryUtils.getSelectedHotbarSlot();
      if (hand == InteractionHand.MAIN_HAND) {
         InventoryUtils.setHotbarSlot(n - 36);
         ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
      int n6 = blockStatePredictionHandler.startPredicting().currentSequence();
      blockStatePredictionHandler.close();
      Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, n6, ServerState.serverState.getPlayerYaw(), ServerState.serverState.getPlayerPitch()));
      Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
      if (flag) {
         Globals.mc.player.getItemInHand(hand).releaseUsing(Globals.mc.level, Globals.mc.player, 0);
      }

      if (n2 < 36) {
         InventoryUtils.swapSlots(n2, InventoryUtils.getSelectedHotbarSlot());
      }

      InventoryUtils.setHotbarSlot(n5);
      if ((Boolean)this.booleanSetting.getValue()) {
         ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
      }
   }
}
