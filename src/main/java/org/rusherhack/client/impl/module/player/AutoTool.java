package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.module.combat.Aura;
import org.rusherhack.client.impl.module.combat.AutoTotem;

import com.google.common.util.concurrent.AtomicDouble;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.impl.events.game.EventBlockAttack;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoTool extends ToggleableModule {
   private int targetSlot;
   private float lastDestroyProgress;
   private boolean swapped;
   private final NumberSetting<Integer> minDurability = new NumberSetting<>("MinDurability", 1, 0, 100);
   public final BooleanSetting mining = new BooleanSetting("Mining", true);
   private final Timer timer = new Timer();
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Swap back to the previous item", true);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", "Pull tools out of the inventory", true);
   private final BooleanSetting durabilityPriority = new BooleanSetting("DurabilityPriority", "Always use the lowest durability tool", false);
   private final BooleanSetting disableShields = new BooleanSetting("DisableShields", "Use an axe to disable the targets shield", true);
   private final BooleanSetting attacking = new BooleanSetting("Attacking", true);
   private final EnumSetting<AutoToolPrefer> prefer = new EnumSetting<>("Prefer", "Which enchant to prioritize for blocks benefit from both", AutoToolPrefer.FORTUNE);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   public static AutoTool INSTANCE;
   private int prevHotbarSlot;
   private final BooleanSetting requireAura = new BooleanSetting("RequireAura", false);

   public static void swapAndClose(int n, int n2) {
      Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, n2, ClickType.SWAP, Globals.mc.player);
      Globals.mc.gameMode.tick();
      if (!(Globals.mc.screen instanceof AbstractContainerScreen)) {
         Globals.mc.player.connection.send(new ServerboundContainerClosePacket(Globals.mc.player.containerMenu.containerId));
      }
   }

   @Override
   public void setToggled(boolean flag) {
      super.setToggled(flag);
      BaritonePathHelper.baritoneController.setAssumeExternalAutoTool(flag);
   }

   private int findBestToolForBlock(BlockPos pos) {
      BlockState state;
      return (state = Globals.mc.level.getBlockState(pos)).isAir() ? -1 : this.findBestTool(state);
   }

   private boolean hasEnoughDurability(ItemStack stack) {
      if (!stack.isEmpty() && stack.getMaxDamage() != 0) {
         if ((int)(ItemUtils.getDurability(stack) * 100.0F) > this.minDurability.getValue()) {
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public double getAttackDamage(ItemStack stack, LivingEntity living) {
      double d = Globals.mc.player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);

      for (Iterator it = ItemUtils.getAttributeModifiers(stack, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND).iterator();
         it.hasNext();
         
      ) {
         AttributeModifier attributeModifier = (AttributeModifier)it.next();
         d += attributeModifier.amount();
      }

      return ItemEnchantHelper.calculateAttackDamage(stack, living, (float)d);
   }

   public float getBreakSpeed(ItemStack stack, BlockState state) {
      int n;
      float f;
      if ((f = stack.getDestroySpeed(state)) > 1.0F && !stack.isEmpty() && (n = ItemEnchantHelper.getLevel(Enchantments.EFFICIENCY, stack)) > 0) {
         int n2 = n * n;
         f += n2 + 1;
      }

      return f / (state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state) ? 100.0F : 30.0F);
   }

   public AutoTool() {
      super("AutoTool", "Automatically switch to the best tool", ModuleCategory.PLAYER);
      this.prevHotbarSlot = -1;
      this.targetSlot = -1;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "delayTimer", () -> this.timer);
      this.attacking.addSubSettings(this.disableShields, this.requireAura);
      this.mining.addSubSettings(this.prefer, this.durabilityPriority);
      this.registerSettings(this.attacking, this.mining, this.returnSetting, this.inventory, this.minDurability, this.delay);
   }

   @Subscribe
   public void onInteract(EventInteract event) {
      Entity entity;
      if ((Boolean)this.attacking.getValue() && event.getAction() == EventInteract$Action.ATTACK && (entity = event.getTargetEntity()) instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)entity;
         if (!AutoEat.INSTANCE.isEating() && !AutoTotem.INSTANCE.isActive()) {
            if (!(Boolean)this.requireAura.getValue() || Aura.INSTANCE.getTarget() != null) {
               if (!this.timer.ticksPassed(this.delay.getValue())) {
                  if (this.swapped) {
                     this.timer.reset();
                  }
               } else {
                  int n;
                  if ((n = this.findBestWeapon(living)) == -1) {
                     int n2;
                     label57: {
                        int n3;
                        if (!this.hasEnoughDurability(Globals.mc.player.getMainHandItem())) {
                           for (n3 = 44; n3 >= (this.inventory.getValue() ? 9 : 36); n3--) {
                              ItemStack stack;
                              if ((stack = Globals.mc.player.inventoryMenu.getSlot(n3).getItem()).isEmpty() || this.hasEnoughDurability(stack)) {
                                 n2 = n = n3;
                                 break label57;
                              }
                           }
                        }

                        n2 = n;
                     }

                     if (n2 == -1) {
                        return;
                     }
                  }

                  AutoTool autoTool;
                  if (n >= 36) {
                     InventoryUtils.setHotbarSlot(n % 9);
                     autoTool = this;
                  } else {
                     autoTool = this;
                     swapAndClose(this.targetSlot = n, InventoryUtils.getSelectedHotbarSlot());
                  }

                  autoTool.swapped = true;
                  this.timer.reset();
               }
            }
         }
      }
   }

   private double getWeaponScore(ItemStack stack, LivingEntity living) {
      double d = this.getAttackDamage(stack, living);
      double d2 = this.getAttackSpeed(stack);
      double d3 = d * d2;
      if ((Boolean)this.disableShields.getValue() && living.isBlocking() && ItemUtils.isAxe(stack)) {
         d3 *= 10.0;
      }

      return d3;
   }

   private int findBestWeapon(LivingEntity living) {
      AtomicDouble atomicDouble = new AtomicDouble(this.getWeaponScore(Globals.mc.player.getMainHandItem(), living));
      AtomicInteger atomicInteger = new AtomicInteger(-1);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         if (!this.hasEnoughDurability(b)) {
            return false;
         }

         double d;
         if ((d = this.getWeaponScore(b, living)) > atomicDouble.get()) {
            atomicDouble.set(d);
            atomicInteger.set(a);
         }

         return false;
      };
      boolean flag = (Boolean)this.inventory.getValue();
      InventoryUtils.loopInventory(biFunction, flag, false, true, true);
      return atomicInteger.get();
   }

   @Subscribe(priority = -1)
   private void onUpdate(EventUpdate event) {
      if (!AutoEat.INSTANCE.isEating() && !AutoTotem.INSTANCE.isActive()) {
         boolean flag = !(!(Boolean)this.mining.getValue()
            || !Globals.mc.gameMode.isDestroying() && ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() == this.lastDestroyProgress);

         boolean flag2 = (boolean)flag;
         this.lastDestroyProgress = ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress();
         if (flag2) {
            BlockPos pos = ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyBlockPos();
            int n;
            if ((n = this.findBestToolForBlock(pos)) == -1) {
               int n2;
               label72: {
                  int n3;
                  if (!this.hasEnoughDurability(Globals.mc.player.getMainHandItem())) {
                     for (n3 = 44; n3 >= (this.inventory.getValue() ? 9 : 36); n3--) {
                        ItemStack stack;
                        if ((stack = Globals.mc.player.inventoryMenu.getSlot(n3).getItem()).isEmpty() || this.hasEnoughDurability(stack)) {
                           n2 = n = n3;
                           break label72;
                        }
                     }
                  }

                  n2 = n;
               }

               if (n2 == -1) {
                  this.timer.reset();
                  return;
               }
            }

            if (this.timer.ticksPassed(this.delay.getValue())) {
               AutoTool autoTool;
               if (n >= 36) {
                  InventoryUtils.setHotbarSlot(n % 9);
                  autoTool = this;
               } else {
                  autoTool = this;
                  swapAndClose(this.targetSlot = n, InventoryUtils.getSelectedHotbarSlot());
               }

               autoTool.swapped = true;
               this.timer.reset();
            }
         } else {
            if ((Boolean)this.returnSetting.getValue()) {
               if (!this.swapped) {
                  this.prevHotbarSlot = InventoryUtils.getSelectedHotbarSlot();
                  this.targetSlot = -1;
                  return;
               }

               if (!this.timer.ticksPassed(this.delay.getValue()) || Globals.mc.options.keyAttack.isDown() || Aura.INSTANCE.getTarget() != null) {
                  return;
               }

               if (this.targetSlot != -1) {
                  int n4 = this.targetSlot;
                  if (Globals.mc.player.hasContainerOpen()) {
                     n4 += -9 + ContainerUtils.getMenuSize(ContainerUtils.getContainerMenu());
                  }

                  swapAndClose(n4, InventoryUtils.getSelectedHotbarSlot());
                  this.timer.reset();
                  this.swapped = false;
                  return;
               }

               if (this.prevHotbarSlot != -1) {
                  int n5 = 3 >> 2;
                  InventoryUtils.setHotbarSlot(this.prevHotbarSlot);
                  this.timer.reset();
                  this.swapped = (n5 != 0);
                  return;
               }
            } else {
               this.targetSlot = this.prevHotbarSlot = -1;
               this.swapped = false;
            }
         }
      }
   }

   public double getAttackSpeed(ItemStack stack) {
      double d = Globals.mc.player.getAttributeBaseValue(Attributes.ATTACK_SPEED);

      for (Iterator it = ItemUtils.getAttributeModifiers(stack, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND).iterator();
         it.hasNext();
         
      ) {
         AttributeModifier attributeModifier = (AttributeModifier)it.next();
         d += attributeModifier.amount();
      }

      return d;
   }

   @Subscribe
   private void onBlockAttack(EventBlockAttack event) {
      if ((Boolean)this.mining.getValue() && Globals.mc.level != null && event.getBlockPos() != null) {
         if (!AutoEat.INSTANCE.isEating() && !AutoTotem.INSTANCE.isActive()) {
            BlockPos pos = event.getBlockPos();
            int n;
            if ((n = this.findBestToolForBlock(pos)) == -1) {
               int n2;
               label49: {
                  int n3;
                  if (!this.hasEnoughDurability(Globals.mc.player.getMainHandItem())) {
                     for (n3 = 44; n3 >= (this.inventory.getValue() ? 9 : 36); n3--) {
                        ItemStack stack;
                        if ((stack = Globals.mc.player.inventoryMenu.getSlot(n3).getItem()).isEmpty() || this.hasEnoughDurability(stack)) {
                           n2 = n = n3;
                           break label49;
                        }
                     }
                  }

                  n2 = n;
               }

               if (n2 == -1) {
                  this.timer.reset();
                  return;
               }
            }

            if (this.timer.ticksPassed(this.delay.getValue())) {
               AutoTool autoTool;
               if (n >= 36) {
                  InventoryUtils.setHotbarSlot(n % 9);
                  autoTool = this;
               } else {
                  autoTool = this;
                  swapAndClose(this.targetSlot = n, InventoryUtils.getSelectedHotbarSlot());
               }

               autoTool.swapped = true;
               this.timer.reset();
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.swapped = false;
   }

   public int findBestTool(BlockState state) {
      float f = this.hasEnoughDurability(Globals.mc.player.getMainHandItem()) ? this.getBreakSpeed(Globals.mc.player.getMainHandItem(), state) * 1.01F : 0.0F;
      AtomicDouble atomicDouble = new AtomicDouble(f);
      AtomicInteger atomicInteger = new AtomicInteger(0);
      AtomicInteger atomicInteger2 = new AtomicInteger(-1);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
         if (!this.hasEnoughDurability(b)) {
            return false;
         }

         float f2 = this.getBreakSpeed(b, state);
         boolean flag = ItemEnchantHelper.getLevel(Enchantments.SILK_TOUCH, b) > 0;

         boolean flag2 = flag;
         if (ItemEnchantHelper.getLevel(Enchantments.FORTUNE, b) > 0) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag3 = flag;
         boolean flag4 = InteractionHelper.shouldSilkTouch(state, b);
         boolean flag5 = InteractionHelper.shouldFortune(state, b);
         ItemStack stack;
         if (flag3 && flag5 && this.prefer.getValue() == AutoToolPrefer.FORTUNE) {
            f2 *= 3.0F;
            stack = b;
         } else if (flag2 && flag4 && this.prefer.getValue() == AutoToolPrefer.SILKTOUCH) {
            f2 *= 3.0F;
            stack = b;
         } else {
            if (!flag2 && this.prefer.getValue() != AutoToolPrefer.SILKTOUCH) {
               f2 *= 1.01F;
            }

            stack = b;
         }

         int n = stack.getMaxDamage() - b.getDamageValue();
         if (f2 > atomicDouble.get() || (Boolean)this.durabilityPriority.getValue() && f2 == atomicDouble.doubleValue() && atomicInteger.get() > 0 && (n == 0 || n > atomicInteger.get())) {
            atomicDouble.set(f2);
            atomicInteger.set(n);
            atomicInteger2.set(a);
         }

         return false;
      };
      boolean flag6 = (Boolean)this.inventory.getValue();
      InventoryUtils.loopInventory(biFunction, flag6, false, true, true);
      return atomicInteger2.get();
   }
}
