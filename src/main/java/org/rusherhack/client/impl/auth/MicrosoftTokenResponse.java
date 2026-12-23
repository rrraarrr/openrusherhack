package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class MicrosoftTokenResponse {
   @SerializedName("Token")
   public String token;
   @SerializedName("DisplayClaims")
   public XboxAuthResponse xboxAuthResponse;
   @SerializedName("XErr")
   public long xErr;
   private static final long b = -1L;

   private MicrosoftTokenResponse() {
      super();
      long l = b;

      this.xErr = l;
   }
}
