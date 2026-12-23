package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.util.switchmap.AutoArmorSwitchMap;
import com.google.common.util.concurrent.AtomicDouble;
import java.util.Iterator;
import java.util.Queue;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoArmor extends ToggleableModule {
   private final BooleanSetting inventory = new BooleanSetting("Inventory", "Allow AutoArmor while inside of inventory", true);
   private final BooleanSetting elytraPriority;
   public static AutoArmor INSTANCE;
   private final BooleanSetting elytras = new BooleanSetting("Elytras", true);
   private final NumberSetting<Integer> threshold;
   private boolean piglinNearby;
   private final BooleanSetting blastPriority = new BooleanSetting("BlastPriority", true);
   private EquipmentSlot equipmentSlot;
   private final BooleanSetting bindingCurse = new BooleanSetting("BindingCurse", false);
   private final Queue<Integer> integerQueue;
   private final WeakHashMap<Integer, Long> weakHashMap;
   private final BooleanSetting durability = new BooleanSetting("Durability", false);
   private final BooleanSetting piglinGold = new BooleanSetting("PiglinGold", "Prioritize wearing a piece of gold armor when near a piglin", false);
   private final Timer timer = new Timer();
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 2, 0, 20);
   private final NumberSetting<Double> range = new NumberSetting<>("Range", 20.0, 0.0, 100.0).incremental(0.1);
   private final BooleanSetting soft = new BooleanSetting("Soft", "Never replace armor already in the slot", false);
   private static final long j = 600L;

   private boolean evaluateArmorSlot(int n, ItemStack stack, EquipmentSlot equipmentSlot2, double d, AtomicInteger atomicInteger, AtomicReference<ItemStack> atomicReference, AtomicDouble atomicDouble) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      if (!ItemUtils.isItemEquipableInSlot(stack, equipmentSlot2)) {
         return false;
      }

      if (!(Boolean)this.bindingCurse.getValue() && ItemEnchantHelper.hasBindingCurse(stack)) {
         return false;
      }

      double d2 = ItemUtils.getDurability(stack);
      if ((Boolean)this.durability.getValue() && d2 < this.threshold.getValue().intValue() / 100.0) {
         return false;
      }

      if (!(Boolean)this.elytras.getValue() && ItemUtils.isElytra(stack)) {
         return false;
      }

      if ((Boolean)this.elytraPriority.getValue() && equipmentSlot2.equals(EquipmentSlot.CHEST)) {
         if (ItemUtils.isGlideable(stack)) {
            double d3 = 1 + ItemEnchantHelper.getLevel(Enchantments.UNBREAKING, stack);
            if (!ItemUtils.isGlideable((ItemStack)atomicReference.get())) {
               atomicInteger.set(n);
               atomicReference.set(stack);
               atomicDouble.set(d3);
            } else if (d3 > atomicDouble.get()) {
               atomicInteger.set(n);
               atomicReference.set(stack);
               atomicDouble.set(d3);
            }

            return false;
         }

         if (ItemUtils.isGlideable((ItemStack)atomicReference.get()) && (!(Boolean)this.durability.getValue() || d > this.threshold.getValue().intValue() / 100.0)) {
            return false;
         }
      }

      double d4;
      if ((d4 = this.scoreArmor(stack, equipmentSlot2)) > atomicDouble.get()) {
         atomicInteger.set(n);
         atomicReference.set(stack);
         atomicDouble.set(d4);
      }

      return false;
   }

   private double scoreArmor(ItemStack stack, EquipmentSlot equipmentSlot2) {
      double d = 0.0;
      Iterator it = ItemUtils.getAttributeModifiers(stack, equipmentSlot2).entries().iterator();

      while (it.hasNext()) {
         Entry entry;
         Holder holder = (Holder)(entry = (Entry)it.next()).getKey();
         AttributeModifier attributeModifier = (AttributeModifier)entry.getValue();
         if (holder.equals(Attributes.ARMOR) || holder.equals(Attributes.ARMOR_TOUGHNESS)) {
            double d2 = attributeModifier.amount();

            d += switch (AutoArmorSwitchMap.ints[attributeModifier.operation().ordinal()]) {
               case 1 -> d2;
               case 2 -> d2 * Globals.mc.player.getAttributeBaseValue(Attributes.ARMOR);
               case 3 -> d2 * d;
               default -> throw new MatchException(null, null);
            };
         }
      }

      ResourceKey key;
      ItemStack stack2;
      if (equipmentSlot2.equals(EquipmentSlot.LEGS) && (Boolean)this.blastPriority.getValue()) {
         key = Enchantments.BLAST_PROTECTION;
         stack2 = stack;
      } else {
         key = Enchantments.PROTECTION;
         stack2 = stack;
      }

      double d3 = d + ItemEnchantHelper.getLevel(key, stack2);
      boolean flag = this.isGoldArmor(stack);
      if ((Boolean)this.piglinGold.getValue() && flag && this.piglinNearby) {
         if (this.equipmentSlot == null) {
            this.equipmentSlot = equipmentSlot2;
         }

         if (this.equipmentSlot == equipmentSlot2) {
            d3 += 999.0;
         }
      }

      return d3;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (!AutoTotem.INSTANCE.isActive() && !AutoEXP.INSTANCE.pausingAutoArmor) {
         boolean flag = (Boolean)this.piglinGold.getValue() && !WorldUtils.getEntities(a -> {
            if (a instanceof Piglin && !((Piglin)a).isBaby() && Globals.mc.player.distanceTo(a) <= this.range.getValue()) {
               return true;
            } else {
               return false;
            }
         }).isEmpty();

         this.piglinNearby = flag;
         if (!this.piglinNearby) {
            this.equipmentSlot = null;
         }

         boolean flag2 = !this.integerQueue.isEmpty();

         boolean flag3 = flag2;
         flag2 = flag3;

         Integer n;
         while (flag2 && this.timer.ticksPassed(this.delay.getValue()) && (n = this.integerQueue.poll()) != null) {
            flag2 = flag3;
            InventoryUtils.clickSlot(n, false);
            this.weakHashMap.put(n, System.currentTimeMillis());
            this.timer.reset();
         }

         if ((!(Globals.mc.screen instanceof InventoryScreen) || (Boolean)this.inventory.getValue())
            && !flag3
            && (!(Globals.mc.screen instanceof AbstractContainerScreen) || Globals.mc.screen instanceof InventoryScreen)) {
            boolean flag4 = (Boolean)this.soft.getValue();
            ItemStack stack = Globals.mc.player.getItemBySlot(EquipmentSlot.HEAD);
            int n2;
            if ((!flag4 || stack.isEmpty()) && !ItemEnchantHelper.hasBindingCurse(stack) && (n2 = this.findBestSlotFor(EquipmentSlot.HEAD)) != -1) {
               this.queueSwap(n2, 5, stack.isEmpty());
            }

            ItemStack stack2 = Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST);
            int n3;
            if ((!flag4 || stack2.isEmpty()) && !ItemEnchantHelper.hasBindingCurse(stack2) && (n3 = this.findBestSlotFor(EquipmentSlot.CHEST)) != -1) {
               this.queueSwap(n3, 6, stack2.isEmpty());
            }

            ItemStack stack3 = Globals.mc.player.getItemBySlot(EquipmentSlot.LEGS);
            int n4;
            if ((!flag4 || stack3.isEmpty()) && !ItemEnchantHelper.hasBindingCurse(stack3) && (n4 = this.findBestSlotFor(EquipmentSlot.LEGS)) != -1) {
               this.queueSwap(n4, 7, stack3.isEmpty());
            }

            ItemStack stack4 = Globals.mc.player.getItemBySlot(EquipmentSlot.FEET);
            int n5;
            if ((!flag4 || stack4.isEmpty()) && !ItemEnchantHelper.hasBindingCurse(stack4) && (n5 = this.findBestSlotFor(EquipmentSlot.FEET)) != -1) {
               this.queueSwap(n5, 8, stack4.isEmpty());
            }
         }
      }
   }

   private int findBestSlotFor(EquipmentSlot equipmentSlot2) {
      ItemStack stack = Globals.mc.player.getItemBySlot(equipmentSlot2);
      double d = (double)(stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
      boolean flag = (Boolean)this.elytraPriority.getValue();
      double d2 = -1.0;
      if (!stack.isEmpty() && (!(Boolean)this.durability.getValue() || d >= this.threshold.getValue().intValue() / 100.0)) {
         if (ItemUtils.isArmor(stack)) {
            d2 = this.scoreArmor(stack, equipmentSlot2);
         } else if (flag && ItemUtils.isGlideable(stack)) {
            d2 = 1 + ItemEnchantHelper.getLevel(Enchantments.UNBREAKING, stack);
         }
      }

      AtomicInteger atomicInteger = new AtomicInteger(-1);
      AtomicReference atomicReference = new AtomicReference<>(stack);
      AtomicDouble atomicDouble = new AtomicDouble(d2);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> this.evaluateArmorSlot(a, b, equipmentSlot2, d, atomicInteger, atomicReference, atomicDouble);
      InventoryUtils.loopInventory(biFunction, true, false, true, false);
      this.evaluateArmorSlot(-420, Globals.mc.player.inventoryMenu.getCarried(), equipmentSlot2, d, atomicInteger, atomicReference, atomicDouble);
      return atomicInteger.get();
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.piglinNearby = false;
      this.equipmentSlot = null;
   }

   @Override
   public void onEnable() {
      this.piglinNearby = false;
      this.equipmentSlot = null;
   }

   private boolean isGoldArmor(ItemStack stack) {
      if (!stack.is(Items.GOLDEN_HELMET) && !stack.is(Items.GOLDEN_CHESTPLATE) && !stack.is(Items.GOLDEN_LEGGINGS) && !stack.is(Items.GOLDEN_BOOTS)) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundContainerSetSlotPacket) {
         int n = ((ClientboundContainerSetSlotPacket)packet).getSlot();
         if (this.weakHashMap.containsKey(n)) {
            long l = this.weakHashMap.get(n);
            if (System.currentTimeMillis() - l <= j) {
               receive.setCancelled(true);
               return;
            }

            this.weakHashMap.remove(n);
         }
      }
   }

   private void queueSwap(int n, int n2, boolean flag) {
      if (n == -420) {
         this.integerQueue.add(n2);
      } else {
         this.integerQueue.add(n);
         this.integerQueue.add(n2);
         if (!flag) {
            this.integerQueue.add(n);
         }
      }
   }

   public AutoArmor() {
      super("AutoArmor", "Automatically equips your best armor", ModuleCategory.COMBAT);
      this.elytraPriority = new BooleanSetting("ElytraPriority", false).setVisibility(this.elytras::getValue);
      Integer n = 5;
      this.threshold = new NumberSetting<>("Threshold", n, 1, 100);
      this.weakHashMap = new WeakHashMap<>();
      this.integerQueue = new ConcurrentLinkedQueue<>();
      this.piglinNearby = false;
      this.equipmentSlot = null;
      INSTANCE = this;
      this.durability.addSubSettings(new Setting[]{this.threshold});
      this.piglinGold.addSubSettings(new Setting[]{this.range});
      this.registerSettings(this.delay, this.soft, this.inventory, this.bindingCurse, this.elytras, this.elytraPriority, this.blastPriority, this.durability, this.piglinGold);
   }
}
