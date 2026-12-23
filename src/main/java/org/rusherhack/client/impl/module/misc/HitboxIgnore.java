package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.module.client.EntitiesModule;
import org.rusherhack.client.impl.util.BlockListEntry;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.impl.events.game.EventFovModifier;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class HitboxIgnore extends ToggleableModule {
   private final BooleanSetting pickaxeOnly = new BooleanSetting("PickaxeOnly", true);
   private final BlockListSetting blocks = new BlockListSetting("Blocks", "Configure the blocks for HitboxIgnore", true);
   private final BooleanSetting vehicles = new BooleanSetting("Vehicles", false);
   private final BooleanSetting crystals = new BooleanSetting("Crystals", true);
   private final BooleanSetting passives = new BooleanSetting("Passives", false);
   private final BooleanSetting hostiles = new BooleanSetting("Hostiles", false);
   private final BooleanSetting players = new BooleanSetting("Players", true);
   private final BooleanSetting neutrals = new BooleanSetting("Neutrals", false);
   private final BooleanSetting entities = new BooleanSetting("Entities", true);
   private final BooleanSetting rightClickCompatibility = new BooleanSetting("RightClickCompatibility", true);
   public static HitboxIgnore INSTANCE;
   private final BooleanSetting onlyFriends = new BooleanSetting("OnlyFriends", false);

   private boolean shouldIgnoreEntity(Entity entity) {
      if (entity instanceof Player && (Boolean)this.players.getValue()) {
         if ((Boolean)this.onlyFriends.getValue() && !RusherHackClient.rusherHackClient.getRelationManager().isFriend(entity)) {
            return false;
         }

         return true;
      } else if (entity instanceof EndCrystal) {
         return (Boolean)this.crystals.getValue();
      } else if (EntitiesModule.INSTANCE.isHostileMob(entity)) {
         return (Boolean)this.hostiles.getValue();
      } else if (EntitiesModule.INSTANCE.isNeutralMob(entity)) {
         return (Boolean)this.neutrals.getValue();
      } else if (EntitiesModule.INSTANCE.isPassiveMob(entity)) {
         return (Boolean)this.passives.getValue();
      } else if ((Boolean)this.vehicles.getValue() && EntitiesModule.INSTANCE.isVehicleEntity(entity)) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onFovModifier(EventFovModifier event) {
      float f2 = event.getFovModifier();
      HitResult hit = Globals.mc.hitResult;
      if (Globals.mc.hitResult != null && Globals.mc.player != null) {
         if (!(Boolean)this.pickaxeOnly.getValue() || ItemUtils.isPickaxe(Globals.mc.player.getMainHandItem())) {
            if (!(Boolean)this.rightClickCompatibility.getValue() || !Globals.mc.options.keyUse.isDown()) {
               if (hit.getType() == Type.ENTITY && hit instanceof EntityHitResult hit2) {
                  if ((Boolean)this.entities.getValue()) {
                     Entity entity = hit2.getEntity();
                     if (this.shouldIgnoreEntity(entity)) {
                        double d = PlayerUtils.getBlockReach();
                        Globals.mc.hitResult = Globals.mc.getCameraEntity().pick(d, f2, false);
                     }
                  }
               } else {
                  if (hit.getType() == Type.BLOCK && hit instanceof BlockHitResult hit3) {
                     if (!this.blocks.isToggled()) {
                        return;
                     }

                     BlockPos pos = hit3.getBlockPos();
                     BlockState state = Globals.mc.level.getBlockState(pos);
                     if (this.blocks.contains(state.getBlock())) {
                        Globals.mc.hitResult = null;
                     }
                  }
               }
            }
         }
      }
   }

   public HitboxIgnore() {
      super("HitboxIgnore", "Ignore entity hitboxes when mining", ModuleCategory.MISC);
      (INSTANCE = this).addAliases(new String[]{"NoEntityMine"});
      this.blocks.setToggled(false);
      BlockListConfig blockListConfig;
      if ((blockListConfig = new BlockListConfig("hitboxignore", "blocks")).getFile().exists()) {
         blockListConfig.read(blockListConfig);
         Iterator it = blockListConfig.getItems().iterator();

         while (it.hasNext()) {
            BlockListEntry blockListEntry = (BlockListEntry)it.next();
            this.blocks.add(blockListEntry.getBlock());
         }
      }
      this.players.addSubSettings(new Setting[]{this.onlyFriends});
      BooleanSetting setting = this.entities;
      Setting[] settings = new Setting[6];
      settings[0] = this.players;
      settings[1] = this.crystals;
      settings[2] = this.hostiles;
      settings[3] = this.passives;
      settings[4] = this.neutrals;
      settings[5] = this.vehicles;
      setting.addSubSettings(settings);
      this.registerSettings(this.pickaxeOnly, this.rightClickCompatibility, this.entities, this.blocks);
   }
}
