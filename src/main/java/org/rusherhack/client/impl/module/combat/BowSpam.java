package org.rusherhack.client.impl.module.combat;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class BowSpam extends ToggleableModule {
   private final EnumSetting<BowSpamBowBomb> bowBomb = new EnumSetting<>("BowBomb", BowSpamBowBomb.OFF);
   private final NumberSetting<Integer> ticks = new NumberSetting<>("Ticks", 3, 0, 21);
   private final BooleanSetting others = new BooleanSetting("Others", false).setVisibility(() -> this.bowBomb.getValue() != BowSpamBowBomb.OFF);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.player.isUsingItem() && this.ticks.getValue() != 0) {
         ItemStack stack = Globals.mc.player.getUseItem();
         Item item = stack.getItem();
         if (ItemUtils.isRangedWeapon(stack)) {
            int n;
            if (BowItem.getPowerForTime(n = Globals.mc.player.getTicksUsingItem()) >= 0.1) {
               byte b;
               BowSpam bowSpam;
               if (item instanceof BowItem) {
                  b = 3;
                  bowSpam = this;
               } else {
                  b = 10;
                  bowSpam = this;
               }

               if (n >= Math.max(b, bowSpam.ticks.getValue())) {
                  Globals.mc.gameMode.releaseUsingItem(Globals.mc.player);
               }
            }
         }
      }
   }

   public BowSpam() {
      super("BowSpam", "Spam arrows", ModuleCategory.COMBAT);
      this.registerSettings(new Setting[]{this.ticks});
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (this.bowBomb.getValue() != BowSpamBowBomb.OFF && this.isBowBombPacket(send.getPacket())) {
         Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_SPRINTING));
         int n;
         switch ((BowSpamBowBomb)this.bowBomb.getValue()) {
            case DOWN:
               Globals.mc
                  .player
                  .connection
                  .send(
                     new Pos(
                        Globals.mc.player.getX(), Globals.mc.player.getY() - 0.0642, Globals.mc.player.getZ(), false, Globals.mc.player.horizontalCollision
                     )
                  );
               break;
            case HORIZONTAL:
               for (n = 0; n < 50; ) {
                  Globals.mc
                     .player
                     .connection
                     .send(
                        new Pos(
                           Globals.mc.player.getX() + new Random().nextDouble() / 10000.0,
                           Globals.mc.player.getY() + 1.0E-8,
                           Globals.mc.player.getZ() + new Random().nextDouble() / 10000.0,
                           false,
                           Globals.mc.player.horizontalCollision
                        )
                     );
                  ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                  double x = Globals.mc.player.getX();
                  double y = Globals.mc.player.getY();
                  double z = Globals.mc.player.getZ();
                  n++;
                  clientPacketListener.send(new Pos(x, y, z, true, Globals.mc.player.horizontalCollision));
               }
         }

         Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.STOP_SPRINTING));
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.ticks.getValue());
   }

   private boolean isBowBombPacket(Packet<?> packet) {
      ServerboundPlayerActionPacket packet2;
      if (packet instanceof ServerboundPlayerActionPacket
         && (packet2 = (ServerboundPlayerActionPacket)packet).getAction()
            == net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM) {
         return ItemUtils.isRangedWeapon(Globals.mc.player.getUseItem());
      } else if (!(packet instanceof ServerboundUseItemPacket packet3 && (Boolean)this.others.getValue())) {
         return false;
      } else {
         Item item;
         if (!((item = Globals.mc.player.getItemInHand(packet3.getHand()).getItem()) instanceof EggItem)
            && !(item instanceof SnowballItem)
            && !(item instanceof EnderpearlItem)
            && !(item instanceof ThrowablePotionItem)) {
            return false;
         }

         return true;
      }
   }
}
