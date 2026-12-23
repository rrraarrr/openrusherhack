package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.client.ColorsModule;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.utils.ColorUtils;

public final class BreedCommand extends Command implements EventListener {
   private int previousSlot;
   private double range;
   private Animal animal;
   private final List<Entity> entityList = new CopyOnWriteArrayList<>();

   @Override
   public boolean isListening() {
      if (!this.entityList.isEmpty()) {
         return true;
      } else {
         return false;
      }
   }

   private Animal findClosestAnimal() {
      double d = 20.0;
      Animal animal2 = null;
      Iterator it = this.entityList.iterator();

      label27:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if ((entity = (Entity)it.next()) instanceof Animal) {
               Animal animal3 = (Animal)entity;
               if (this.isValidTarget(animal3) && !(Globals.mc.player.distanceTo(entity) > this.range)) {
                  if (Globals.mc.player.distanceTo(entity) < d) {
                     d = Globals.mc.player.distanceTo(entity);
                     animal2 = animal3;
                  }
                  continue label27;
               }

               this.entityList.remove(entity);
               it2 = it;
            } else {
               this.entityList.remove(entity);
               it2 = it;
            }
         }

         return animal2;
      }
   }

   private boolean canBreedEntity(Entity entity) {
      if (entity instanceof Animal) {
         Animal animal2;
         if ((animal2 = (Animal)entity).canFallInLove() && !animal2.isBaby()) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean isFoodFor(Animal animal2, ItemStack stack) {
      if (!(animal2 instanceof AbstractHorse)) {
         return animal2.isFood(stack);
      }

      if (!((AbstractHorse)animal2).isTamed() || !stack.is(Items.GOLDEN_APPLE) && !stack.is(Items.GOLDEN_CARROT)) {
         return false;
      }

      return true;
   }

   @CommandExecutor
   @CommandExecutor$Argument("range")
   private String execute(Optional<Double> opt) {
      if (Globals.mc.level == null || Globals.mc.player == null) {
         throw new ValidationException("You must be in-game to use this command.");
      }

      if (Globals.mc.player.isCreative()) {
         throw new ValidationException("Cannot breed in creative");
      }

      double d;
      double d2 = d = opt.orElse(3.0);
      this.range = d;
      List list = WorldUtils.getEntities(a -> {
         if (Globals.mc.player.distanceTo(a) <= d2 && a instanceof Animal animal2 && this.isValidTarget(animal2)) {
            return true;
         } else {
            return false;
         }
      });
      this.entityList.addAll(list);
      return "Breeding " + this.entityList.size() + " animals";
   }

   public BreedCommand() {
      super("breed", "Breeds animals around you");
      this.previousSlot = -1;
      this.animal = null;
      this.range = 3.0;
      RusherHackClient.eventBus.subscribe(this);
   }

   private boolean isValidTarget(Animal animal2) {
      if (!this.canBreedEntity(animal2)) {
         return false;
      } else {
         Predicate<ItemStack> predicate = a -> a.isEmpty() ? false : this.isFoodFor(animal2, a);
         if (InventoryUtils.findItem(predicate, true, true) != -1) {
            return true;
         } else {
            return false;
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if (!this.entityList.isEmpty()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());

         for (Iterator it = this.entityList.iterator(); it.hasNext(); ) {
            Entity entity = (Entity)it.next();
            float partialTicks = event.getPartialTicks();
            boolean flag = this.animal == entity;

            renderer.drawBox(entity, partialTicks, flag, true, ColorUtils.transparency(ColorsModule.INSTANCE.getEntityColor(entity, Colors$ColorMode.STATIC), 0.2F).getRGB());
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      Animal animal2;
      if ((animal2 = this.animal = this.findClosestAnimal()) != null) {
         Predicate<ItemStack> predicate = a -> a.isEmpty() ? false : this.isFoodFor(animal2, a);
         int n;
         if ((n = InventoryUtils.findItem(predicate, true, true)) == -1) {
            this.entityList.remove(animal2);
         } else {
            RusherHackAPI.getRotationManager().updateRotation(animal2);
            boolean flag;
            boolean flag2 = !(flag = this.isFoodFor(animal2, Globals.mc.player.getOffhandItem())) && !this.isFoodFor(animal2, Globals.mc.player.getMainHandItem());

            if (RusherHackAPI.getRotationManager().isLookingAt(animal2)) {
               if (flag2) {
                  InventoryUtils.swapSlots(this.previousSlot = n, InventoryUtils.getSelectedHotbarSlot());
               }

               InteractionHelper.interactEntity(animal2, flag ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
               this.entityList.remove(animal2);
               this.animal = null;
               if (this.entityList.isEmpty() && this.previousSlot != -1) {
                  InventoryUtils.swapSlots(this.previousSlot, InventoryUtils.getSelectedHotbarSlot());
               }
            }
         }
      }
   }
}
