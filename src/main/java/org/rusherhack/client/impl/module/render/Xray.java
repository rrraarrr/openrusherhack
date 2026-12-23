package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.util.BlockListEntry;
import org.rusherhack.client.impl.util.enums.XrayMode;
import com.google.common.collect.Streams;
import java.util.Arrays;
import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.api.utils.registry.BlockRegistry;
import org.rusherhack.client.impl.events.game.render.EventRenderFog;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Xray extends ToggleableModule {
   private final BlockListSetting blockListSetting;
   private final Timer timer = new Timer();
   public final EnumSetting<XrayMode> mode = new EnumSetting<>("Mode", XrayMode.NORMAL).onChange(a -> {
      if (this.isToggled()) {
         this.reloadChunks();
      }
   });
   public static Xray INSTANCE;

   public Xray() {
      super("Xray", "See ores through blocks", ModuleCategory.RENDER);
      Stream[] streams = new Stream[]{Arrays.stream(BlockRegistry.getBlocks("ores")), null};
      Block[] blocks = new Block[]{Blocks.ANCIENT_DEBRIS, null, null, null, null};
      blocks[1] = Blocks.WATER;
      blocks[2] = Blocks.LAVA;
      blocks[3] = Blocks.NETHER_PORTAL;
      blocks[4] = Blocks.END_PORTAL;
      streams[1] = Arrays.stream(blocks);
      this.blockListSetting = new BlockListSetting("Blocks", "Modify the Xray Blocks", (Block[])Streams.concat(streams).toArray(Block[]::new));
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.blockListSetting});
      this.blockListSetting.onChange(a -> this.reloadChunks());
      BlockListConfig blockListConfig = new BlockListConfig("xray", "blocks");
      if (blockListConfig.getFile().exists()) {
         blockListConfig.read(blockListConfig);
         Iterator it = blockListConfig.getItems().iterator();

         while (it.hasNext()) {
            BlockListEntry blockListEntry = (BlockListEntry)it.next();
            this.blockListSetting.add(blockListEntry.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.blockListSetting);
      }
   }

   @Subscribe
   private void onRenderFog(EventRenderFog event) {
      if (event.getFogMode() == FogMode.WORLD) {
         event.setAllStartDistances(-1.0F);
         event.setAllEndDistances(1000000.0F);
      }
   }

   public boolean shouldRenderBlock(Block block) {
      return this.blockListSetting.contains(block);
   }

   @Override
   public void onDisable() {
      Globals.mc.smartCull = true;
      this.reloadChunks();
   }

   private void reloadChunks() {
      if (Globals.mc.level != null) {
         Globals.mc.levelRenderer.allChanged();
         this.timer.reset();
      }
   }

   @Override
   public void onEnable() {
      if (Globals.mc.level == null) {
         this.toggle();
      } else {
         Globals.mc.smartCull = false;
         this.reloadChunks();
      }
   }
}
