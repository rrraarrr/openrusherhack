package org.rusherhack.client.impl.hud;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class CrystalCounterHud extends TextHudElement {
   private final Map<EndCrystal, Long> endCrystalMap;
   private final Set<Long> longSet;

   @Override
   public String getLabel() {
      return "Crystals/S";
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.longSet.removeIf(a -> {
         if (System.currentTimeMillis() - a > 1050L) {
            return true;
         } else {
            return false;
         }
      });
      this.endCrystalMap.entrySet().removeIf(a2 -> {
         if (System.currentTimeMillis() - a2.getValue() > 1050L) {
            return true;
         } else {
            return false;
         }
      });
   }

   @Subscribe
   private void onInteract(EventInteract event) {
      if (event.getAction() == EventInteract$Action.ATTACK) {
         Entity entity;
         if ((entity = event.getTargetEntity()) instanceof EndCrystal) {
            EndCrystal endCrystal = (EndCrystal)entity;
            this.endCrystalMap.put(endCrystal, System.currentTimeMillis());
         }
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if ((entity = remove.getEntity()) instanceof EndCrystal) {
         EndCrystal endCrystal = (EndCrystal)entity;
         if (this.endCrystalMap.containsKey(endCrystal)) {
            this.endCrystalMap.remove(endCrystal);
            this.longSet.add(System.currentTimeMillis());
         }
      }
   }

   public CrystalCounterHud() {
      super("CrystalCounter");

      this.endCrystalMap = new WeakHashMap<>();
      this.longSet = new HashSet<>();
      this.setDescription("The number of crystals the player is breaking per second");
   }

   @Override
   public String getText() {
      return String.valueOf(this.longSet.size());
   }
}
