package org.rusherhack.client.impl.module.player;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.Cat;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.packet.IMixinClientboundEntityEventPacket;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoBreed extends ToggleableModule {
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting silent = new BooleanSetting("Silent", "Switch server side only", false);
   private final Timer timer = new Timer();
   private final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "Automatically switches to breeding items", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private int previousSlot;
   private Animal animal;
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   private final Int2LongMap bredEntities;
   private final Int2LongMap attemptedEntities;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 1.0F, 6.0F);

   private boolean isInLoveOrCooldown(Animal animal2) {
      if (this.bredEntities.containsKey(animal2.getId())) {
         if (System.currentTimeMillis() - this.bredEntities.get(animal2.getId()) < 301000L) {
            return true;
         } else {
            return false;
         }
      } else {
         return animal2.isInLove();
      }
   }

   public AutoBreed() {
      super("AutoBreed", "Automatically breed nearby animals", ModuleCategory.PLAYER);
      this.bredEntities = new Int2LongOpenHashMap();
      this.attemptedEntities = new Int2LongOpenHashMap();
      this.autoSwitch.addSubSettings(this.silent, this.returnSetting);
      this.registerSettings(this.autoSwitch, this.delay, this.range, this.rotate);
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.bredEntities.clear();
      this.attemptedEntities.clear();
      this.animal = null;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.findTarget();
      if (this.animal == null) {
         if ((Boolean)this.returnSetting.getValue() && this.previousSlot != -1) {
            InventoryUtils.setHotbarSlot(this.previousSlot);
            this.previousSlot = -1;
         }
      } else {
         int n;
         if ((n = this.findFoodSlot(this.animal)) >= 36 && ((Boolean)this.autoSwitch.getValue() || n == InventoryUtils.getSelectedHotbarSlot() + 36 || n == 45)) {
            if ((Boolean)this.rotate.getValue()) {
               RusherHackAPI.getRotationManager().updateRotation(this.animal);
               if (!RusherHackAPI.getRotationManager().isLookingAt(this.animal)) {
                  return;
               }
            }

            if (this.timer.ticksPassed(this.delay.getValue())) {
               this.timer.reset();
               InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
               if (this.previousSlot == -1) {
                  this.previousSlot = InventoryUtils.getSelectedHotbarSlot();
               }

               if (hand == InteractionHand.MAIN_HAND) {
                  InventoryUtils.setHotbarSlot(n % 9);
               }

               InteractionHelper.interactEntity(this.animal, hand);
               if (hand == InteractionHand.MAIN_HAND && (Boolean)this.silent.getValue()) {
                  InventoryUtils.setHotbarSlot(this.previousSlot);
               }

               this.attemptedEntities.put(this.animal.getId(), System.currentTimeMillis());
               this.animal = null;
            }
         }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      ClientboundEntityEventPacket packet2;
      if ((packet = receive.getPacket()) instanceof ClientboundEntityEventPacket && (packet2 = (ClientboundEntityEventPacket)packet).getEventId() == 18) {
         int n = ((IMixinClientboundEntityEventPacket)packet2).getEntityId();
         this.bredEntities.put(n, System.currentTimeMillis());
         this.attemptedEntities.remove(n);
      }
   }

   private void findTarget() {
      if (this.animal != null) {
         if (!(RaycastHelper.getDistanceToEntity(this.animal) > this.range.getValue()) && this.canBreed(this.animal)) {
            return;
         }

         this.animal = null;
      }

      HashMap map = new HashMap();
      Iterator it = WorldUtils.getEntitiesSorted(Globals.mc.player).iterator();

      HashMap map2;
      label77:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            Entity entity;
            if (!((entity = (Entity)it.next()) instanceof Animal)) {
               continue label77;
            }

            Animal animal2 = (Animal)entity;
            float f;
            if ((f = RaycastHelper.getDistanceToEntity(entity)) > 12.0F) {
               map2 = map;
               break label77;
            }

            boolean flag = this.isInLoveOrCooldown(animal2);
            if (!(f > this.range.getValue()) || flag) {
               if (flag || this.canBreed(animal2)) {
                  ((List<Animal>)map.computeIfAbsent(animal2.getType(), a -> new ArrayList<Animal>())).add(animal2);
               }
               continue label77;
            }
         }

         map2 = map;
         break;
      }

      for (List list : (Iterable<List>)map2.values()) {
         ArrayList list2 = new ArrayList();
         int n = 0;

         for (Animal animal3 : (Iterable<Animal>)list) {
            if (this.isInLoveOrCooldown(animal3)) {
               n++;
            } else {
               list2.add(animal3);
            }
         }

         if (n % 2 == 0 && list2.size() >= 2 || n % 2 != 0 && !list2.isEmpty()) {
            this.animal = (Animal)list2.getFirst();
            return;
         }
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      int n = remove.getEntity().getId();
      this.bredEntities.remove(n);
      this.attemptedEntities.remove(n);
   }

   private boolean canBreed(Animal animal2) {
      if (!animal2.canFallInLove() || animal2.isBaby()) {
         return false;
      } else if (animal2 instanceof Cat && !((Cat)animal2).isTame()) {
         return false;
      } else if (this.isInLoveOrCooldown(animal2)) {
         return false;
      } else if (this.attemptedEntities.containsKey(animal2.getId()) && System.currentTimeMillis() - this.attemptedEntities.get(animal2.getId()) < 5000L) {
         return false;
      } else if (this.findFoodSlot(animal2) >= 36) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.bredEntities.int2LongEntrySet().removeIf(a -> {
         if (System.currentTimeMillis() - a.getLongValue() > 301000L) {
            return true;
         } else {
            return false;
         }
      });
      this.attemptedEntities.clear();
      this.animal = null;
      this.previousSlot = -1;
   }

   private int findFoodSlot(Animal animal2) {
      Predicate<ItemStack> predicate = animal2::isFood;
      return InventoryUtils.findItem(predicate, true, true);
   }
}