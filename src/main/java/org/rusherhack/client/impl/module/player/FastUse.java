package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.config.ItemListConfig;
import org.rusherhack.client.impl.util.ItemListEntry;
import java.util.HashSet;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMinecraft;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class FastUse extends ToggleableModule {
   private final Timer timer = new Timer();
   private final BooleanSetting pitch = new BooleanSetting("Pitch", false);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 3);
   private final BooleanSetting eXP = new BooleanSetting("EXP", true);
   public static final HashSet<Block> blockSet = new HashSet<>();
   private final ItemListSetting whitelist = new ItemListSetting("Whitelist");
   private boolean swapped;
   private final BindSetting throwSetting = new BindSetting("Throw", NullKey.INSTANCE);
   private final BooleanSetting silentThrow = new BooleanSetting("SilentThrow", false).setVisibility(() -> this.throwSetting.getValue() != NullKey.INSTANCE);
   private int previousSlot;

   @Override
   public String getMetadata() {
      if ((Boolean)this.eXP.getValue()) {
         return String.valueOf(InventoryUtils.getItemCount(Items.EXPERIENCE_BOTTLE, true, false));
      } else {
         return super.getMetadata();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.player != null) {
         if (this.shouldFastUse() && ((IMixinMinecraft)Globals.mc).getRightClickDelay() > this.delay.getValue()) {
            ((IMixinMinecraft)Globals.mc).setRightClickDelay(this.delay.getValue());
         }
      }
   }

   private boolean shouldFastUse() {
      if (Globals.mc.hitResult != null && Globals.mc.hitResult.getType() == Type.BLOCK) {
         BlockHitResult hit = (BlockHitResult)Globals.mc.hitResult;
         if (blockSet.contains(Globals.mc.level.getBlockState(hit.getBlockPos()).getBlock())) {
            return false;
         }
      }

      InteractionHand[] interactionHands;
      int n = (interactionHands = InteractionHand.values()).length;

      for (int i = 0; i < n; i++) {
         InteractionHand hand = interactionHands[i];
         Item item = Globals.mc.player.getItemInHand(hand).getItem();
         if ((Boolean)this.eXP.getValue() && item instanceof ExperienceBottleItem) {
            return true;
         }

         if (!(item instanceof BlockItem) && this.whitelist.contains(item)) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if ((Boolean)this.eXP.getValue()) {
         int n;
         if ((n = InventoryUtils.findItemHotbar(Items.EXPERIENCE_BOTTLE)) == -1) {
            if ((!((IKey)this.throwSetting.getValue()).isKeyDown() || (Boolean)this.silentThrow.getValue()) && this.swapped) {
               InventoryUtils.setHotbarSlot(this.previousSlot);
               this.swapped = false;
            }
         } else {
            boolean flag = ((IKey)this.throwSetting.getValue()).isKeyDown() && Globals.mc.screen == null;

            boolean flag2 = flag;
            boolean flag3 = Globals.mc.player.getMainHandItem().getItem() instanceof ExperienceBottleItem;
            if (!Globals.mc.options.keyUse.isDown() && !flag2) {
               flag = false;
            } else {
               flag = true;
            }

            boolean flag4 = flag;
            if (flag2 && !flag3) {
               if (!this.swapped) {
                  this.previousSlot = InventoryUtils.getSelectedHotbarSlot();
               }

               InventoryUtils.setHotbarSlot(n);
               this.swapped = true;
            }

            if ((Boolean)this.pitch.getValue() && (flag3 || (Boolean)this.silentThrow.getValue()) && flag4) {
               event.setPitch(90.0F);
            }

            if (flag2 && (flag3 || (Boolean)this.silentThrow.getValue()) && this.timer.ticksPassed(this.delay.getValue())) {
               Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.MAIN_HAND);
               this.timer.reset();
            }

            if ((!flag2 || (Boolean)this.silentThrow.getValue()) && this.swapped) {
               InventoryUtils.setHotbarSlot(this.previousSlot);
               this.swapped = false;
            }
         }
      }
   }

   public FastUse() {
      super("FastUse", "Use items faster", ModuleCategory.PLAYER);
      blockSet.clear();
      BuiltInRegistries.BLOCK.forEach(a -> {
         Block block = a;
         boolean flag = true;
         byte b = 107;

         try {
            if (block.useWithoutItem(null, null, null, null, null).equals(InteractionResult.PASS)) {
               flag = false;
            }
         } catch (Throwable e) {
         }

         if (b != 0 && flag) {
            blockSet.add(block);
         }
      });
      this.eXP.addSubSettings(this.pitch, this.throwSetting, this.silentThrow);
      this.registerSettings(this.delay, this.whitelist, this.eXP);
      ItemListConfig itemListConfig;
      if ((itemListConfig = new ItemListConfig("fastuse", "items")).getFile().exists()) {
         itemListConfig.read(itemListConfig);
         Iterator it = itemListConfig.getItems().iterator();

         while (it.hasNext()) {
            ItemListEntry itemListEntry = (ItemListEntry)it.next();
            this.whitelist.add(itemListEntry.getItem());
         }
      }
   }
}
