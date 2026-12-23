package org.rusherhack.client.impl.module.render;
import java.awt.Color;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.render.IMixinGameRenderer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.DrawMode;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class BlockOutline extends ToggleableModule {
   private VoxelShape expandedShape;
   private BlockPos blockPos;
   private VoxelShape rawShape;
   private final BooleanSetting depthTesting = new BooleanSetting("DepthTesting", true);
   private Block targetBlock;
   private final NumberSetting<Float> thickness = new NumberSetting<>("Thickness", "Thickness of the outline", 1.5F, 0.1F, 5.0F).incremental(0.5);
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the highlighted block with a color", true);
   private final ColorSetting colorSetting;

   @Override
   public void onEnable() {
      ((IMixinGameRenderer)Globals.mc.gameRenderer).setRenderBlockOutline(false);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      ClientLevel clientLevel = Globals.mc.level;
      HitResult hit = Globals.mc.hitResult;
      if (clientLevel != null && hit != null && hit.getType() == Type.BLOCK) {
         BlockPos pos = ((BlockHitResult)hit).getBlockPos();
         BlockState state;
         VoxelShape shape = (state = clientLevel.getBlockState(pos)).getShape(clientLevel, pos);
         if (!pos.equals(this.blockPos) || !state.getBlock().equals(this.targetBlock) || this.rawShape == null || !this.rawShape.equals(shape)) {
            this.blockPos = pos;
            this.targetBlock = state.getBlock();
            if (!state.isAir() && clientLevel.getWorldBorder().isWithinBounds(pos)) {
               this.rawShape = shape;
               VoxelShape[] voxelShapes = new VoxelShape[]{Shapes.empty()};
               shape.forAllBoxes((a, b, c, d, e, f) -> {
                  a -= 0.001;
                  b -= 0.001;
                  c -= 0.001;
                  d += 0.001;
                  e += 0.001;
                  f += 0.001;
                  voxelShapes[0] = Shapes.joinUnoptimized(voxelShapes[0], Shapes.box(a, b, c, d, e, f), BooleanOp.OR);
               });
               VoxelShape shape2 = voxelShapes[0];
               this.expandedShape = shape2;
            } else {
               this.rawShape = this.expandedShape = Shapes.empty();
            }
         }
      } else {
         this.blockPos = null;
         this.expandedShape = null;
         this.targetBlock = null;
         this.rawShape = null;
      }
   }

   @Subscribe(priority = 400)
   private void onRender3D(EventRender3D event) {
      if (!Globals.mc.options.hideGui) {
         if (this.expandedShape != null && this.blockPos != null && this.targetBlock != null) {
            IRenderer3D renderer = event.getRenderer();
            boolean flag = (Boolean)this.depthTesting.getValue();
            BlockPos pos = this.blockPos;
            BlockPos pos2 = Globals.mc.gameRenderer.getMainCamera().blockPosition();
            Vec3 vec = Globals.mc.getCameraEntity().getDeltaMovement();
            if (!pos2.equals(pos) && !pos2.relative(Direction.getApproximateNearest(vec.x, vec.y, vec.z).getOpposite()).equals(pos)) {
               DrawMode drawMode = DrawMode.outline(this.thickness.getValue(), ColorUtils.transparency(this.colorSetting.getValueRGB(), 1.0F));
               if ((Boolean)this.fill.getValue()) {
                  drawMode = drawMode.withFill(this.colorSetting.getValueRGB());
               }

               renderer.begin(event.getMatrixStack());
               renderer.setDepthTest(flag);
               renderer.drawShape(this.expandedShape, pos.getX(), pos.getY(), pos.getZ(), drawMode);
               renderer.end();
            }
         }
      }
   }

   @Override
   public void onDisable() {
      IMixinGameRenderer gameRenderer = (IMixinGameRenderer)Globals.mc.gameRenderer;
      gameRenderer.setRenderBlockOutline(true);
   }

   public BlockOutline() {
      super("BlockOutline", "Highlights the block you are looking at", ModuleCategory.RENDER);
      ColorSetting colorSetting2 = new ColorSetting("Color", new Color(0, 255, 255, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.expandedShape = null;
      this.rawShape = null;
      this.blockPos = null;
      this.targetBlock = null;
      this.addAliases(new String[]{"BlockHighlight"});
      this.registerSettings(this.thickness, this.depthTesting, this.fill, this.colorSetting);
   }
}
