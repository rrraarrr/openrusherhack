package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.switchmap.NoRenderSwitchMap;
import org.rusherhack.client.impl.module.client.Background;
import org.rusherhack.client.impl.module.combat.Criticals;

import java.util.List;
import net.minecraft.client.particle.BlockMarker;
import net.minecraft.client.particle.FallingLeavesParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.particle.FireworkParticles.OverlayParticle;
import net.minecraft.client.particle.FireworkParticles.Starter;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinGui;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRenderBlockEntity;
import org.rusherhack.client.api.events.render.EventRenderEntity;
import org.rusherhack.client.api.events.render.EventRenderEntity$Armor;
import org.rusherhack.client.api.events.render.EventRenderEntity$ItemFrameParts;
import org.rusherhack.client.api.events.render.EventRenderScreen$Background;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventWeatherLevel;
import org.rusherhack.client.impl.events.game.render.EventEatParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderWeatherEffect;
import org.rusherhack.client.impl.events.game.render.EventTotemParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderHurtCam;
import org.rusherhack.client.impl.events.game.render.EventRenderOverlay;
import org.rusherhack.client.impl.events.game.render.EventFogColor;
import org.rusherhack.client.impl.events.game.render.EventAddParticle;
import org.rusherhack.client.impl.events.game.render.EventExplosionParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderFog;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class NoRender extends ToggleableModule {
   private final BooleanSetting projectiles = new BooleanSetting("Projectiles", false);
   private final BooleanSetting blindness = new BooleanSetting("Blindness", true);
   private double lastBlockParticleY;
   private final BooleanSetting xP = new BooleanSetting("XP", false);
   private final BooleanSetting blockBreak = new BooleanSetting("BlockBreak", false);
   private final NullSetting particles = new NullSetting("Particles");
   private double lastBlockParticleZ;
   private final BooleanSetting noCluster = new BooleanSetting("NoCluster", false);
   private final NumberSetting<Float> occludeDistance = new NumberSetting<>("OccludeDistance", "Item frames further than this distance will be hidden", 180.0F, 0.0F, 180.0F).incremental(1.0);
   private final BooleanSetting actionText = new BooleanSetting("ActionText", true);
   private final BooleanSetting mapDecorations = new BooleanSetting("MapDecorations", false);
   private final BooleanSetting weather = new BooleanSetting("Weather", true);
   private final NumberSetting<Integer> limit = new NumberSetting<>("Limit", 1000, 0, 5000);
   private int b;
   private final BooleanSetting armor = new BooleanSetting("Armor", false);
   private final BooleanSetting toastNotifications = new BooleanSetting("ToastNotifications", true);
   private final NullSetting uI = new NullSetting("UI");
   private final BooleanSetting hurtcam = new BooleanSetting("Hurtcam", false);
   private final BooleanSetting items = new BooleanSetting("Items", false);
   private final BooleanSetting fireworks = new BooleanSetting("Fireworks", true);
   private final BooleanSetting ridingEntity = new BooleanSetting("RidingEntity", false);
   public static NoRender INSTANCE;
   private final BooleanSetting totemPop = new BooleanSetting("TotemPop", true);
   private final BooleanSetting background = new BooleanSetting("Background", false);
   private final BooleanSetting armorStands = new BooleanSetting("ArmorStands", false);
   private final BooleanSetting criticals = new BooleanSetting("Criticals", false);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 1.0F, 10.0F);
   private final BooleanSetting potionInventory = new BooleanSetting("PotionInventory", false);
   private final NullSetting world = new NullSetting("World");
   private final BooleanSetting fog = new BooleanSetting("Fog", false);
   private final BooleanSetting scoreboard = new BooleanSetting("Scoreboard", false);
   private final BooleanSetting explosions = new BooleanSetting("Explosions", false);
   private final BooleanSetting sprinting = new BooleanSetting("Sprinting", false);
   private final NullSetting player = new NullSetting("Player");
   private double lastBlockParticleX;
   private final NumberSetting<Integer> range2 = new NumberSetting<>("Range", 256, 0, 256);
   private final BooleanSetting entity = new BooleanSetting("Entity", true);
   private final BooleanSetting item = new BooleanSetting("Item", true);
   private final BooleanSetting totemPops = new BooleanSetting("TotemPops", false);
   private final BooleanSetting signText = new BooleanSetting("SignText", false);
   private final NullSetting entities = new NullSetting("Entities");
   private final BooleanSetting bobbing = new BooleanSetting("Bobbing", false);
   private final BooleanSetting potionEffects = new BooleanSetting("PotionEffects", false);
   private final BooleanSetting caveCulling = new BooleanSetting("CaveCulling", false);
   private final BooleanSetting blockEntityLimit = new BooleanSetting("BlockEntityLimit", false);
   private final BooleanSetting potionOverlay = new BooleanSetting("PotionOverlay", true);
   private final Setting<Integer> opacity;
   private final BooleanSetting beaconBeams = new BooleanSetting("BeaconBeams", false);
   private final BooleanSetting itemFrames = new BooleanSetting("ItemFrames", false);
   public final BooleanSetting endFlashes = new BooleanSetting("EndFlashes", true);
   private final BooleanSetting barriers = new BooleanSetting("Barriers", false);
   private final BooleanSetting fallingBlocks = new BooleanSetting("FallingBlocks", false);
   private final BooleanSetting only2b2t = new BooleanSetting("Only2b2t", true);
   private final BooleanSetting overlays = new BooleanSetting("Overlays", true);
   private final BooleanSetting eating = new BooleanSetting("Eating", false);
   private final BooleanSetting fallingLeaves = new BooleanSetting("FallingLeaves", false);

   @Subscribe
   private void onRenderEntityArmor(EventRenderEntity$Armor armor2) {
      if ((Boolean)this.armor.getValue()) {
         armor2.setCancelled(true);
      }
   }

   public void cancelSignText(CallbackInfo ci) {
      if ((Boolean)this.signText.getValue()) {
         ci.cancel();
      }
   }

   @Subscribe
   private void onEatParticle(EventEatParticle event) {
      if ((Boolean)this.eating.getValue()) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onRenderOverlay(EventRenderOverlay event) {

      boolean flag = switch (NoRenderSwitchMap.ints[event.getRenderOverlayType().ordinal()]) {
         case 1, 2 -> false;
         case 3 -> this.potionOverlay.getValue();
         case 4 -> this.potionInventory.getValue();
         case 5 -> this.scoreboard.getValue();
         case 6 -> this.toastNotifications.getValue();
         default -> this.overlays.getValue();
      };
      if (flag) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onTotemParticle(EventTotemParticle event) {
      if ((Boolean)this.totemPop.getValue()) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onRenderHurtCam(EventRenderHurtCam event) {
      if ((Boolean)this.caveCulling.getValue()) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onRenderEntity(EventRenderEntity event) {
      Entity entity2;
      if ((entity2 = event.getEntity()) instanceof ItemFrame) {
         if ((Boolean)this.itemFrames.getValue()
            && ((Boolean)this.entity.getValue() && (Boolean)this.item.getValue() || Globals.mc.getCameraEntity().distanceTo(entity2) >= this.occludeDistance.getValue())) {
            event.setCancelled(true);
            return;
         }
      } else if (!(entity2 instanceof FallingBlockEntity) && !(entity2 instanceof PrimedTnt)) {
         if (entity2 instanceof ItemEntity) {
            if ((Boolean)this.items.getValue()) {
               event.setCancelled(true);
               return;
            }
         } else {
            if ((Boolean)this.ridingEntity.getValue() && Globals.mc.player.getVehicle() != null && event.getEntity().equals(Globals.mc.player.getVehicle())) {
               event.setCancelled(true);
               return;
            }

            if (entity2 instanceof ArmorStand) {
               if ((Boolean)this.armorStands.getValue()) {
                  event.setCancelled(true);
                  return;
               }
            } else {
               if ((Boolean)this.projectiles.getValue() && entity2 instanceof Projectile) {
                  event.setCancelled(true);
                  return;
               }

               if ((Boolean)this.xP.getValue() && entity2 instanceof ExperienceOrb) {
                  event.setCancelled(true);
               }
            }
         }
      } else if ((Boolean)this.fallingBlocks.getValue()) {
         event.setCancelled(true);
         return;
      }
   }

   @Subscribe
   private void onFogColor(EventFogColor event) {
      if ((Boolean)this.bobbing.getValue()) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onWeatherLevel(EventWeatherLevel event) {
      if ((Boolean)this.weather.getValue()) {
         event.setCancelled(true);
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onRender2D(EventRender2D event) {
      this.b = 0;
      if ((Boolean)this.actionText.getValue()) {
         Component component = ((IMixinGui)Globals.mc.gui).getOverlayMessageString();
         if ((Boolean)this.only2b2t.getValue() && component != null && !component.getString().toLowerCase().contains("2b2t.org")) {
            return;
         }

         Globals.mc.gui.setOverlayMessage(null, false);
      }
   }

   @Subscribe
   private void onRenderEntityItemFrameParts(EventRenderEntity$ItemFrameParts itemFrameParts) {
      if ((Boolean)this.itemFrames.getValue()) {
         switch (NoRenderSwitchMap.itemFramePartsInts[itemFrameParts.getPart().ordinal()]) {
            case 1:
               boolean flag = false;
               itemFrameParts.setCancelled((Boolean)this.entity.getValue());
               return;
            case 2:
               itemFrameParts.setCancelled((Boolean)this.item.getValue());
         }
      }
   }

   public NoRender() {
      super("NoRender", "Prevents rendering of certain things", ModuleCategory.RENDER);
      this.opacity = new NumberSetting<>("Opacity", 100, 0, 255);
      this.b = 0;
      INSTANCE = this;
      this.player.addSubSettings(this.overlays, this.bobbing, this.hurtcam, this.blindness, this.totemPop);
      this.uI.addSubSettings(this.background, this.scoreboard, this.potionOverlay, this.potionInventory, this.toastNotifications, this.actionText);
      this.entities.addSubSettings(this.armor, this.itemFrames, this.fallingBlocks, this.items, this.ridingEntity, this.armorStands, this.projectiles, this.xP);
      this.world.addSubSettings(this.weather, this.endFlashes, this.fog, this.beaconBeams, this.caveCulling, this.blockEntityLimit, this.signText);
      this.particles.addSubSettings(this.fireworks, this.barriers, this.explosions, this.blockBreak, this.eating, this.criticals, this.potionEffects, this.totemPops, this.sprinting, this.fallingLeaves);
      this.blockEntityLimit.addSubSettings(this.limit, this.range2);
      this.itemFrames.addSubSettings(this.occludeDistance, this.entity, this.item, this.mapDecorations);
      this.actionText.addSubSettings(new Setting[]{this.only2b2t});
      this.registerSettings(this.player, this.uI, this.entities, this.world, this.particles);
   }

   @Subscribe
   private void onRenderFog(EventRenderFog event) {
      if ((Boolean)this.fog.getValue() && event.getFogMode().equals(FogMode.WORLD)) {
         event.setAllStartDistances(-1.0F);
         event.setAllEndDistances(1000000.0F);
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onRenderBlockEntity(EventRenderBlockEntity event) {
      if ((Boolean)this.blockEntityLimit.getValue() && event.isWorldRender()) {
         if (this.b < this.limit.getValue()
            && !(Globals.mc.player.position().distanceTo(Vec3.atCenterOf(event.getBlockEntity().getBlockPos())) > this.range2.getValue().intValue())) {
            this.b++;
         } else {
            event.setCancelled(true);
         }
      }
   }

   public void cancelBeaconBeams(CallbackInfo ci) {
      if ((Boolean)this.beaconBeams.getValue()) {
         ci.cancel();
      }
   }

   @Subscribe
   private void onRenderScreenBackground(EventRenderScreen$Background background2) {
      if ((Boolean)this.background.getValue()) {
         background2.setCancelled(true);
      }
   }

   @Subscribe
   private void onRenderWeatherEffect(EventRenderWeatherEffect event) {
      if ((Boolean)this.hurtcam.getValue()) {
         event.setCancelled(true);
      }
   }

   public void cancelMapDecorations(CallbackInfoReturnable<Iterable<MapDecoration>> cir) {
      if ((Boolean)this.itemFrames.getValue() && (Boolean)this.mapDecorations.getValue()) {
         cir.setReturnValue(List.of());
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.blindness.getValue()) {
         Globals.mc.player.removeEffect(MobEffects.NAUSEA);
         Globals.mc.player.removeEffect(MobEffects.BLINDNESS);
         Globals.mc.player.removeEffect(MobEffects.DARKNESS);
      }
   }

   @Subscribe
   private void onAddParticle(EventAddParticle event) {
      ParticleOptions particleOptions = event.getParticleOptions();
      Particle particle = event.getParticle();
      if (particleOptions != null) {
         if ((particleOptions == ParticleTypes.FIREWORK || particleOptions == ParticleTypes.POOF || particleOptions == ParticleTypes.FLASH) && (Boolean)this.fireworks.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particleOptions == ParticleTypes.CRIT && (Boolean)this.criticals.getValue()) {
            event.setCancelled(true);
            return;
         }

         if ((particleOptions == ParticleTypes.ENTITY_EFFECT || particleOptions instanceof ColorParticleOption) && (Boolean)this.potionEffects.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particleOptions == ParticleTypes.TOTEM_OF_UNDYING && (Boolean)this.totemPops.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particleOptions instanceof BlockParticleOption) {
            this.lastBlockParticleX = event.getX();
            this.lastBlockParticleY = event.getY();
            this.lastBlockParticleZ = event.getZ();
            return;
         }
      } else if (particle != null) {
         if ((particle instanceof OverlayParticle || particle instanceof Starter) && (Boolean)this.fireworks.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particle instanceof BlockMarker && (Boolean)this.barriers.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particle instanceof SpellParticle && (Boolean)this.potionEffects.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particle instanceof FallingLeavesParticle && (Boolean)this.fallingLeaves.getValue()) {
            event.setCancelled(true);
            return;
         }

         if (particle instanceof TerrainParticle) {
            boolean flag = this.lastBlockParticleX - event.getX() != 0.0 && this.lastBlockParticleY - event.getY() != 0.0 && this.lastBlockParticleZ - event.getZ() != 0.0;

            boolean flag2 = !((!flag || !(Boolean)this.blockBreak.getValue()) && (flag || !(Boolean)this.sprinting.getValue()));

            event.setCancelled(flag2);
         }
      }
   }

   @Subscribe
   private void onExplosionParticle(EventExplosionParticle event) {
      if ((Boolean)this.explosions.getValue()) {
         event.setCancelled(true);
      }
   }
}
