package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.enums.BreakFadeMode;
import org.rusherhack.client.impl.util.enums.PacketActionMode;
import org.rusherhack.client.impl.module.world.FastBreak;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.awt.Color;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.render.IMixinLevelRenderer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.impl.events.game.EventBlockContinueDestroy;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class BreakESP extends ToggleableModule {
   private final BooleanSetting staticSetting = new BooleanSetting("Static", false).setVisibility(() -> this.mode.getValue() != BreakFadeMode.STATIC);
   private final ColorSetting endColor = new ColorSetting("EndColor", ColorUtils.transparency(Color.CYAN, 50));
   private float lastSelfProgress;
   private final EnumSetting<BreakFadeMode> mode = new EnumSetting<>("Mode", BreakFadeMode.IN);
   private final BooleanSetting ignoreSelf = new BooleanSetting("IgnoreSelf", true);
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the box", true);
   private final BooleanSetting depthTest = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting outline = new BooleanSetting("Outline", "Outline the box", true);
   private final WeakHashMap<BlockPos, Float> weakHashMap;
   private final NumberSetting<Float> width = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final ColorSetting startColor = new ColorSetting("StartColor", ColorUtils.transparency(Color.CYAN, 50));

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.weakHashMap.entrySet().removeIf(a -> Globals.mc.level.isEmptyBlock(a.getKey()));
   }

   public static void renderBreakProgress(BlockPos pos, int n, int n2, double d, boolean flag, boolean flag2, boolean flag3, BreakFadeMode breakFadeMode, IRenderer3D renderer) {
      if (FastBreak.INSTANCE.isToggled() && FastBreak.INSTANCE.mode2.getValue() == PacketActionMode.NORMAL) {
         d = Math.min(1.0, d / (1.0F - FastBreak.INSTANCE.speed.getValue()));
      }

      int n3 = ColorUtils.interpolateColor(n, n2, d);
      VoxelShape shape = Globals.mc.level.getBlockState(pos).getShape(Globals.mc.level, pos);
      if (breakFadeMode == BreakFadeMode.STATIC) {
         if (!shape.isEmpty()) {
            renderer.drawShape(shape, pos.getX(), pos.getY(), pos.getZ(), flag, flag2, n3);
         } else {
            renderer.drawBox(pos, flag, flag2, n3);
         }
      } else {
         if (breakFadeMode == BreakFadeMode.OUT) {
            d = 1.0 - d;
         }

         VoxelShape[] voxelShapes = new VoxelShape[]{Shapes.empty()};
         double d2 = d;
         shape.forAllBoxes((a, b, c, d3, e, f2) -> {
            double d4 = a;
            double d5 = b;
            double d6 = c;
            double d7 = d3 - a;
            double d8 = e - b;
            double d9 = f2 - c;
            double d10 = d2 * d7;
            double d11 = d2 * d8;
            double d12 = d2 * d9;
            if (breakFadeMode != BreakFadeMode.IN_OUT) {
               d10 /= 2.0;
               d11 /= 2.0;
               d12 /= 2.0;
            }

            double d13 = d4 + d10;
            double d14 = d4 + d7 - d10;
            double d15 = d5 + d11;
            double d16 = d5 + d8 - d11;
            double d17 = d6 + d12;
            double d18 = d6 + d9 - d12;
            VoxelShape shape2 = d14 >= d13 ? Shapes.box(d13, d15, d17, d14, d16, d18) : Shapes.box(d14, d16, d18, d13, d15, d17);
            voxelShapes[0] = Shapes.joinUnoptimized(voxelShapes[0], shape2, BooleanOp.OR);
         });
         VoxelShape shape3 = voxelShapes[0];
         double x = pos.getX();
         double y = pos.getY();
         double z = pos.getZ();
         boolean flag4;
         int n4;
         if (flag2 && !flag3) {
            flag4 = true;
            n4 = n3;
         } else {
            flag4 = false;
            n4 = n3;
         }

         renderer.drawShape(shape3, x, y, z, flag, flag4, n4);
         if (flag2 && flag3) {
            double x2 = pos.getX();
            y = pos.getY();
            z = pos.getZ();
            renderer.drawShape(shape, x2, y, z, false, true, n3);
         }
      }
   }

   @Subscribe(priority = -401)
   public void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(this.width.getValue());
      renderer.setDepthTest((Boolean)this.depthTest.getValue());
      if (!(Boolean)this.ignoreSelf.getValue() && ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() > 0.0F) {
         float f2 = (float)MathUtils.interpolate(((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress(), this.lastSelfProgress, event.getPartialTicks());
         this.lastSelfProgress = f2;
         BlockDestructionProgress blockDestructionProgress;
         if ((blockDestructionProgress = (BlockDestructionProgress)((IMixinLevelRenderer)Globals.mc.levelRenderer).getDestroyingBlocks().get(Globals.mc.player.getId())) != null) {
            renderBreakProgress(
               blockDestructionProgress.getPos(),
               this.startColor.getValueRGB(),
               this.endColor.getValueRGB(),
               f2,
               (Boolean)this.fill.getValue(),
               (Boolean)this.outline.getValue(),
               (Boolean)this.staticSetting.getValue(),
               this.mode.getValue(),
               renderer
            );
         }
      }

      ObjectIterator it = ((IMixinLevelRenderer)Globals.mc.levelRenderer).getDestroyingBlocks().int2ObjectEntrySet().iterator();

      label32:
      while (true) {
         ObjectIterator it2 = it;

         while (it2.hasNext()) {
            Entry entry;
            if ((entry = (Entry)it.next()).getKey().equals(Globals.mc.player.getId())) {
               continue label32;
            }

            if (((BlockDestructionProgress)entry.getValue()).getProgress() == -1) {
               it2 = it;
            } else {
               BlockPos pos = ((BlockDestructionProgress)entry.getValue()).getPos();
               if (!this.weakHashMap.containsKey(pos)) {
                  this.weakHashMap.put(pos, (float)((BlockDestructionProgress)entry.getValue()).getProgress());
               }

               float f3 = (float)MathUtils.interpolate(((BlockDestructionProgress)entry.getValue()).getProgress(), this.weakHashMap.get(pos).floatValue(), 0.07);
               this.weakHashMap.put(pos, f3);
               renderBreakProgress(
                  pos,
                  this.startColor.getValueRGB(),
                  this.endColor.getValueRGB(),
                  f3 / 10.0F,
                  (Boolean)this.fill.getValue(),
                  (Boolean)this.outline.getValue(),
                  (Boolean)this.staticSetting.getValue(),
                  this.mode.getValue(),
                  renderer
               );
               it2 = it;
            }
         }

         renderer.end();
         return;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   public BreakESP() {
      super("BreakESP", "Highlights blocks that are being broken", ModuleCategory.RENDER);
      this.weakHashMap = new WeakHashMap<>();
      this.outline.addSubSettings(this.width, this.staticSetting);
      this.registerSettings(this.ignoreSelf, this.mode, this.startColor, this.endColor, this.fill, this.outline, this.depthTest);
   }

   @Subscribe(stage = Stage.PRE)
   private void onBlockContinueDestroy(EventBlockContinueDestroy event) {
      this.lastSelfProgress = ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress();
   }
}
