package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.module.combat.Aura;
import org.rusherhack.client.impl.module.combat.AutoSurround;
import org.rusherhack.client.impl.module.combat.AutoTotem;

import java.util.Comparator;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.GameType;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventBaritoneControl;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.impl.events.game.EventUseItemFinish;
import org.rusherhack.client.impl.events.game.EventReleaseUseItem;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AutoEat extends ToggleableModule {
   private final NumberSetting<Integer> hunger = new NumberSetting<>("Hunger", 14, 0, 19).clampMax().setVisibility(() -> this.mode.getValue() != AutoEatMode.HEALTH);
   private final NumberSetting<Integer> health = new NumberSetting<>("Health", 14, 0, 36).setVisibility(() -> this.mode.getValue() != AutoEatMode.HUNGER);
   private final BooleanSetting goldenApples = new BooleanSetting("GoldenApples", "Use golden apples to refill hunger", false);
   private final BooleanSetting chorus = new BooleanSetting("Chorus", false).setVisibility(() -> this.mode.getValue() != AutoEatMode.HEALTH);
   private final BooleanSetting finish = new BooleanSetting("Finish", "When consuming food, always finish eating even if you no longer need to", false);
   private final BooleanSetting milk = new BooleanSetting("Milk", false);
   public static AutoEat INSTANCE;
   private int swappedInvSlot;
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Return to last held item", true);
   private InteractionHand interactionHand;
   private final BooleanSetting burning = new BooleanSetting("Burning", "Use enchanted golden apples for fire resistance", false);
   public boolean eating;
   private final BooleanSetting untilFull = new BooleanSetting("UntilFull", "Keep eating until health or hunger is completely filled", false);
   private final BooleanSetting pauseBaritone = new BooleanSetting("PauseBaritone", true);
   private final BooleanSetting poisonous = new BooleanSetting("Poisonous", false).setVisibility(() -> this.mode.getValue() != AutoEatMode.HEALTH);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", false);
   private final EnumSetting<AutoEatMode> mode = new EnumSetting<>("Mode", AutoEatMode.HUNGER);
   private int prevHotbarSlot;

   private boolean shouldEatItem(ItemStack stack) {
      Item item = stack.getItem();
      if ((Boolean)this.milk.getValue() && item.equals(Items.MILK_BUCKET)) {
         Iterator it = Globals.mc.player.getActiveEffects().iterator();

         while (it.hasNext()) {
            if (!((MobEffectInstance)it.next()).getEffect().value().isBeneficial()) {
               return true;
            }
         }
      }

      if (stack.has(DataComponents.CONSUMABLE) && stack.has(DataComponents.FOOD) && Globals.mc.player.canEat(stack.get(DataComponents.FOOD).canAlwaysEat())) {
         int n = this.eating && this.untilFull.getValue() ? Math.max(this.health.getValue(), 19) : this.health.getValue();
         int n2 = this.eating && this.untilFull.getValue() ? 19 : Math.min(this.hunger.getValue(), 19);
         if (item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE) {
            if (this.mode.getValue() == AutoEatMode.HEALTH) {
               return false;
            }

            if (Globals.mc.player.getFoodData().getFoodLevel() > n2) {
               return false;
            }

            if (item.equals(Items.CHORUS_FRUIT) && !(Boolean)this.chorus.getValue()) {
               return false;
            }

            if ((Boolean)this.poisonous.getValue()) {
               return true;
            }

            Iterator it2 = stack.get(DataComponents.CONSUMABLE).onConsumeEffects().iterator();

            while (it2.hasNext()) {
               ConsumeEffect consumeEffect;
               if ((consumeEffect = (ConsumeEffect)it2.next()) instanceof ApplyStatusEffectsConsumeEffect) {
                  Iterator it3 = ((ApplyStatusEffectsConsumeEffect)consumeEffect).effects().iterator();

                  while (it3.hasNext()) {
                     if (!((MobEffectInstance)it3.next()).getEffect().value().isBeneficial()) {
                        return false;
                     }
                  }
               }
            }

            return true;
         } else if (item == Items.ENCHANTED_GOLDEN_APPLE
            && (Boolean)this.goldenApples.getValue()
            && (Boolean)this.burning.getValue()
            && Globals.mc.player.isOnFire()
            && !Globals.mc.player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return true;
         } else if (this.mode.getValue() != AutoEatMode.HEALTH && (Boolean)this.goldenApples.getValue() && Globals.mc.player.getFoodData().getFoodLevel() <= n2) {
            return true;
         } else if (this.mode.getValue() != AutoEatMode.HUNGER && Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount() <= n) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean shouldFinishEating(ItemStack stack) {
      return this.finish.getValue()
            && this.interactionHand != null
            && !stack.isEmpty()
            && Globals.mc.player.isUsingItem()
            && ((IMixinLocalPlayer)Globals.mc.player).getUsingItemHand() == this.interactionHand
            && stack.getItem() == Globals.mc.player.getItemInHand(this.interactionHand).getItem()
         ? this.isConsumable(stack)
         : false;
   }

   @Subscribe
   private void onReleaseUseItem(EventReleaseUseItem event) {
      if (this.eating) {
         ItemStack stack;
         if ((stack = Globals.mc.player.getUseItem()).isEmpty() || !this.shouldEatItem(stack) && !this.shouldFinishEating(stack)) {
            this.stopEating();
         } else {
            event.setCancelled(true);
         }
      }
   }

   @Subscribe
   private void onBaritoneControl(EventBaritoneControl event) {
      if (RusherHackClient.BARITONE_LOADED && (Boolean)this.pauseBaritone.getValue() && this.isEating()) {
         event.setCancelled(true);
      }
   }

   private boolean isConsumable(ItemStack stack) {
      return stack.has(DataComponents.CONSUMABLE);
   }

   private int findBestFoodSlot() {
      Predicate<ItemStack> predicate = this::shouldEatItem;
      Comparator<ItemStack> comparator = (a, b) -> Float.compare(this.getFoodScore(a), this.getFoodScore(b));
      if (predicate.test(Globals.mc.player.getOffhandItem())) {
         return 45;
      }

      if (predicate.test(Globals.mc.player.getMainHandItem())) {
         return InventoryUtils.getSelectedHotbarSlot() + 36;
      }

      AtomicReference atomicReference = new AtomicReference();
      AtomicInteger atomicInteger = new AtomicInteger(-1);
      BiFunction<Integer, ItemStack, Boolean> biFunction = (a2, b2) -> {
         ItemStack stack = b2;
         Predicate predicate2 = predicate;
         if (predicate2.test(stack)
            && (
               atomicInteger.get() == -1
                  || comparator.compare(stack, (ItemStack)atomicReference.get()) > 0 && (InventoryMenu.isHotbarSlot(a2) || !InventoryMenu.isHotbarSlot(atomicInteger.get()))
            )) {
            atomicReference.set(stack);
            atomicInteger.set(a2);
         }

         return false;
      };
      boolean flag = (Boolean)this.inventory.getValue();
      InventoryUtils.loopInventory(biFunction, flag, false, true, true);
      return atomicInteger.get();
   }

   private void startEating(int n, InteractionHand hand) {
      AutoEat autoEat;
      if (hand == InteractionHand.MAIN_HAND) {
         if (this.prevHotbarSlot == -1) {
            this.prevHotbarSlot = InventoryUtils.getSelectedHotbarSlot();
         }

         if (InventoryMenu.isHotbarSlot(n)) {
            InventoryUtils.setHotbarSlot(n % 9);
            autoEat = this;
         } else {
            int n2 = n;
            if (Globals.mc.player.hasContainerOpen()) {
               n2 -= 9;
               n2 += ContainerUtils.getMenuSize(Globals.mc.player.containerMenu);
            }

            int n3;
            if ((n3 = InventoryUtils.findItemHotbar(Items.AIR)) == -1) {
               n3 = InventoryUtils.getSelectedHotbarSlot();
               this.swappedInvSlot = n;
            }

            InventoryUtils.swapSlots(n2, n3);
            InventoryUtils.setHotbarSlot(n3);
            autoEat = this;
         }
      } else {
         this.prevHotbarSlot = this.swappedInvSlot = -1;
         autoEat = this;
      }

      if (!autoEat.shouldEatItem(Globals.mc.player.getItemInHand(hand))) {
         if (!(Boolean)this.finish.getValue()) {
            this.stopEating();
         }
      } else {
         Globals.mc.options.keyUse.setDown(false);
         this.eating = true;
         this.interactionHand = hand;
         if (Globals.mc.player.getUseItem().isEmpty() || ((IMixinLocalPlayer)Globals.mc.player).getUsingItemHand() != hand) {
            InteractionResult interactionResult;
            if ((interactionResult = Globals.mc.gameMode.useItem(Globals.mc.player, hand)) instanceof Success) {
               Success success;
               if ((success = (Success)interactionResult).swingSource() == SwingSource.CLIENT) {
                  Globals.mc.player.swing(hand);
               }

               Globals.mc.gameRenderer.itemInHandRenderer.itemUsed(hand);
            }

            Globals.mc.player.startUsingItem(hand);
         }
      }
   }

   @Subscribe(priority = -50)
   private void onUpdate(EventUpdate event) {
      if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive() && Aura.INSTANCE.getTarget() == null) {
         if (Globals.mc.gameMode.getPlayerMode() == GameType.SURVIVAL) {
            if (this.eating) {
               if (this.interactionHand == null) {
                  this.stopEating();
                  return;
               }

               ItemStack stack = Globals.mc.player.getItemInHand(this.interactionHand);
               if (!this.shouldEatItem(stack)) {
                  if (this.shouldFinishEating(stack)) {
                     return;
                  }

                  this.stopEating();
                  return;
               }

               this.startEating(InventoryUtils.hotbarToInvSlot(InventoryUtils.getSelectedHotbarSlot()), this.interactionHand);
            }

            int n;
            if ((n = this.findBestFoodSlot()) != -1) {
               this.startEating(n, n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            } else {
               if (this.eating) {
                  this.stopEating();
               }
            }
         }
      } else {
         this.prevHotbarSlot = this.swappedInvSlot = -1;
         this.stopEating();
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe(stage = Stage.POST)
   private void onUseItemFinish(EventUseItemFinish event) {
      if (event.getLivingEntity().equals(Globals.mc.player) && this.eating) {
         ItemStack stack = event.getItemStack();
         Item item = event.getItemStack().getItem();
         if (this.isConsumable(stack)) {
            if (!(Boolean)this.untilFull.getValue()) {
               this.stopEating();
            } else {
               boolean flag = !(this.mode.getValue() == AutoEatMode.HUNGER || item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE);

               boolean flag2 = flag;
               if (this.mode.getValue() != AutoEatMode.HEALTH) {
                  flag = true;
               } else {
                  flag = false;
               }

               boolean flag3 = flag;
               if (Globals.mc.player.getHealth() >= 20.0F) {
                  flag = true;
               } else {
                  flag = false;
               }

               boolean flag4 = flag;
               if (Globals.mc.player.getFoodData().getFoodLevel() >= 20) {
                  flag = true;
               } else {
                  flag = false;
               }

               boolean flag5 = flag;
               if ((!flag2 || flag4) && (!flag3 || flag5)) {
                  this.stopEating();
                  return;
               }
            }
         }
      }
   }

   private float getFoodScore(ItemStack stack) {
      FoodProperties foodProperties;
      return (foodProperties = stack.get(DataComponents.FOOD)) == null ? -1.0F : foodProperties.nutrition() * foodProperties.saturation();
   }

   public boolean isEating() {
      return this.isEatingActive(false);
   }

   private void stopEating() {
      if (Globals.mc.player != null) {
         ItemStack stack;
         boolean flag = !(stack = Globals.mc.player.getUseItem()).isEmpty() && Globals.mc.player.isHolding(stack.getItem());

         if (flag) {
            Globals.mc.player.releaseUsingItem();
         }

         if ((Boolean)this.returnSetting.getValue() && this.prevHotbarSlot != -1) {
            AutoEat autoEat;
            if (this.swappedInvSlot != -1) {
               int n = this.swappedInvSlot;
               if (Globals.mc.player.hasContainerOpen()) {
                  n -= 9;
                  n += ContainerUtils.getMenuSize(Globals.mc.player.containerMenu);
               }

               InventoryUtils.swapSlots(n, this.prevHotbarSlot);
               autoEat = this;
            } else {
               autoEat = this;
               InventoryUtils.setHotbarSlot(this.prevHotbarSlot);
            }

            autoEat.prevHotbarSlot = this.swappedInvSlot = -1;
         }
      }

      this.eating = false;
      this.interactionHand = null;
   }

   public boolean isEatingActive(boolean flag) {
      if ((!this.isToggled() || !this.eating) && (flag || !Globals.mc.player.isUsingItem() || !this.isConsumable(Globals.mc.player.getUseItem()))) {
         return false;
      }

      return true;
   }

   @Override
   public void onEnable() {
      this.eating = false;
      this.interactionHand = null;
      this.prevHotbarSlot = this.swappedInvSlot = -1;
   }

   public AutoEat() {
      super("AutoEat", "Automatically eat when you are hungry", ModuleCategory.PLAYER);
      this.prevHotbarSlot = -1;
      this.swappedInvSlot = -1;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", () -> {
         return this.isEatingActive(true);
      });
      this.goldenApples.addSubSettings(new Setting[]{this.burning});
      this.registerSettings(this.mode, this.hunger, this.health, this.untilFull, this.returnSetting, this.inventory, this.finish, this.milk, this.goldenApples, this.chorus, this.poisonous);
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.pauseBaritone});
      }
   }

   @Override
   public void onDisable() {
      this.stopEating();
   }
}
