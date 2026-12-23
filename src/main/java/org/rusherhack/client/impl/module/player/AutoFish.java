package org.rusherhack.client.impl.module.player;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinFishingHook;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoFish extends ToggleableModule {
   private final Timer timer = new Timer();
   private final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", true);
   private final EnumSetting<AutoFishMode> mode = new EnumSetting<>("Mode", AutoFishMode.NORMAL);
   private final BooleanSetting autoDisable = new BooleanSetting("AutoDisable", false);
   private final NumberSetting<Integer> castDelay = new NumberSetting<>("CastDelay", 20, 0, 30);

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (Globals.mc.player.fishing != null) {
         RusherHackAPI.schedule(() -> {
            FishingHook fishingHook = Globals.mc.player.fishing;
            Packet packet;
            if (this.mode.getValue() == AutoFishMode.SOUND && (packet = receive.getPacket()) instanceof ClientboundSoundPacket) {
               ClientboundSoundPacket packet2;
               if ((packet2 = (ClientboundSoundPacket)packet).getSound().value() != SoundEvents.FISHING_BOBBER_SPLASH) {
                  return;
               }

               double d = Math.abs(packet2.getX() - fishingHook.getX());
               double d2 = Math.abs(packet2.getY() - fishingHook.getY());
               double d3 = Math.abs(packet2.getZ() - fishingHook.getZ());
               if (d2 > 0.1 || d + d3 > 5.0) {
                  return;
               }
            } else {
               Packet packet3;
               if (this.mode.getValue() != AutoFishMode.PARTICLE || !((packet3 = receive.getPacket()) instanceof ClientboundLevelParticlesPacket)) {
                  return;
               }

               ClientboundLevelParticlesPacket packet4;
               if ((packet4 = (ClientboundLevelParticlesPacket)packet3).getParticle() != ParticleTypes.FISHING || packet4.getYDist() != 0.0) {
                  return;
               }

               double d4 = Math.abs(packet4.getX() - fishingHook.getX());
               double d5 = Math.abs(packet4.getY() - fishingHook.getY());
               double d6 = Math.abs(packet4.getZ() - fishingHook.getZ());
               if (d5 > 0.6 || d5 < 0.4 || d4 + d6 > 5.0) {
                  return;
               }
            }

            InteractionHand[] interactionHands;
            int n = (interactionHands = InteractionHand.values()).length;

            for (int i = 0; i < n; i++) {
               InteractionHand hand = interactionHands[i];
               if (Globals.mc.player.getItemInHand(hand).getItem() instanceof FishingRodItem) {
                  this.reelRod(hand);
                  return;
               }
            }
         });
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.castDelay.getValue());
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      int n;
      if ((n = this.findBestRodSlot()) >= 36 && ((Boolean)this.autoSwitch.getValue() || n == InventoryUtils.getSelectedHotbarSlot() + 36 || n == 45)) {
         InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if (Globals.mc.player.fishing != null && !Globals.mc.player.fishing.isRemoved()) {
            if (Globals.mc.player.fishing.getHookedIn() != null) {
               Globals.mc.gameMode.useItem(Globals.mc.player, hand);
               Globals.mc.player.swing(hand);
            } else if (this.mode.getValue() == AutoFishMode.NORMAL && ((IMixinFishingHook)Globals.mc.player.fishing).isBiting() && this.timer.ticksPassed(5)) {
               this.reelRod(hand);
            }
         } else {
            if (this.timer.ticksPassed(this.castDelay.getValue()) && !Globals.mc.player.isUsingItem()) {
               if (hand == InteractionHand.MAIN_HAND) {
                  InventoryUtils.setHotbarSlot(n - 36);
               }

               Globals.mc.gameMode.useItem(Globals.mc.player, hand);
               Globals.mc.player.swing(hand);
               this.timer.reset();
            }
         }
      }
   }

   private int findBestRodSlot() {
      float f = -1.0F;
      int n = -1;

      for (int i = 45; i >= 36; i--) {
         ItemStack stack;
         float f2;
         if ((stack = Globals.mc.player.inventoryMenu.getSlot(i).getItem()).is(Items.FISHING_ROD)
            && !(ItemUtils.getDurability(stack) * 100.0F < 1.0F)
            && (f2 = ItemEnchantHelper.getLevel(Enchantments.LUCK_OF_THE_SEA, stack) + ItemEnchantHelper.getLevel(Enchantments.LURE, stack)) > f) {
            f = f2;
            n = i;
         }
      }

      return n;
   }

   public AutoFish() {
      super("AutoFish", "Automatically reels your fishing rod", ModuleCategory.PLAYER);
      this.registerSettings(this.autoDisable, this.autoSwitch, this.castDelay, this.mode);
   }

   private void reelRod(InteractionHand hand) {
      Globals.mc.gameMode.useItem(Globals.mc.player, hand);
      Globals.mc.player.swing(hand);
      this.timer.reset();
      if ((Boolean)this.autoDisable.getValue()) {
         this.toggle();
      }
   }
}
