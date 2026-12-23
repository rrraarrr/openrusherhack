package org.rusherhack.client.impl.module.player;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventFovModifier;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class GhostHand extends ToggleableModule {
   private final ColorSetting color = new ColorSetting("Color", ColorUtils.transparency(Color.RED, 0.2F));
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final ColorSetting selectedColor = new ColorSetting("SelectedColor", ColorUtils.transparency(Color.GREEN, 0.2F));
   private List<BlockEntity> blockEntityList;

   @Subscribe
   private void onFovModifier(EventFovModifier event) {
      float f = event.getFovModifier();
      Vec3 vec = Globals.mc.player.getEyePosition(f);
      Vec3 vec2 = Globals.mc.player.getViewVector(f);
      double d = PlayerUtils.getBlockReach();
      Vec3 vec3 = vec.add(vec2.x * d, vec2.y * d, vec2.z * d);
      BlockHitResult hit;
      if ((hit = RaycastHelper.clipFiltered(new ClipContext(vec, vec3, Block.OUTLINE, Fluid.NONE, Globals.mc.player), a -> {
         GhostHand ghostHand = this;
         Iterator it = ghostHand.blockEntityList.iterator();

         while (it.hasNext()) {
            if (((BlockEntity)it.next()).getBlockPos().equals(a)) {
               return true;
            }
         }

         return false;
      })).getType() == Type.BLOCK) {
         Globals.mc.hitResult = hit;
      }
   }

   public GhostHand() {
      super("GhostHand", "Allows you to interact with blocks through walls", ModuleCategory.PLAYER);
      this.blockEntityList = new ArrayList<>();
      this.render.addSubSettings(this.color, this.selectedColor);
      this.registerSettings(new Setting[]{this.render});
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());

         for (Iterator it = this.blockEntityList.iterator(); it.hasNext(); ) {
            BlockEntity blockEntity;
            BlockPos pos = (blockEntity = (BlockEntity)it.next()).getBlockPos();
            HitResult hit = Globals.mc.hitResult;
            boolean flag = Globals.mc.hitResult instanceof BlockHitResult && ((BlockHitResult)hit).getBlockPos().equals(pos);

            VoxelShape shape = blockEntity.getBlockState().getShape(Globals.mc.level, pos);
            double x = pos.getX();
            double y = pos.getY();
            double z = pos.getZ();
            renderer.drawShape(shape, x, y, z, true, true, flag ? this.selectedColor.getValueRGB() : this.color.getValueRGB());
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.blockEntityList = this.findInteractableContainers();
   }

   private List<BlockEntity> findInteractableContainers() {
      ArrayList list = new ArrayList();
      Iterator it = WorldUtils.getBlockEntities(true).iterator();

      while (it.hasNext()) {
         BlockEntity blockEntity;
         if ((blockEntity = (BlockEntity)it.next()) == null) {
         } else if (!(blockEntity instanceof MenuProvider) && !(blockEntity instanceof EnderChestBlockEntity)) {
         } else {
            if (RotationHelper.eyeDistanceTo(blockEntity.getBlockPos()) - 1.74 > PlayerUtils.getBlockReach()) {
               return list;
            }

            BlockPos pos = blockEntity.getBlockPos();
            if (InteractionHelper.getInteractBlockHit(pos, true, false, PlayerUtils.getBlockReach()) == null) {
            } else {
               list.add(blockEntity);
            }
         }
      }

      return list;
   }
}
