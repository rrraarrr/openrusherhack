package org.rusherhack.mixin.mixins.common.world;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData.BlockEntityTagOutput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientChunkCache.class)
public class MixinClientChunkCache {
   @Shadow
   @Final
   ClientLevel level;

   @Inject(method = "replaceWithPacketData", at = @At("HEAD"))
   private void preLoadChunk(
      int n, int n2, FriendlyByteBuf friendlyByteBuf, Map<Types, long[]> map, Consumer<BlockEntityTagOutput> consumer, CallbackInfoReturnable<LevelChunk> cir
   ) {
      MixinHelper.onLoadChunk(n, n2, this.level.getChunk(n, n2), cir, -1);
   }

   @Inject(
      method = "replaceWithPacketData",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;onChunkLoaded(Lnet/minecraft/world/level/ChunkPos;)V",
         shift = Shift.BEFORE
      )
   )
   private void onLoadChunk(
      int n,
      int n2,
      FriendlyByteBuf friendlyByteBuf,
      Map<Types, long[]> map,
      Consumer<BlockEntityTagOutput> consumer,
      CallbackInfoReturnable<LevelChunk> cir,
      @Local LevelChunk levelChunk
   ) {
      MixinHelper.onLoadChunk(n, n2, levelChunk, cir, 0);
   }

   @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
   private void postLoadChunk(
      int n, int n2, FriendlyByteBuf friendlyByteBuf, Map<Types, long[]> map, Consumer<BlockEntityTagOutput> consumer, CallbackInfoReturnable<LevelChunk> cir
   ) {
      MixinHelper.onLoadChunk(n, n2, this.level.getChunk(n, n2), cir, 1);
   }

   @Inject(method = "drop", at = @At("RETURN"))
   private void postUnloadChunk(ChunkPos chunkPos, CallbackInfo ci) {
      MixinHelper.onUnloadChunk(chunkPos.x, chunkPos.z, ci);
   }
}
