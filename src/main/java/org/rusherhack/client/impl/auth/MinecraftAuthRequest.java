package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class MinecraftAuthRequest extends AuthRequestBase {
   @SerializedName("SandboxId")
   private final String sandboxId;
   @SerializedName("UserTokens")
   private final String[] strings;

   public MinecraftAuthRequest(String str) {
      super();
      this.strings = new String[]{str};
      this.sandboxId = "RETAIL";
   }
}
