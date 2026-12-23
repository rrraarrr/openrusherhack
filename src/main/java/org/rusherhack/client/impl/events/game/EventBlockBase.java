package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.core.event.type.EventCancellable;

public abstract class EventBlockBase extends EventCancellable {
   @Nullable
   private final Direction direction;
   private final BlockPos blockPos;

   public Direction getDirection() {
      return this.direction;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public EventBlockBase(BlockPos pos, Direction dir) {
      this.blockPos = pos;
      this.direction = dir;
   }
}
