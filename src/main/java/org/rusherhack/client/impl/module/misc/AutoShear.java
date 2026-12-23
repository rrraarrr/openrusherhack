package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.module.client.ColorsModule;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Items;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class AutoShear extends ToggleableModule {
   private final NullSetting targets = new NullSetting("Targets");
   private final BooleanSetting autoSwap = new BooleanSetting("AutoSwap", "Automatically switch the selected hotbar item to shears", true);
   private final NumberSetting<Double> range = new NumberSetting<>("Range", 3.0, 0.0, 6.0);
   private final BooleanSetting sheep = new BooleanSetting("Sheep", true);
   private List<Entity> entityList;
   private int shearsSlot;
   private Entity entity;
   private final BooleanSetting mushroomCows = new BooleanSetting("MushroomCows", false);
   private final BooleanSetting render = new BooleanSetting("Render", "Highlight shearable entities", true);
   private final BooleanSetting snowGolems = new BooleanSetting("SnowGolems", false);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      List list;
      if (!(list = this.entityList = this.findTargets()).isEmpty()) {
         Entity entity2;
         if ((entity2 = this.entity = (Entity)list.get(0)) != null) {
            int n;
            if ((n = InventoryUtils.findItem(Items.SHEARS, true, true)) != -1) {
               if ((Boolean)this.rotate.getValue()) {
                  RusherHackAPI.getRotationManager().updateRotation(entity2);
                  if (!RusherHackAPI.getRotationManager().isLookingAt(entity2)) {
                     return;
                  }
               }

               boolean flag;
               boolean flag2 = !(flag = Globals.mc.player.getOffhandItem().is(Items.SHEARS)) && !Globals.mc.player.getMainHandItem().is(Items.SHEARS);

               if (flag2) {
                  if (!(Boolean)this.autoSwap.getValue()) {
                     return;
                  }

                  this.shearsSlot = n;
                  InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
               }

               InteractionHelper.interactEntity(entity2, flag ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
               list.remove(entity2);
               this.entity = null;
               if (list.isEmpty() && this.shearsSlot != -1) {
                  InventoryUtils.swapSlots(this.shearsSlot, InventoryUtils.getSelectedHotbarSlot());
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.shearsSlot = -1;
   }

   private List<Entity> findTargets() {
      return WorldUtils.getEntitiesSorted(Globals.mc.player, a -> {
         if (RaycastHelper.getDistanceToEntity(a) > this.range.getValue()) {
            return false;
         }

         if (a instanceof Shearable) {
            if (!((Shearable)a).readyForShearing()) {
               return false;
            } else if (a instanceof Sheep) {
               return (Boolean)this.sheep.getValue();
            } else if (a instanceof SnowGolem) {
               return (Boolean)this.snowGolems.getValue();
            } else {
               return a instanceof MushroomCow ? (Boolean)this.mushroomCows.getValue() : false;
            }
         } else {
            return false;
         }
      });
   }

   public AutoShear() {
      super("AutoShear", "Automatically shears mobs", ModuleCategory.MISC);
      this.shearsSlot = -1;
      this.entity = null;
      this.targets.addSubSettings(this.sheep, this.mushroomCows, this.snowGolems);
      this.registerSettings(this.range, this.autoSwap, this.rotate, this.render, this.targets);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && this.entityList != null && !this.entityList.isEmpty()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());

         for (Iterator it = this.entityList.iterator(); it.hasNext(); ) {
            Entity entity2 = (Entity)it.next();
            float partialTicks = event.getPartialTicks();
            boolean flag = this.entity == entity2;

            renderer.drawBox(entity2, partialTicks, flag, true, ColorUtils.transparency(ColorsModule.INSTANCE.getEntityColor(entity2, Colors$ColorMode.STATIC), 0.2F).getRGB());
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.shearsSlot = -1;
      this.entityList = null;
   }
}
