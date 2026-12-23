package org.rusherhack.client.impl.auth;

public final class XstsAuth extends XboxAuthRequest {
   public XstsAuth(String str) {
      super("rp://api.minecraftservices.com/", "JWT", new MinecraftAuthRequest(str));
   }
}
