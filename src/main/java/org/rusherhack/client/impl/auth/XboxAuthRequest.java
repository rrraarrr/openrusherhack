package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public abstract class XboxAuthRequest {
   @SerializedName("Properties")
   private final AuthRequestBase authRequestBase;
   @SerializedName("TokenType")
   private final String tokenType;
   @SerializedName("RelyingParty")
   private final String relyingParty;

   XboxAuthRequest(String str, String str2, AuthRequestBase authRequestBase2) {
      this.relyingParty = str;
      this.tokenType = str2;
      this.authRequestBase = authRequestBase2;
   }
}
