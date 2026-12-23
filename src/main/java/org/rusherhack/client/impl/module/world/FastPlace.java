package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.util.BlockListEntry;
import java.util.Iterator;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMinecraft;
import org.rusherhack.client.api.accessors.world.IMixinBucketItem;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class FastPlace extends ToggleableModule {
   private final EnumSetting<FastPlaceMode> mode = new EnumSetting<>("Mode", FastPlaceMode.BLACKLIST);
   private final ListSetting<Block> blacklist = new BlockListSetting("Blacklist", "Configure FastPlace Blacklist").setVisibility(() -> this.mode.getValue().equals(FastPlaceMode.BLACKLIST));
   private final ListSetting<Block> whitelist = new BlockListSetting("Whitelist", "Configure FastPlace Whitelist")
      .setVisibility(() -> this.mode.getValue().equals(FastPlaceMode.WHITELIST));
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", "Tick delay after placing", 0, 0, 3);
   public static FastPlace INSTANCE;

   public Block getPlaceableBlock(Item... items) {
      int n = items.length;

      for (int i = 0; i < n; i++) {
         Item item;
         if ((item = items[i]) instanceof BlockItem) {
            return ((BlockItem)item).getBlock();
         }

         Fluid fluid;
         if (item instanceof BucketItem && (fluid = ((IMixinBucketItem)((BucketItem)item)).getContent()) != Fluids.EMPTY) {
            return fluid.defaultFluidState().createLegacyBlock().getBlock();
         }
      }

      return null;
   }

   private boolean shouldFastPlace() {
      if (Globals.mc.player.getMainHandItem().isEmpty() && Globals.mc.player.getOffhandItem().isEmpty()) {
         return true;
      }

      Item[] items = new Item[]{Globals.mc.player.getMainHandItem().getItem(), null};
      items[1] = Globals.mc.player.getOffhandItem().getItem();
      Block block;
      if ((block = this.getPlaceableBlock(items)) != null) {
         switch ((FastPlaceMode)this.mode.getValue()) {
            case WHITELIST:
               return this.whitelist.contains(block);
            case BLACKLIST:
               if (!this.blacklist.contains(block)) {
                  return true;
               }

               return false;
            default:
               throw new MatchException(null, null);
         }
      } else {
         return false;
      }
   }

   public FastPlace() {
      super("FastPlace", "Place blocks faster", ModuleCategory.WORLD);
      INSTANCE = this;
      this.registerSettings(this.mode, this.whitelist, this.blacklist, this.delay);
      BlockListConfig blockListConfig = new BlockListConfig("fastplace", "whitelist");
      BlockListConfig blockListConfig2 = new BlockListConfig("fastplace", "blacklist");
      if (blockListConfig.getFile().exists()) {
         blockListConfig.read(blockListConfig);
         Iterator it = blockListConfig.getItems().iterator();

         while (it.hasNext()) {
            BlockListEntry blockListEntry = (BlockListEntry)it.next();
            this.whitelist.add(blockListEntry.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.whitelist);
      }

      if (blockListConfig2.getFile().exists()) {
         blockListConfig2.read(blockListConfig2);
         Iterator it2 = blockListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            BlockListEntry blockListEntry2 = (BlockListEntry)it2.next();
            this.blacklist.add(blockListEntry2.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.blacklist);
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.player != null) {
         if (this.shouldFastPlace() && ((IMixinMinecraft)Globals.mc).getRightClickDelay() > this.delay.getValue()) {
            ((IMixinMinecraft)Globals.mc).setRightClickDelay(this.delay.getValue());
         }
      }
   }
}
