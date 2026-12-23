package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.util.switchmap.ForcePlaceSwitchMap;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemFrameItem;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.world.IMixinBucketItem;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InputBuilder;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class ForcePlace extends ToggleableModule {
   private final BooleanSetting fireworks = new BooleanSetting("Fireworks", "Spawn fireworks on containers", false);
   private final BooleanSetting entities = new BooleanSetting("Entities", "Open entity containers", false);
   private boolean spoofedSneak;
   private final BooleanSetting blocks = new BooleanSetting("Blocks", "Place blocks on containers", true);
   public static ForcePlace INSTANCE;
   public Item pendingItem;

   public ForcePlace() {
      super("ForcePlace", "Places a block on blocks where you normally would open a gui by sneaking", ModuleCategory.WORLD);
      INSTANCE = this;
      this.registerSettings(this.blocks, this.entities, this.fireworks);
   }

   @Subscribe
   public void onInteract(EventInteract event) {
      if ((Boolean)this.entities.getValue() && event.getAction() != EventInteract$Action.ATTACK) {
         event.setUsingSecondaryAction(true);
      }
   }

   public boolean shouldForcePlace(Item item) {
      if ((Boolean)this.fireworks.getValue() && item instanceof FireworkRocketItem) {
         return true;
      }

      if ((Boolean)this.blocks.getValue()) {
         if (item instanceof BlockItem) {
            return true;
         }

         if (item instanceof ItemFrameItem) {
            return true;
         }

         if (item instanceof BucketItem bucketItem) {
            if (Item.getPlayerPOVHitResult(
                     Globals.mc.level, Globals.mc.player, ((IMixinBucketItem)bucketItem).getContent() == Fluids.EMPTY ? Fluid.SOURCE_ONLY : Fluid.NONE
                  )
                  .getType()
               != Type.MISS) {
               return true;
            }

            return false;
         }
      }

      return false;
   }

   @Subscribe(stage = Stage.ALL)
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
         ServerboundUseItemOnPacket packet2 = (ServerboundUseItemOnPacket)packet;
         if (this.pendingItem == null) {
            this.pendingItem = Globals.mc.player.getItemInHand(packet2.getHand()).getItem();
         }

         if (!this.shouldForcePlace(this.pendingItem)) {
            this.pendingItem = null;
         } else {
            switch (ForcePlaceSwitchMap.ints[send.getStage().ordinal()]) {
               case 1:
                  if (!RusherHackAPI.getServerState().isPlayerSneaking()) {
                     ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                     InputBuilder inputBuilder = new InputBuilder(Globals.mc.player.input.keyPresses);
                     clientPacketListener.send(new ServerboundPlayerInputPacket(inputBuilder.shift(true).build()));
                     this.spoofedSneak = true;
                     return;
                  }
                  break;
               case 2:
                  if (!Globals.mc.player.isShiftKeyDown() && this.spoofedSneak) {
                     Globals.mc.player.connection.send(new ServerboundPlayerInputPacket(Globals.mc.player.input.keyPresses));
                     this.spoofedSneak = false;
                  }

                  this.pendingItem = null;
            }
         }
      }
   }
}
