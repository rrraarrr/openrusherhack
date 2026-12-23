package org.rusherhack.client.api.accessors.client;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.DeltaTracker.Timer;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface IMixinMinecraft {
   @Accessor("deltaTracker")
   Timer getTimer();

   @Accessor
   int getRightClickDelay();

   @Accessor("rightClickDelay")
   void setRightClickDelay(int n);

   @Invoker("startUseItem")
   void invokeStartUseItem();

   @Accessor("user")
   @Mutable
   void setUser(User user);

   @Accessor("playerSocialManager")
   @Mutable
   void setPlayerSocialManager(PlayerSocialManager playerSocialManager);

   @Accessor("profileKeyPairManager")
   @Mutable
   void setProfileKeyPairManager(ProfileKeyPairManager profileKeyPairManager);

   @Accessor("reportingContext")
   @Mutable
   void setReportingContext(ReportingContext reportingContext);

   @Accessor("userApiService")
   @Mutable
   void setUserApiService(UserApiService userApiService);

   @Invoker("createUserApiService")
   UserApiService invokeCreateUserApiService(YggdrasilAuthenticationService yggdrasilAuthenticationService, GameConfig gameConfig);
}
