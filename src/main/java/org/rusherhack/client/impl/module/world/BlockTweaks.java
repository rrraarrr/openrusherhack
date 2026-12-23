package org.rusherhack.client.impl.module.world;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class BlockTweaks extends ToggleableModule {
   private final BooleanSetting abort = new BooleanSetting("Abort", "Allows you to stop and continue mining at the same break progress", true);
   private int lastSlot;
   private boolean aborting;
   private final List<Item> itemList;
   public static BlockTweaks INSTANCE;

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
   }

   public BlockTweaks() {
      super("BlockTweaks", "Tweaks for block related actions", ModuleCategory.WORLD);
      Item[] items = new Item[]{Items.FLINT_AND_STEEL, null, null, null, null, null, null, null, null, null, null, null};
      items[1] = Items.END_CRYSTAL;
      items[2] = Items.OAK_DOOR;
      items[3] = Items.DARK_OAK_DOOR;
      items[4] = Items.ACACIA_DOOR;
      items[5] = Items.IRON_DOOR;
      items[6] = Items.BIRCH_DOOR;
      items[7] = Items.JUNGLE_DOOR;
      items[8] = Items.SPRUCE_DOOR;
      items[9] = Items.REDSTONE;
      items[10] = Items.REPEATER;
      items[11] = Items.COMPARATOR;
      this.itemList = Lists.newArrayList(items);
      this.aborting = false;
      this.lastSlot = -1;
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.abort});
   }

   public boolean shouldCancelDestroy() {
      if (this.isToggled() && (Boolean)this.abort.getValue() && !this.aborting) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         if (this.lastSlot != InventoryUtils.getSelectedHotbarSlot()) {
            if (this.lastSlot != -1) {
               this.aborting = true;
               Globals.mc.gameMode.stopDestroyBlock();
               this.aborting = false;
            }

            this.lastSlot = InventoryUtils.getSelectedHotbarSlot();
         }
      } else {
         this.aborting = false;
         this.lastSlot = -1;
      }
   }
}
