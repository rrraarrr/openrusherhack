package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class MinecraftAuthToken {
   @SerializedName("identityToken")
   private final String identityToken;

   public MinecraftAuthToken(String str, String str2) {
      super();
      this.identityToken = "XBL3.0 x=" + str + ";" + str2;
   }
}
