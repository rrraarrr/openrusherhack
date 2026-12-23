package org.rusherhack.client.impl.module.render;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.world.IMixinBeaconBlockEntity;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class Borders extends ToggleableModule {
   private final BooleanSetting region = new BooleanSetting("Region", "Current region border", true);
   private final BooleanSetting mapArt = new BooleanSetting("MapArt", "Current map art border", true);
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the border", false);
   private final BooleanSetting outline = new BooleanSetting("Outline", "Outline the border", true);
   private final EnumSetting<BordersYLevel> yLevel = new EnumSetting<>("YLevel", "Render position", BordersYLevel.VOID);
   private final BooleanSetting fill2 = new BooleanSetting("Fill", "Fill the border", false);
   private final BooleanSetting fill3 = new BooleanSetting("Fill", "Fill the border", false);
   private final BooleanSetting axis = new BooleanSetting("Axis", "Axis lines", true);
   private final BooleanSetting outline2 = new BooleanSetting("Outline", "Outline the border", true);
   private final BooleanSetting outline3 = new BooleanSetting("Outline", "Outline the border", true);
   private final BooleanSetting outline4 = new BooleanSetting("Outline", "Outline the border", true);
   private final ColorSetting color = new ColorSetting("Color", "Color of the border", ColorUtils.transparency(Color.PINK, 64));
   private final BooleanSetting chunk = new BooleanSetting("Chunk", "Current chunk border", true);
   private final ColorSetting color2 = new ColorSetting("Color", "Color of the border", ColorUtils.transparency(Color.ORANGE, 64));
   private final ColorSetting color3 = new ColorSetting("Color", "Color of the border", ColorUtils.transparency(Color.RED, 64));
   private final BooleanSetting beacon = new BooleanSetting("Beacon", "Beacon effect border", true);
   private final BooleanSetting fill4 = new BooleanSetting("Fill", "Fill the border", false);
   private final ColorSetting color4 = new ColorSetting("Color", "Color of the line", Color.GREEN).setAlphaAllowed(false);
   private final ColorSetting color5 = new ColorSetting("Color", "Color of the border", ColorUtils.transparency(Color.BLUE, 64));
   private final BooleanSetting spawnerActivation = new BooleanSetting("SpawnerActivation", "Spawner activation border", true);
   private final BooleanSetting outline5 = new BooleanSetting("Outline", "Outline the border", true);
   private final ColorSetting color6 = new ColorSetting("Color", "Color of the border", ColorUtils.transparency(Color.YELLOW, 64));
   private final BooleanSetting fill5 = new BooleanSetting("Fill", "Fill the border", false);

   @Override
   public String getMetadata() {
      return this.yLevel.getDisplayValue();
   }

   public Borders() {
      super("Borders", "Shows chunk and region borders", ModuleCategory.RENDER);
      this.chunk.addSubSettings(this.color3, this.fill4, this.outline2);
      this.mapArt.addSubSettings(this.color6, this.fill3, this.outline4);
      this.region.addSubSettings(this.color5, this.fill, this.outline3);
      this.axis.addSubSettings(new Setting[]{this.color4});
      this.beacon.addSubSettings(this.color2, this.fill5, this.outline5);
      this.spawnerActivation.addSubSettings(this.color, this.fill2, this.outline);
      this.registerSettings(this.yLevel, this.chunk, this.mapArt, this.region, this.axis, this.beacon, this.spawnerActivation);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      long l = 50892919446705L;
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(2.0F);
      double d = MathUtils.interpolate(Globals.mc.player.getX(), Globals.mc.player.xOld, event.getPartialTicks());
      double d2 = MathUtils.interpolate(Globals.mc.player.getY(), Globals.mc.player.yOld, event.getPartialTicks());
      double d3 = MathUtils.interpolate(Globals.mc.player.getZ(), Globals.mc.player.zOld, event.getPartialTicks());

      double d4 = switch ((BordersYLevel)this.yLevel.getValue()) {
         case VOID -> WorldUtils.getMinY();
         case SKY -> d2 + 20.0;
         case PLAYER -> d2;
      };
      if ((Boolean)this.region.getValue()) {
         double d5 = Mth.floor(d / 512.0) * 512;
         double d6 = Mth.floor(d3 / 512.0) * 512;
         renderer.drawPlane(
            d5, d4, d6, 512.0, 512.0, Direction.UP, (Boolean)this.fill.getValue(), (Boolean)this.outline3.getValue(), this.color5.getValueRGB()
         );
      }

      if ((Boolean)this.mapArt.getValue()) {
         double d7 = Mth.floor((d + 64.0) / 128.0) * 128 - 64;
         double d8 = Mth.floor((d3 + 64.0) / 128.0) * 128 - 64;
         renderer.drawPlane(
            d7, d4, d8, 128.0, 128.0, Direction.UP, (Boolean)this.fill3.getValue(), (Boolean)this.outline2.getValue(), this.color6.getValueRGB()
         );
      }

      if ((Boolean)this.chunk.getValue()) {
         double d9 = Globals.mc.player.chunkPosition().x * 16;
         double d10 = Globals.mc.player.chunkPosition().z * 16;
         renderer.drawPlane(
            d9, d4, d10, 16.0, 16.0, Direction.UP, (Boolean)this.fill4.getValue(), (Boolean)this.outline4.getValue(), this.color3.getValueRGB()
         );
      }

      if ((Boolean)this.beacon.getValue() || (Boolean)this.spawnerActivation.getValue()) {
         for (BlockEntity blockEntity : WorldUtils.getBlockEntities(false)) {
            if ((Boolean)this.beacon.getValue() && blockEntity instanceof BeaconBlockEntity) {
               BeaconBlockEntity beaconBlockEntity;
               double d11 = ((IMixinBeaconBlockEntity)(beaconBlockEntity = (BeaconBlockEntity)blockEntity)).getLevels() * 10 + 10;
               AABB box = new AABB(beaconBlockEntity.getBlockPos()).inflate(d11).expandTowards(0.0, Globals.mc.level.getHeight(), 0.0);
               renderer.drawShape(Shapes.create(box), 0.0, 0.0, 0.0, (Boolean)this.fill5.getValue(), (Boolean)this.outline5.getValue(), this.color2.getValueRGB());
            }

            if ((Boolean)this.spawnerActivation.getValue() && blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
               AABB box2 = new AABB(spawnerBlockEntity.getBlockPos()).inflate(16.0);
               renderer.drawShape(Shapes.create(box2), 0.0, 0.0, 0.0, (Boolean)this.fill2.getValue(), (Boolean)this.outline.getValue(), this.color.getValueRGB());
            }
         }
      }

      renderer.end();
      if ((Boolean)this.axis.getValue()) {
         PoseStack pose = event.getMatrixStack();
         double d12 = d + 500.0;
         long l2 = 8736509028109878220L ^ l;
         double d13 = d - 500.0;
         double d14 = d3 + 500.0;
         double d15 = d3 - 500.0;
         Vec3 vec = new Vec3(0.0, d4, 0.0);
         Vec3[] vec3s = new Vec3[]{new Vec3(d12, d4, 0.0), null, null, null, null, null, null, null};
         vec3s[1] = new Vec3(d13, d4, 0.0);
         vec3s[2] = new Vec3(0.0, d4, d14);
         vec3s[3] = new Vec3(0.0, d4, d15);
         vec3s[4] = new Vec3(d12, d4, d14);
         vec3s[5] = new Vec3(d13, d4, d15);
         vec3s[6] = new Vec3(d12, d4, d15);
         vec3s[7] = new Vec3(d13, d4, d14);
         renderer.begin(pose);
         int n = vec3s.length;

         for (int i = 0; i < n; ) {
            Vec3 vec2 = vec3s[i];
            i++;
            renderer.drawLine(vec, vec2, 4.0F, this.color4.getValueRGB());
         }

         renderer.end();
      }
   }
}
