package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class MicrosoftDeviceCodeResponse extends AuthResponseBase {
   @SerializedName("access_token")
   public String accessToken;
   @SerializedName("refresh_token")
   public String refreshToken;

   private MicrosoftDeviceCodeResponse() {
   }
}
