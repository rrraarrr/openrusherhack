package org.rusherhack.client.impl.auth;

import com.google.gson.annotations.SerializedName;
import java.net.URI;

public final class MicrosoftAuthToken {
   @SerializedName("device_code")
   public String deviceCode;
   @SerializedName("user_code")
   public String userCode;
   @SerializedName("expires_in")
   public int expiresIn;
   @SerializedName("interval")
   public int interval;
   @SerializedName("verification_uri")
   public URI uRI;
   @SerializedName("message")
   public String message;
}
