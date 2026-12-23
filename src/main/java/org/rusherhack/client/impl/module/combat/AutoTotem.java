package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.module.player.AutoEat;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.bind.key.GLFWKey;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.bind.key.MouseKey;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoTotem extends ToggleableModule {
   private final BooleanSetting lethalCrystal = new BooleanSetting("LethalCrystal", false);
   private final NumberSetting<Integer> fallDistance = new NumberSetting<>("FallDistance", 20, 0, 20);
   private final BindSetting keyHeld = new BindSetting("KeyHeld", NullKey.INSTANCE);
   private final Timer timer = new Timer();
   private final BooleanSetting hotbarPriority = new BooleanSetting("HotbarPriority", false);
   private final BooleanSetting autoBlock = new BooleanSetting("AutoBlock", "Automatically blocks using your shield", true).setVisibility(() -> this.alternateItem.getValue() == AutoTotemAlternateItem.SHIELD);
   public static AutoTotem INSTANCE;
   private boolean alternateToggled;
   private final BooleanSetting whileEating = new BooleanSetting("WhileEating", true).setVisibility(() -> !(Boolean)this.stopEating.getValue());
   private final BooleanSetting swordUse = new BooleanSetting("SwordUse", true).setVisibility(() -> this.alternateItem.getValue().item.getDefaultInstance().has(DataComponents.FOOD));
   private final BooleanSetting totemWhen = new BooleanSetting("TotemWhen", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private boolean shouldHoldUse;
   private final BooleanSetting nonFullArmor = new BooleanSetting("NonFullArmor", true);
   private final BooleanSetting stopMotion = new BooleanSetting("StopMotion", false);
   private final BooleanSetting toggle = new BooleanSetting("Toggle", true).onChange(a -> this.alternateToggled = false);
   private final Queue<Runnable> runnableQueue;
   private final EnumSetting<AutoTotemAlternateItem> alternateItem = new EnumSetting<>("AlternateItem", AutoTotemAlternateItem.CRYSTAL);
   private final BooleanSetting soft = new BooleanSetting("Soft", false);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", true);
   private final BooleanSetting onlyInExplosionRange = new BooleanSetting("OnlyInExplosionRange", "Only block your shield near an explosion", true);
   private final BooleanSetting absorptionCheck = new BooleanSetting("AbsorptionCheck", true).setVisibility(() -> this.mode.getValue().equals(AutoTotemMode.HEALTH));
   private int eatPauseTicks;
   private final BooleanSetting containers = new BooleanSetting("Containers", true);
   private final EnumSetting<AutoTotemMode> mode = new EnumSetting<>("Mode", AutoTotemMode.NORMAL);
   private int totemCount;
   private final NumberSetting<Integer> health = new NumberSetting<>("Health", 8, 0, 20).setVisibility(() -> this.mode.getValue().equals(AutoTotemMode.HEALTH));
   private final BooleanSetting stopEating = new BooleanSetting("StopEating", true);
   private final BooleanSetting requiresAutoCrystal = new BooleanSetting("RequiresAutoCrystal", false);
   private final BooleanSetting alternateWhen = new BooleanSetting("AlternateWhen", false);

   private boolean shouldUseAlternate() {
      if (this.mode.getValue() == AutoTotemMode.HEALTH
         && Globals.mc.player.getHealth() + (this.absorptionCheck.getValue() ? Globals.mc.player.getAbsorptionAmount() : 0.0F) <= this.health.getValue().intValue()) {
         return false;
      }

      if ((Boolean)this.totemWhen.getValue()) {
         if (this.fallDistance.getValue() != 0 && PlayerUtils.getFallDistance() >= this.fallDistance.getValue().intValue()) {
            return false;
         }

         if ((Boolean)this.nonFullArmor.getValue()) {
            Iterator it = PlayerUtils.getArmorStacks().iterator();

            while (it.hasNext()) {
               ItemStack stack;
               if ((stack = (ItemStack)it.next()).isEmpty() || ItemUtils.isElytra(stack)) {
                  return false;
               }
            }
         }

         if ((Boolean)this.lethalCrystal.getValue()) {
            Iterator it2 = WorldUtils.getEntities().iterator();

            while (it2.hasNext()) {
               Entity entity;
               if ((entity = (Entity)it2.next()) instanceof EndCrystal) {
                  EndCrystal endCrystal;
                  EndCrystal endCrystal2 = endCrystal = (EndCrystal)entity;
                  if (ExplosionDamageHelper.calculateCrystalDamage(endCrystal2, Globals.mc.player, true, 0) >= Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount()) {
                     return false;
                  }
               }
            }
         }
      }

      if ((Boolean)this.alternateWhen.getValue()) {
         if ((Boolean)this.requiresAutoCrystal.getValue() && !AutoCrystal.INSTANCE.isToggled()) {
            return false;
         }

         boolean flag = !(!InteractionHelper.canUseItem(Globals.mc.player.getMainHandItem(), Globals.mc.hitResult)
            && !InteractionHelper.canUseItem(Globals.mc.player.getOffhandItem(), Globals.mc.hitResult));

         boolean flag2 = flag;
         boolean flag3 = this.alternateItem.getValue().item.getDefaultInstance().has(DataComponents.FOOD);
         if ((Boolean)this.swordUse.getValue() && Globals.mc.options.keyUse.isDown() && flag3 && ItemUtils.isSword(Globals.mc.player.getMainHandItem())) {
            boolean flag4 = !flag2;

            this.shouldHoldUse = flag4;
            return this.shouldHoldUse;
         } else {
            if ((Boolean)this.toggle.getValue()) {
               flag = this.alternateToggled;
            } else if (((IKey)this.keyHeld.getValue()).isKeyDown() && Globals.mc.screen == null) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag5 = flag;
            if (flag5 && !(Boolean)this.toggle.getValue() && flag3) {
               boolean flag6 = !flag2;

               this.shouldHoldUse = flag6;
            }

            boolean flag7 = false;
            Object obj;
            if ((obj = this.keyHeld.getValue()) instanceof GLFWKey) {
               GLFWKey glfwKey = (GLFWKey)obj;
               KeyEvent keyEvent = new KeyEvent(glfwKey.getKeyCode(), glfwKey.getScanCode(), -1);
               MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(0.0, 0.0, new MouseButtonInfo(glfwKey.getKeyCode(), -1));
               if (!Globals.mc.options.keyUse.matches(keyEvent) && !Globals.mc.options.keyUse.matchesMouse(mouseButtonEvent)) {
                  flag = false;
               } else {
                  flag = true;
               }

               flag7 = flag;
            }

            if (!flag5 || flag2 && flag7) {
               return false;
            }

            return true;
         }
      } else if (this.mode.getValue() == AutoTotemMode.HEALTH) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onPlayerRespawn(EventPlayerRespawn event) {
      if (event.getPlayer().equals(Globals.mc.player) && Globals.mc.player.hasContainerOpen()) {
         Globals.mc.player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
      }
   }

   public AutoTotem() {
      super("AutoTotem", "Automatically places a totem in your offhand", ModuleCategory.COMBAT);
      this.runnableQueue = new ConcurrentLinkedQueue<>();
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", this::isActive);
      this.absorptionCheck.setHidden(true);
      this.inventory.setHidden(true);
      this.containers.setHidden(true);
      this.soft.setHidden(true);
      this.autoBlock.addSubSettings(new Setting[]{this.onlyInExplosionRange});
      this.alternateWhen.addSubSettings(this.requiresAutoCrystal, this.swordUse, this.keyHeld);
      this.keyHeld.addSubSettings(new Setting[]{this.toggle});
      this.totemWhen.addSubSettings(this.fallDistance, this.nonFullArmor, this.lethalCrystal);
      this.registerSettings(this.mode, this.health, this.absorptionCheck, this.alternateItem, this.autoBlock, this.alternateWhen, this.totemWhen, this.hotbarPriority, this.inventory, this.containers, this.delay, this.soft, this.stopMotion, this.stopEating, this.whileEating);
   }

   @Subscribe(priority = 50)
   private void onUpdate(EventUpdate event) {
      this.totemCount = InventoryUtils.getItemCount(Items.TOTEM_OF_UNDYING, false, true);
      if (this.eatPauseTicks > 0) {
         this.runnableQueue.clear();
         this.timer.reset();
         this.eatPauseTicks--;
      } else {
         if (!this.isActive()) {
            if ((Boolean)this.soft.getValue() && !Globals.mc.player.getOffhandItem().isEmpty() || Globals.mc.player.isCreative()) {
               return;
            }

            if (Globals.mc.screen instanceof ContainerScreen && !(Boolean)this.inventory.getValue()) {
               return;
            }

            if (!(Boolean)this.containers.getValue() && !(Globals.mc.screen instanceof InventoryScreen) && Globals.mc.screen instanceof AbstractContainerScreen) {
               return;
            }

            Item item = this.shouldUseAlternate() ? this.alternateItem.getValue().item : Items.TOTEM_OF_UNDYING;
            if (Globals.mc.player.getOffhandItem().is(item)) {
               return;
            }

            int n;
            if ((n = InventoryUtils.findItem(item, (Boolean)this.hotbarPriority.getValue(), false)) != -1) {
               AutoTotem autoTotem;
               label74: {
                  if (AutoEat.INSTANCE.isEating()) {
                     if ((Boolean)this.stopEating.getValue()) {
                        AutoEat.INSTANCE.eating = false;
                        Globals.mc.options.keyUse.setDown(false);
                        autoTotem = this;
                        break label74;
                     }

                     if (!(Boolean)this.whileEating.getValue()) {
                        this.eatPauseTicks = 10;
                        return;
                     }
                  }

                  autoTotem = this;
               }

               autoTotem.runnableQueue.offer(() -> {
                  int n2 = n;
                  int n3 = n2;
                  if (Globals.mc.player.hasContainerOpen()) {
                     n3 -= 9;
                     n3 += ContainerUtils.getMenuSize(Globals.mc.player.containerMenu);
                  }

                  InventoryUtils.swapSlots(n3, 40);
               });
            }
         }

         boolean flag;
         boolean flag2 = flag = this.isActive();

         Runnable task;
         while (flag2 && this.timer.ticksPassed(this.delay.getValue()) && (task = this.runnableQueue.poll()) != null) {
            flag2 = flag;
            task.run();
            this.timer.reset();
         }

         if (flag && !this.isActive()) {
            if (!(Globals.mc.screen instanceof AbstractContainerScreen)) {
               Globals.mc.player.connection.send(new ServerboundContainerClosePacket(Globals.mc.player.containerMenu.containerId));
            }

            if (!Globals.mc.options.keyUse.isDown() && this.shouldHoldUse) {
               Globals.mc.options.keyUse.setDown(true);
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.totemCount);
   }

   @Subscribe
   private void onKeyboard(EventKeyboard event) {
      int action = event.getAction();
      Object obj;
      if (action == 1 && (obj = this.keyHeld.getValue()) instanceof KeyboardKey) {
         KeyboardKey keyboardKey = (KeyboardKey)obj;
         if (event.getKey() == keyboardKey.getKeyCode()) {
            boolean flag = !this.alternateToggled;

            this.alternateToggled = flag;
         }
      }
   }

   @Subscribe(priority = -1337)
   private void onMove(EventMove event) {
      if ((Boolean)this.stopMotion.getValue() && !this.runnableQueue.isEmpty()) {
         event.setMotion(0.0, Math.min(event.getY(), 0.0), 0.0);
      }
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      switch (key.getAction()) {
         case 0:
            this.shouldHoldUse = false;
            break;
         case 1:
            Object obj;
            if ((obj = this.keyHeld.getValue()) instanceof MouseKey) {
               MouseKey mouseKey = (MouseKey)obj;
               if (key.getButton() == mouseKey.getKeyCode()) {
                  boolean flag = !this.alternateToggled;

                  this.alternateToggled = flag;
                  return;
               }
            }
      }
   }

   @Override
   public void onDisable() {
      this.alternateToggled = false;
   }

   public boolean isActive() {
      if (this.isToggled() && !this.runnableQueue.isEmpty()) {
         return true;
      } else {
         return false;
      }
   }

   private boolean shouldAutoBlock() {
      if (!(Boolean)this.autoBlock.getValue()
         || Globals.mc.player.isUsingItem()
         || Globals.mc.player.getCooldowns().isOnCooldown(Globals.mc.player.getOffhandItem())) {
         return false;
      }

      if (!(Boolean)this.onlyInExplosionRange.getValue()) {
         return true;
      }

      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         Entity entity;
         if ((entity = (Entity)it.next()) instanceof EndCrystal) {
            EndCrystal endCrystal = (EndCrystal)entity;
            if (Globals.mc.player.distanceTo(endCrystal) <= 12.0F) {
               return true;
            }
         }

         if (entity instanceof PrimedTnt primedTnt && Globals.mc.player.distanceTo(primedTnt) <= 8.0F) {
            return true;
         }

         if (entity instanceof Creeper creeper && Globals.mc.player.distanceTo(creeper) <= (creeper.isPowered() ? 12 : 6)) {
            return true;
         }
      }

      if (!Dimension.OVERWORLD.isLoaded()) {
         Iterator it2 = WorldUtils.getBlockEntities(false).iterator();

         while (it2.hasNext()) {
            BlockEntity blockEntity;
            BedBlockEntity bedBlockEntity;
            if ((blockEntity = (BlockEntity)it2.next()) instanceof BedBlockEntity && RotationHelper.distanceToPlayer((bedBlockEntity = (BedBlockEntity)blockEntity).getBlockPos()) <= 10.0F) {
               return true;
            }
         }
      }

      if (!Dimension.NETHER.isLoaded()) {
         for (BlockPos pos : WorldUtils.getSphere(Globals.mc.player.blockPosition(), 10.0F)) {
            if (Globals.mc.level.getBlockState(pos).is(Blocks.RESPAWN_ANCHOR)) {
               return true;
            }
         }
      }

      return false;
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onShieldUpdate(EventPlayerUpdate event) {
      if (this.alternateItem.getValue() == AutoTotemAlternateItem.SHIELD && Globals.mc.player.getOffhandItem().is(Items.SHIELD) && this.shouldAutoBlock()) {
         Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.OFF_HAND);
      }
   }
}
