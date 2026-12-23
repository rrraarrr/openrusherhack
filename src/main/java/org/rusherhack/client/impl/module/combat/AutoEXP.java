package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.util.switchmap.AutoEXPSwitchMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Predicate;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.FakePlayerEntity;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoEXP extends ToggleableModule {
   private final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "Automatically switches to xp bottles", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final BooleanSetting silent = new BooleanSetting("Silent", "Switch server side only", true);
   private boolean active;
   private int previousSlot;
   private final Map<EquipmentSlot, ItemStack> equipmentSlotMap;
   private final BooleanSetting smart = new BooleanSetting("Smart", "Pauses while a player is in range", true);
   private final BooleanSetting booleanSetting;
   private final BooleanSetting allowXCarry = new BooleanSetting("AllowXCarry", "Stores unequipped armor in your crafting slots", true);
   private final EnumSetting<AutoEXPMode> mode = new EnumSetting<>("Mode", AutoEXPMode.MACRO);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final Queue<Runnable> runnableQueue;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 10.0F, 0.0F, 50.0F);
   private final BooleanSetting ignoreElytra = new BooleanSetting("IgnoreElytra", "Don't unequip your elytra if you are flying", true);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   public static AutoEXP INSTANCE;
   private final BooleanSetting pauseAutoArmor = new BooleanSetting("PauseAutoArmor", "Pause the AutoArmor module", true);
   public boolean pausingAutoArmor;
   private final NumberSetting<Integer> durability = new NumberSetting<>("Durability%", "The percentage at which armor should be repaired", 50, 0, 99);
   private final BooleanSetting dynamicArmor = new BooleanSetting("DynamicArmor", "Takes off and reequips armor to reduce xp usage", true);
   private final Timer timer = new Timer();

   private void debug(String str) {
      if ((Boolean)this.booleanSetting.getValue()) {
         ChatUtils.print(str);
      }
   }

   private void resetState() {
      this.pausingAutoArmor = this.active = false;
      if (Globals.mc.player == null) {
         this.runnableQueue.clear();
      } else {
         if ((Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
            InventoryUtils.setHotbarSlot(this.previousSlot);
            this.previousSlot = -1;
         }

         if (AutoArmor.INSTANCE.isToggled()) {
            this.runnableQueue.clear();
         } else if (this.runnableQueue.isEmpty()) {
            this.equipmentSlotMap.keySet().removeIf(a -> {
               if (!Globals.mc.player.getItemBySlot(a).isEmpty()) {
                  return true;
               } else {
                  return false;
               }
            });
            Iterator it = this.equipmentSlotMap.entrySet().iterator();

            label43:
            while (true) {
               for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                  Entry entry;
                  EquipmentSlot equipmentSlot = (EquipmentSlot)(entry = (Entry)it.next()).getKey();
                  ItemStack stack = (ItemStack)entry.getValue();
                  Predicate<ItemStack> predicate = a2 -> {
ItemStack stack2 = a2;
                     return ItemStack.matches(stack2, stack);
                  };
                  int n;
                  if ((n = this.findSlot(predicate, true)) != -1) {
                     if (n == -999) {
                        this.runnableQueue.offer(() -> InventoryUtils.clickSlot(InventoryUtils.getInventorySlot(equipmentSlot), false));
                     } else if (n >= 5) {
                        this.runnableQueue.offer(() -> {
                           InventoryUtils.clickSlot(n, true);
                        });
                     } else {
                        this.runnableQueue.offer(() -> InventoryUtils.clickSlot(n, false));
                        this.runnableQueue.offer(() -> InventoryUtils.clickSlot(InventoryUtils.getInventorySlot(equipmentSlot), false));
                     }
                     continue label43;
                  }
               }

               return;
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.equipmentSlotMap.clear();
      this.previousSlot = -1;
   }

   @Subscribe(stage = Stage.ALL, priority = -997)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      int n;
      if ((n = InventoryUtils.findItem(Items.EXPERIENCE_BOTTLE, true, true)) < 36) {
         if (this.mode.getValue() == AutoEXPMode.MACRO) {
            this.sendNotification(NotificationType.WARNING, "You have no EXP bottles in your hotbar!");
            this.toggle();
         } else {
            this.resetState();
         }
      } else if ((Boolean)this.autoSwitch.getValue() || n == InventoryUtils.getSelectedHotbarSlot() + 36 || n == 45) {
         BlockPos pos = this.findTargetBlock();
         if ((Boolean)this.rotate.getValue() && pos == null) {
            this.resetState();
         } else {
            switch (AutoEXPSwitchMap.ints[event.getStage().ordinal()]) {
               case 1:
                  boolean flag = false;
                  ArrayList list = new ArrayList();
                  String str = "";
                  EquipmentSlot[] equipmentSlots;
                  int n2 = (equipmentSlots = EquipmentSlot.values()).length;

                  int n3;
                  for (int i = n3 = 0; i < n2; i = ++n3) {
                     EquipmentSlot equipmentSlot = equipmentSlots[n3];
                     if (!str.isEmpty()) {
                        this.debug(str);
                     }

                     String name = equipmentSlot.getName();
                     if (!equipmentSlot.isArmor()) {
                        str = name + " not armor";
                     } else {
                        ItemStack stack = Globals.mc.player.getItemBySlot(equipmentSlot);
                        i = ItemEnchantHelper.getLevel(Enchantments.MENDING, stack);
                        if (i < 1) {
                           str = name + " not mending";
                        } else {
                           int n4 = (int)(ItemUtils.getDurability(stack) * 100.0F);
                           str = name + " [" + n4 + ", " + this.durability.getValue() + "]";
                           if (n4 <= this.durability.getValue()) {
                              flag = true;
                              str = str + " needs repairing";
                           } else if ((Boolean)this.ignoreElytra.getValue() && ItemUtils.isElytra(stack) && Globals.mc.player.isFallFlying()) {
                              str = str + " elytra ignored";
                           } else if (!ItemEnchantHelper.hasBindingCurse(stack) && n4 > 99 && this.runnableQueue.isEmpty()) {
                              list.add(equipmentSlot);
                           }
                        }
                     }
                  }

                  if (!str.isEmpty()) {
                     this.debug(str);
                  }

                  if (this.mode.getValue() == AutoEXPMode.MACRO && this.active && !flag) {
                     this.toggle();
                     return;
                  }

                  this.active = flag;
                  if (!this.active) {
                     if (this.mode.getValue() == AutoEXPMode.MACRO) {
                        this.sendNotification(
                           NotificationType.WARNING, "Your armor durability is higher than the durability setting, or your armor does not have mending"
                        );
                        this.toggle();
                        return;
                     }

                     this.resetState();
                     return;
                  }

                  this.unequipFullArmor(list);
                  if ((Boolean)this.rotate.getValue()) {
                     RusherHackAPI.getRotationManager().updateRotation(pos);
                     return;
                  }
                  break;
               case 2:
                  if (!this.active) {
                     return;
                  }

                  InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                  if (this.previousSlot == -1 || (Boolean)this.silent.getValue()) {
                     this.previousSlot = InventoryUtils.getSelectedHotbarSlot();
                  }

                  if (hand == InteractionHand.MAIN_HAND) {
                     InventoryUtils.setHotbarSlot(n - 36);
                  }

                  Globals.mc.gameMode.useItem(Globals.mc.player, hand);
                  if ((Boolean)this.silent.getValue()) {
                     InventoryUtils.setHotbarSlot(this.previousSlot);
                     this.previousSlot = -1;
                  }
            }
         }
      } else if (this.mode.getValue() == AutoEXPMode.MACRO) {
         this.sendNotification(NotificationType.WARNING, "You are not holding any EXP bottles!");
         this.toggle();
      } else {
         this.resetState();
      }
   }

   public AutoEXP() {
      super("AutoEXP", "Automatically repair your armor", ModuleCategory.COMBAT);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      this.equipmentSlotMap = new HashMap<>();
      this.runnableQueue = new ConcurrentLinkedQueue<>();
      this.previousSlot = -1;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", () -> {
         boolean flag = this.isToggled() && this.active;

         return flag;
      });
      this.dynamicArmor.addSubSettings(this.delay, this.pauseAutoArmor, this.smart, this.allowXCarry, this.ignoreElytra);
      this.smart.addSubSettings(new Setting[]{this.range});
      this.autoSwitch.addSubSettings(this.silent, this.returnSetting);
      this.registerSettings(this.mode, this.durability, this.dynamicArmor, this.autoSwitch, this.rotate, this.booleanSetting);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      AutoEXP autoEXP = this;

      Runnable task;
      while (!autoEXP.runnableQueue.isEmpty() && this.timer.ticksPassed(this.delay.getValue()) && (task = this.runnableQueue.poll()) != null) {
         autoEXP = this;
         task.run();
         this.timer.reset();
      }
   }

   @Override
   public void onDisable() {
      AutoEXP autoEXP = this;
      this.resetState();

      while (!autoEXP.runnableQueue.isEmpty()) {
         autoEXP = this;
         this.onUpdate(null);
      }
   }

   private int findSlot(Predicate<ItemStack> predicate, boolean flag) {
      byte b;
      if ((Boolean)this.allowXCarry.getValue()) {
         b = 1;
      } else {
         b = 9;
      }

      byte b2 = (byte)b;

      for (int i = 44; i >= b2; i--) {
         if (i < 5 || i >= 9) {
            ItemStack stack = Globals.mc.player.inventoryMenu.getSlot(i).getItem();
            if (predicate.test(stack)) {
               return i;
            }
         }
      }

      if (flag && predicate.test(Globals.mc.player.inventoryMenu.getCarried())) {
         return -999;
      }

      return -1;
   }

   @Override
   public String getMetadata() {
      return String.valueOf(InventoryUtils.getItemCount(Items.EXPERIENCE_BOTTLE, false, true));
   }

   @Nullable
   private BlockPos findTargetBlock() {
      BlockPos pos = Globals.mc.player.blockPosition().below();
      if (!Globals.mc.level.isEmptyBlock(pos)) {
         return pos;
      }

      BlockPos pos2 = pos.offset(-1, -1, -1);

      for (BlockPos pos3 : BlockPos.betweenClosed(pos2, pos.offset(1, 1, 1))) {
         if (!Globals.mc.level.isEmptyBlock(pos3)) {
            return pos3;
         }
      }

      return null;
   }

   private void unequipFullArmor(List<EquipmentSlot> list) {
      if ((Boolean)this.dynamicArmor.getValue()) {
         List list2;
         if (!(Boolean)this.smart.getValue() || (list2 = WorldUtils.getEntitiesSorted(Globals.mc.player, a -> {
            if (a instanceof RemotePlayer && !(a instanceof FakePlayerEntity)) {
               return true;
            } else {
               return false;
            }
         })).isEmpty() || !(Globals.mc.player.distanceTo((Entity)list2.get(0)) < this.range.getValue())) {
            for (EquipmentSlot equipmentSlot : list) {
               int n = this.findSlot(ItemStack::isEmpty, false);
               ItemStack stack = Globals.mc.player.getItemBySlot(equipmentSlot).copy();
               int n2 = InventoryUtils.getInventorySlot(equipmentSlot);
               ItemStack stack2;
               if (n >= 36) {
                  this.runnableQueue.offer(() -> {
                     InventoryUtils.swapSlots(n2, n - 36);
                  });
                  stack2 = stack;
               } else if (n >= 9) {
                  this.runnableQueue.offer(() -> {
                     InventoryUtils.clickSlot(n2, true);
                  });
                  stack2 = stack;
               } else {
                  if (n < 1) {
                     break;
                  }

                  this.runnableQueue.offer(() -> InventoryUtils.clickSlot(n2, false));
                  this.runnableQueue.offer(() -> InventoryUtils.clickSlot(n, false));
                  stack2 = stack;
               }

               if (stack2.has(DataComponents.EQUIPPABLE)) {
                  this.equipmentSlotMap.put(equipmentSlot, stack);
                  this.pausingAutoArmor = (Boolean)this.pauseAutoArmor.getValue();
               }
            }
         }
      }
   }
}
