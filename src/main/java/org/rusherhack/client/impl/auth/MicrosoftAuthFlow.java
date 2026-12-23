package org.rusherhack.client.impl.auth;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import java.net.URI;
import java.net.http.HttpResponse;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.client.api.utils.WebUtils$FormBuilder;
import org.rusherhack.core.logging.Logger;

public final class MicrosoftAuthFlow {
   private static final URI uRI = URI.create("https://api.minecraftservices.com/authentication/login_with_xbox");
   private AltAccount y;
   private static final URI uRI2 = URI.create("https://user.auth.xboxlive.com/user/authenticate");
   private static final URI uRI3 = URI.create("https://login.live.com/oauth20_token.srf");
   private String username;
   private String token;
   private static final URI uRI4 = URI.create("https://api.minecraftservices.com/minecraft/profile");
   public static final String CLIENT_ID = "29868cb5-1806-403e-b176-d3dcd76f3abb";
   private String accessToken = "";
   private static final URI uRI5 = URI.create("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode");
   private GameProfile gameProfile;
   private static final URI uRI6 = URI.create("https://xsts.auth.xboxlive.com/xsts/authorize");
   private static final URI uRI7 = URI.create("https://api.minecraftservices.com/entitlements/mcstore");
   private static final URI uRI8 = URI.create("https://login.microsoftonline.com/consumers/oauth2/v2.0/token");

   private void fetchMinecraftProfile() {
      MinecraftProfileResponse minecraftProfileResponse;
      MinecraftProfileResponse minecraftProfileResponse2 = minecraftProfileResponse = WebUtils.sendRequest(
            WebUtils.newRequestBuilder(uRI4).header("Authorization", "Bearer " + this.accessToken).build(), WebUtils.ofJson(MinecraftProfileResponse.class)
         )
         .body();
      this.gameProfile = new GameProfile(minecraftProfileResponse.uUID, minecraftProfileResponse.name);
      this.setUsername(minecraftProfileResponse2.name);
   }

   public void applyAuthResponse(MicrosoftAuthCodeResponse microsoftAuthCodeResponse) {
      this.accessToken = microsoftAuthCodeResponse.accessToken;
      this.fetchMinecraftProfile();
      if (this.y != null) {
         this.y.username = this.y.alias = this.getUsername();
         this.y.password = "refresh_token:" + microsoftAuthCodeResponse.refreshToken;
      }
   }

   public MicrosoftAuthFlow() {
      this.y = null;
   }

   public void login() throws AuthenticationException {
      MicrosoftAuthCodeResponse microsoftAuthCodeResponse = null;
      boolean flag = !(!this.getUsername().isEmpty() && this.getUsername() != null || !this.getToken().isEmpty() && this.getToken() != null);

      boolean flag2 = flag;
      if (!flag2 && !this.accessToken.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (!flag2 && this.getToken() != null && !this.getToken().isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag4 = flag;
      if (!flag3 && !flag4) {
      }

      MicrosoftAuthCodeResponse microsoftAuthCodeResponse2;
      label47: {
         microsoftAuthCodeResponse2 = null;
         label46:
         if (flag3) {
            String str = this.accessToken;

            try {
               microsoftAuthCodeResponse2 = this.loginWithRefreshToken(str);
            } catch (AuthenticationException e2) {
               Logger logger = RusherHackClient.logger;
               Object[] args = new Object[]{e2.getMessage(), null};
               args[1] = e2;
               logger.error("Failed to login with refresh token: {0}", args);
               break label46;
            }

            microsoftAuthCodeResponse = microsoftAuthCodeResponse2;
            break label47;
         }

         microsoftAuthCodeResponse = microsoftAuthCodeResponse2;
      }

      if (microsoftAuthCodeResponse == null) {
         throw new AuthenticationException("Failed to log in. Please try re-adding this account!");
      }

      try {
         this.applyAuthResponse(microsoftAuthCodeResponse2);
      } catch (Throwable e3) {
         throw new AuthenticationException("Failed to log in: " + e3.getMessage());
      }
   }

   private MicrosoftAuthCodeResponse loginWithRefreshToken(String str) throws AuthenticationException {

      try {
         MicrosoftDeviceCodeResponse microsoftDeviceCodeResponse;
         if ((microsoftDeviceCodeResponse = WebUtils.sendRequest(
                  WebUtils.newFormPostRequest(
                        uRI3,
                        WebUtils$FormBuilder.create()
                           .add("client_id", "29868cb5-1806-403e-b176-d3dcd76f3abb")
                           .add("refresh_token", str)
                           .add("grant_type", "refresh_token")
                     )
                     .build(),
                  WebUtils.ofJson(MicrosoftDeviceCodeResponse.class)
               )
               .body())
            .hasError()) {
            Object[] args = new Object[]{microsoftDeviceCodeResponse.error, null};
            args[1] = microsoftDeviceCodeResponse.errorDescription;
            throw new Exception(String.format("Error %s: %s", args));
         } else {
            return this.exchangeMicrosoftToken("d=" + microsoftDeviceCodeResponse.accessToken, microsoftDeviceCodeResponse.refreshToken);
         }
      } catch (Throwable e2) {
         throw new AuthenticationException("Failed to log in with token.", e2);
      }
   }

   public String getUsername() {
      return this.username;
   }

   public void setToken(String str) {
      this.token = str;
   }

   public void loadAccount(AltAccount altAccount) {
      this.y = altAccount;
      this.setUsername(altAccount.username);
      this.setToken(altAccount.password);
      if (altAccount.isRefreshToken()) {
         this.accessToken = altAccount.getRefreshToken();
      }
   }

   public String getL() {
      return this.accessToken;
   }

   public String getToken() {
      return this.token;
   }

   public MicrosoftAuthToken requestDeviceCode() throws Exception {
      HttpResponse httpResponse;
      if ((httpResponse = WebUtils.sendRequest(
               WebUtils.newFormPostRequest(
                     uRI5,
                     WebUtils$FormBuilder.create().add("client_id", "29868cb5-1806-403e-b176-d3dcd76f3abb").add("scope", "XboxLive.signin offline_access")
                  )
                  .build(),
               WebUtils.ofJson(MicrosoftAuthToken.class)
            ))
            .statusCode()
         != 200) {
         throw new Exception("Unexpected response from " + uRI5);
      } else {
         return (MicrosoftAuthToken)httpResponse.body();
      }
   }

   public MicrosoftAuthCodeResponse pollDeviceCode(String str) throws AuthenticationException {
      MicrosoftDeviceCodeResponse microsoftDeviceCodeResponse;
      if ((microsoftDeviceCodeResponse = WebUtils.sendRequest(
               WebUtils.newFormPostRequest(
                     uRI8,
                     WebUtils$FormBuilder.create()
                        .add("client_id", "29868cb5-1806-403e-b176-d3dcd76f3abb")
                        .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                        .add("device_code", str)
                  )
                  .build(),
               WebUtils.ofJson(MicrosoftDeviceCodeResponse.class)
            )
            .body())
         .hasError()) {
         if (microsoftDeviceCodeResponse.error.equalsIgnoreCase("authorization_pending")) {
            return null;
         }

         Object[] args = new Object[]{microsoftDeviceCodeResponse.error, null};
         args[1] = microsoftDeviceCodeResponse.errorDescription;
         throw new AuthenticationException(String.format("Error %s: %s", args));
      } else if (microsoftDeviceCodeResponse.accessToken != null && microsoftDeviceCodeResponse.refreshToken != null) {
         return this.exchangeMicrosoftToken("d=" + microsoftDeviceCodeResponse.accessToken, microsoftDeviceCodeResponse.refreshToken);
      } else {
         throw new AuthenticationException("Unexpected response error.");
      }
   }

   private MicrosoftAuthCodeResponse exchangeMicrosoftToken(String str, String str2) throws AuthenticationException {
      MicrosoftTokenResponse microsoftTokenResponse = WebUtils.sendRequest(
            WebUtils.newJsonPostRequest(uRI2, WebUtils.GSON.toJson(new XboxLiveAuth(str))).header("Accept", "application/json").build(),
            WebUtils.ofJson(MicrosoftTokenResponse.class)
         )
         .body();
      MicrosoftTokenResponse microsoftTokenResponse2;
      if ((microsoftTokenResponse2 = WebUtils.sendRequest(
                  WebUtils.newJsonPostRequest(uRI6, WebUtils.GSON.toJson(new XstsAuth(microsoftTokenResponse.token))).header("Accept", "application/json").build(),
                  WebUtils.ofJson(MicrosoftTokenResponse.class)
               )
               .body())
            .xErr
         != -1L) {
         if (microsoftTokenResponse2.xErr == 2148916227L) {
            throw new AuthenticationException("The account is banned from Xbox.");
         } else if (microsoftTokenResponse2.xErr == 2148916233L) {
            throw new AuthenticationException("No Xbox account found, please login through minecraft.net to create one.");
         } else if (microsoftTokenResponse2.xErr == 2148916235L) {
            throw new AuthenticationException("The account is from a country where Xbox Live is not available.");
         } else if (microsoftTokenResponse2.xErr == 2148916236L || microsoftTokenResponse2.xErr == 2148916237L) {
            throw new AuthenticationException("The account needs adult verification.");
         } else if (microsoftTokenResponse2.xErr == 2148916238L) {
            throw new AuthenticationException("The account is a child (under 18) and cannot proceed unless the account is added to a Family by an adult.");
         } else {
            throw new AuthenticationException("XSTS Error: " + microsoftTokenResponse2.xErr);
         }
      } else {
         MicrosoftAuthCodeResponse microsoftAuthCodeResponse = WebUtils.sendRequest(
               WebUtils.newJsonPostRequest(uRI, WebUtils.GSON.toJson(new MinecraftAuthToken(microsoftTokenResponse.xboxAuthResponse.xui[0].userHash, microsoftTokenResponse2.token)))
                  .header("Accept", "application/json")
                  .build(),
               WebUtils.ofJson(MicrosoftAuthCodeResponse.class)
            )
            .body();
         JsonArray array;
         if ((
                  array = WebUtils.sendRequest(
                        WebUtils.newRequestBuilder(uRI7).header("Authorization", "Bearer " + microsoftAuthCodeResponse.accessToken).build(), WebUtils.ofJson(JsonObject.class)
                     )
                     .body()
                     .getAsJsonArray("items")
               )
               != null
            && !array.isEmpty()) {
            microsoftAuthCodeResponse.refreshToken = str2;
            return microsoftAuthCodeResponse;
         } else {
            throw new AuthenticationException("The account does not own Minecraft!");
         }
      }
   }

   public void setUsername(String str) {
      this.username = str;
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }
}
