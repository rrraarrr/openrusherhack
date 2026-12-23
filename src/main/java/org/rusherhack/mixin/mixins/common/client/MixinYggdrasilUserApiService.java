package org.rusherhack.mixin.mixins.common.client;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import com.mojang.authlib.minecraft.UserApiService.UserFlag;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.yggdrasil.YggdrasilUserApiService;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(YggdrasilUserApiService.class)
public class MixinYggdrasilUserApiService {
   @Inject(method = "fetchProperties", at = @At("RETURN"), cancellable = true)
   private static void onFetchProperties(CallbackInfoReturnable<UserProperties> cir) {
      Builder builder = ImmutableSet.builder();
      builder.addAll(((UserProperties)cir.getReturnValue()).flags());
      builder.add(new UserFlag[]{UserFlag.CHAT_ALLOWED, UserFlag.REALMS_ALLOWED, UserFlag.SERVERS_ALLOWED});
      cir.setReturnValue(new UserProperties(builder.build(), Map.of()));
   }
}
