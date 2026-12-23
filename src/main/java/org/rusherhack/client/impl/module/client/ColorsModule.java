package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.setting.ColorsPrimarySetting;
import org.rusherhack.client.impl.util.enums.ColorSyncMode;
import org.rusherhack.client.impl.module.movement.Speed;

import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.ColorSetting$RainbowMode;
import org.rusherhack.client.api.system.Colors;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.system.Entities;
import org.rusherhack.client.api.system.IRelationManager;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class ColorsModule extends Module implements Colors {
   private final ColorSetting enderChests;
   public final NumberSetting<Integer> saturation;
   public final ColorSetting enemies;
   private final ColorSetting colorSetting = new ColorsPrimarySetting(this, "Theme", Color.WHITE).setShouldSerialize(false).setThemeSyncAllowed(false);
   private final ColorSetting misc;
   private final ColorSetting endCrystals;
   private final ColorSetting shulkerBoxes;
   private final EnumSetting<ColorSyncMode> mode;
   private final ColorSetting start;
   private final NullSetting rainbowSettings = new NullSetting("Rainbow Settings");
   private final ColorSetting passives;
   private final ColorSetting hostiles;
   private final ColorSetting close;
   public final NumberSetting<Float> speed;
   private final ColorSetting blockEntitiesMisc;
   private final ColorSetting far;
   private final ColorSetting players;
   private final NullSetting entities;
   private final ColorSetting vehicles;
   private final NullSetting blockEntities;
   public static ColorsModule INSTANCE;
   private final ColorSetting chests;
   private final ColorSetting neutrals;
   public final ColorSetting friends;
   private final ColorSetting end;
   private final ColorSetting barrels;
   private final ColorSetting items;
   private final NullSetting distanceColors;
   public final NumberSetting<Integer> brightness;

   @Override
   public ColorSetting primaryColor() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiTheme().getColorSetting();
   }

   @Override
   public Color getEntityColor(Entity entity, Colors$ColorMode colorMode) {
      Entities entities2 = RusherHackAPI.entities();
      IRelationManager relationManager;
      boolean flag;
      boolean flag2 = !(flag = (relationManager = RusherHackAPI.getRelationManager()).isFriend(entity.getName().getString())) && relationManager.isEnemy(entity.getName().getString());

      if (!(entity instanceof Player) || !flag && !flag2) {
         if (colorMode.equals(Colors$ColorMode.DISTANCE)) {
            float f = MathUtils.clamp(entity.distanceTo(Globals.mc.player), 0.0F, 100.0F) / 100.0F;
            return new Color(ColorUtils.interpolateColor(this.close.getValueRGB(), this.far.getValueRGB(), f));
         } else if (entity instanceof Player) {
            return this.players.getValue();
         } else if (entities2.isPassiveMob(entity)) {
            return this.passives.getValue();
         } else if (entities2.isNeutralMob(entity)) {
            return this.neutrals.getValue();
         } else if (entities2.isHostileMob(entity)) {
            return this.hostiles.getValue();
         } else if (entities2.isVehicleEntity(entity)) {
            return this.vehicles.getValue();
         } else if (entity instanceof EndCrystal) {
            return this.endCrystals.getValue();
         } else {
            return entity instanceof ItemEntity ? this.items.getValue() : this.misc.getValue();
         }
      } else {
         return flag ? this.friends.getValue() : this.enemies.getValue();
      }
   }

   public ColorsModule() {
      super("Colors", "Configure various color settings", ModuleCategory.CLIENT);
      this.mode = new EnumSetting<>("Mode", ColorSyncMode.RAINBOW);
      this.speed = new NumberSetting<>("Speed", 1.0F, 0.0F, 5.0F);
      this.saturation = new NumberSetting<>("Saturation", 50, 0, 100).setVisibility(() -> this.mode.getValue().equals(ColorSyncMode.RAINBOW));
      this.brightness = new NumberSetting<>("Brightness", 100, 0, 100).setVisibility(() -> this.mode.getValue().equals(ColorSyncMode.RAINBOW));
      this.start = new ColorSetting("Start", Color.BLUE)
         .setRainbowAllowed(false)
         .setAlphaAllowed(false)
         .setThemeSyncAllowed(false)
         .setVisibility(() -> this.mode.getValue().equals(ColorSyncMode.GRADIENT));
      this.end = new ColorSetting("End", Color.CYAN)
         .setRainbowAllowed(false)
         .setAlphaAllowed(false)
         .setThemeSyncAllowed(false)
         .setVisibility(() -> this.mode.getValue().equals(ColorSyncMode.GRADIENT));
      this.entities = new NullSetting("Entities");
      this.friends = new ColorSetting("Friends", Color.CYAN).setAlphaAllowed(false);
      this.enemies = new ColorSetting("Enemies", new Color(125, 0, 0)).setAlphaAllowed(false);
      this.players = new ColorSetting("Players", Color.RED).setAlphaAllowed(false);
      this.hostiles = new ColorSetting("Hostiles", Color.RED).setAlphaAllowed(false);
      this.passives = new ColorSetting("Passives", Color.GREEN).setAlphaAllowed(false);
      this.neutrals = new ColorSetting("Neutrals", Color.ORANGE).setAlphaAllowed(false);
      this.endCrystals = new ColorSetting("EndCrystals", Color.MAGENTA).setAlphaAllowed(false);
      this.vehicles = new ColorSetting("Vehicles", Color.YELLOW).setAlphaAllowed(false);
      this.items = new ColorSetting("Items", Color.YELLOW).setAlphaAllowed(false);
      this.misc = new ColorSetting("Misc", Color.GRAY).setAlphaAllowed(false);
      this.blockEntities = new NullSetting("Block Entities");
      this.chests = new ColorSetting("Chests", new Color(255, 178, 0)).setAlphaAllowed(false);
      this.enderChests = new ColorSetting("EnderChests", new Color(145, 0, 255)).setAlphaAllowed(false);
      this.shulkerBoxes = new ColorSetting("ShulkerBoxes", new Color(255, 0, 175)).setAlphaAllowed(false);
      this.barrels = new ColorSetting("Barrels", new Color(150, 100, 50)).setAlphaAllowed(false);
      this.blockEntitiesMisc = new ColorSetting("Misc", Color.GRAY).setAlphaAllowed(false);
      this.distanceColors = new NullSetting("Distance Colors");
      this.far = new ColorSetting("Far", Color.GREEN).setAlphaAllowed(false);
      this.close = new ColorSetting("Close", Color.RED).setAlphaAllowed(false);
      this.rainbowSettings.addSubSettings(this.mode, this.speed, this.saturation, this.brightness, this.start, this.end);
      this.entities.addSubSettings(this.friends, this.enemies, this.players, this.hostiles, this.passives, this.neutrals, this.endCrystals, this.vehicles, this.items, this.misc);
      this.blockEntities.addSubSettings(this.chests, this.enderChests, this.shulkerBoxes, this.barrels, this.blockEntitiesMisc);
      this.distanceColors.addSubSettings(this.far, this.close);
      this.registerSettings(this.colorSetting, this.rainbowSettings, this.entities, this.blockEntities, this.distanceColors);
      INSTANCE = this;
   }

   @Override
   public int getRainbowColor(ColorSetting colorSetting2, int n) {
      ColorsModule colorsModule;
      ColorSetting$RainbowMode rainbowMode;
      ColorsModule colorsModule2;
      label18: {
         colorsModule = this;
         if ((rainbowMode = colorSetting2.getRainbowMode()).equals(ColorSetting$RainbowMode.DEFAULT)) {
            if (colorsModule.mode.getValue().equals(ColorSyncMode.GRADIENT)) {
               rainbowMode = ColorSetting$RainbowMode.GRADIENT;
               colorsModule2 = colorsModule;
               break label18;
            }

            rainbowMode = ColorSetting$RainbowMode.RAINBOW;
         }

         colorsModule2 = colorsModule;
      }

      float value = colorsModule2.speed.getValue();
      if (rainbowMode.equals(ColorSetting$RainbowMode.RAINBOW)) {
         float f = colorsModule.saturation.getValue().intValue() / 100.0F;
         float f2 = colorsModule.brightness.getValue().intValue() / 100.0F;
         return ColorUtils.getRainbowRGB(colorSetting2.getRainbowOffset() + n, value, f, f2);
      } else {
         Color[] colors = new Color[]{colorsModule.start.getValue(), null};
         colors[1] = colorsModule.end.getValue();
         long l = colorSetting2.getRainbowOffset();
         return ColorUtils.getGradientRGB(colors, l, value);
      }
   }

   @Override
   public Color getBlockEntityColor(BlockEntity blockEntity, Colors$ColorMode colorMode) {
      if (colorMode.equals(Colors$ColorMode.DISTANCE)) {
         Vec3 vec = Globals.mc.player.position();
         BlockPos pos = blockEntity.getBlockPos();
         double d = MathUtils.clamp(MathUtils.distance(vec.x, vec.y, vec.z, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), 0.0, 100.0) / 100.0;
         return new Color(ColorUtils.interpolateColor(this.close.getValueRGB(), this.far.getValueRGB(), d));
      } else if (blockEntity instanceof ChestBlockEntity) {
         return this.chests.getValue();
      } else if (blockEntity instanceof EnderChestBlockEntity) {
         return this.enderChests.getValue();
      } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
         return this.shulkerBoxes.getValue();
      } else {
         return blockEntity instanceof BarrelBlockEntity ? this.barrels.getValue() : this.blockEntitiesMisc.getValue();
      }
   }
}
