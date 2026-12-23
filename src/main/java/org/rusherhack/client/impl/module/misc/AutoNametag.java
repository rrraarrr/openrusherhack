package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.config.EntityTypeListConfig;
import org.rusherhack.client.impl.util.EntityTypeEntry;
import org.rusherhack.client.impl.module.movement.Speed;

import net.minecraft.world.item.ItemStack;

import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.NameTagItem;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.EntityTypeListSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoNametag extends ToggleableModule {
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final EnumSetting<AutoNametagMode> mode = new EnumSetting<>("Mode", AutoNametagMode.WHITELIST);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final ListSetting<EntityType<?>> whitelist;
   private final BooleanSetting silent = new BooleanSetting("Silent", "Swap server side only", true);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 0.1F, 6.0F);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private final Timer timer = new Timer();
   private int previousSlot;
   private final BooleanSetting ignoreNamed = new BooleanSetting("IgnoreNamed", "Ignore all named entities", true);
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swaps to nametags", true);
   private final ListSetting<EntityType<?>> blacklist;
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());

   @Subscribe
   public void onUpdate(EventUpdate event) {
      Entity entity = null;
      if (this.timer.ticksPassed(this.delay.getValue())) {
         Predicate<ItemStack> predicate = a -> {
            if (a.getItem() instanceof NameTagItem && a.get(DataComponents.CUSTOM_NAME) != null) {
               return true;
            } else {
               return false;
            }
         };
         int n;
         if ((n = InventoryUtils.findItem(predicate, true, true)) >= 36
            && ((Boolean)this.swap.getValue() || n == InventoryUtils.getSelectedHotbarSlot() + 36 || n == 45)) {
            String name = Globals.mc.player.inventoryMenu.getSlot(n).getItem().getHoverName().getString();
            Entity entity2 = null;
            Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player).iterator();

            label97:
            while (true) {
               Iterator it2 = it;

               Entity entity3;
               label94:
               while (true) {
                  while (true) {
                     if (!it2.hasNext()) {
                        entity = entity2;
                        break label97;
                     }

                     entity3 = (Entity)it.next();
                     if (Globals.mc.player.distanceTo(entity3) > this.range.getValue()) {
                        entity = entity2;
                        break label97;
                     }

                     if (!(entity3 instanceof Player)) {
                        if (!entity3.hasCustomName()) {
                           break;
                        }

                        if ((Boolean)this.ignoreNamed.getValue()) {
                           continue label97;
                        }

                        if (!entity3.getCustomName().getString().equals(name)) {
                           break;
                        }

                        it2 = it;
                     } else {
                        it2 = it;
                     }
                  }

                  switch ((AutoNametagMode)this.mode.getValue()) {
                     case BLACKLIST:
                        if (!this.blacklist.contains(entity3.getType())) {
                           break label94;
                        }

                        it2 = it;
                        break;
                     case WHITELIST:
                        if (!this.whitelist.contains(entity3.getType())) {
                           it2 = it;
                           break;
                        }
                     default:
                        break label94;
                  }
               }

               entity = entity2 = entity3;
               break;
            }

            if (entity == null) {
               if ((Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
                  InventoryUtils.setHotbarSlot(this.previousSlot);
                  this.previousSlot = -1;
               }
            } else {
               if ((Boolean)this.rotate.getValue()) {
                  RusherHackAPI.getRotationManager().updateRotation(entity2, this.speed.getValue());
                  if (!RusherHackAPI.getRotationManager().isLookingAt(entity2)) {
                     return;
                  }
               }

               InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
               if (this.previousSlot == -1 || (Boolean)this.silent.getValue()) {
                  this.previousSlot = InventoryUtils.getSelectedHotbarSlot();
               }

               if (hand == InteractionHand.MAIN_HAND) {
                  InventoryUtils.setHotbarSlot(n - 36);
               }

               InteractionHelper.interactEntity(entity2, hand);
               this.timer.reset();
               if ((Boolean)this.silent.getValue()) {
                  InventoryUtils.setHotbarSlot(this.previousSlot);
                  this.previousSlot = -1;
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.previousSlot = -1;
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   public AutoNametag() {
      super("AutoNametag", "Automatically rename entities nearby", ModuleCategory.MISC);
      this.whitelist = new EntityTypeListSetting("Whitelist", EntityType.WITHER).setVisibility(() -> this.mode.getValue().equals(AutoNametagMode.WHITELIST));
      EntityType[] entityTypes = new EntityType[]{EntityType.BLOCK_DISPLAY, null, null};
      entityTypes[1] = EntityType.ITEM_DISPLAY;
      entityTypes[2] = EntityType.TEXT_DISPLAY;
      this.blacklist = new EntityTypeListSetting("Blacklist", entityTypes).setVisibility(() -> this.mode.getValue().equals(AutoNametagMode.BLACKLIST));
      this.previousSlot = -1;
      this.swap.addSubSettings(this.silent, this.returnSetting);
      this.rotate.addSubSettings(new Setting[]{this.speed});
      this.registerSettings(this.mode, this.whitelist, this.blacklist, this.ignoreNamed, this.swap, this.rotate, this.range, this.delay);
      EntityTypeListConfig entityTypeListConfig = new EntityTypeListConfig("autonametag", "whitelist");
      EntityTypeListConfig entityTypeListConfig2 = new EntityTypeListConfig("autonametag", "blacklist");
      if (entityTypeListConfig.getFile().exists()) {
         entityTypeListConfig.read(entityTypeListConfig);
         Iterator it = entityTypeListConfig.getItems().iterator();

         while (it.hasNext()) {
            EntityTypeEntry entityTypeEntry = (EntityTypeEntry)it.next();
            this.whitelist.add(entityTypeEntry.getEntityType());
         }
      }

      if (entityTypeListConfig2.getFile().exists()) {
         entityTypeListConfig2.read(entityTypeListConfig2);
         Iterator it2 = entityTypeListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            EntityTypeEntry entityTypeEntry2 = (EntityTypeEntry)it2.next();
            this.blacklist.add(entityTypeEntry2.getEntityType());
         }
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && (Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
         InventoryUtils.setHotbarSlot(this.previousSlot);
      }
   }
}
