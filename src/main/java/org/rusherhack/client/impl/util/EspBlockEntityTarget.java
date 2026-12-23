package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.module.render.ESP;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;

public final class EspBlockEntityTarget implements IEspTarget {
   public final ESP eSP;
   private final BlockEntity blockEntity;

   @Override
   public int getColor() {
      return ColorsModule.INSTANCE.getBlockEntityColor(this.blockEntity, this.eSP.colorMode.getValue()).getRGB();
   }

   public BlockEntity getBlockEntity() {
      return this.blockEntity;
   }

   @Override
   public AABB getBox() {
      VoxelShape shape;
      return (shape = this.blockEntity.getBlockState().getShape(Globals.mc.level, this.blockEntity.getBlockPos())).isEmpty()
         ? Shapes.block().bounds().move(this.blockEntity.getBlockPos())
         : shape.bounds().move(this.blockEntity.getBlockPos());
   }

   @Override
   public String getName() {
      return Component.translatable(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(this.blockEntity.getType()).toLanguageKey()).getString();
   }

   @Override
   public Vec3 getCenter() {
      return this.blockEntity.getBlockPos().getCenter();
   }

   public EspBlockEntityTarget(ESP esp, BlockEntity blockEntity2) {
      this.eSP = esp;
      this.blockEntity = blockEntity2;
   }
}
