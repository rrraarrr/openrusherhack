package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class XboxTokenRequest extends AuthRequestBase {
   @SerializedName("AuthMethod")
   private final String authMethod = "RPS";
   @SerializedName("RpsTicket")
   private final String rpsTicket;
   @SerializedName("SiteName")
   private final String siteName = "user.auth.xboxlive.com";

   public XboxTokenRequest(String str) {
      this.rpsTicket = str;
   }
}
