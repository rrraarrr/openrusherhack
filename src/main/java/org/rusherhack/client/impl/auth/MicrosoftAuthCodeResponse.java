package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;

public final class MicrosoftAuthCodeResponse extends AuthResponseBase {
   public String refreshToken;
   @SerializedName("access_token")
   public String accessToken;
   @SerializedName("username")
   public String username;
}
