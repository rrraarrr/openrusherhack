package org.rusherhack.client.api.accessors.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PoseStack.class)
public interface IMixinPoseStack {
   @Accessor("poses")
   List<Pose> getPoseStack();

   @Accessor("poses")
   @Mutable
   void setPoseStack(List<Pose> list);
}
