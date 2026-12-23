package org.rusherhack.client;

public final class BuildInfo {
   public static final String VERSION = "v2.0.8" + ("42b17c3c".isEmpty() ? "-dev" : "");
   public static final String BASE_VERSION;
   public static final String NAME;

   static {
      String[] strings = new String[]{"42b17c3c", "rusherhack", "k\u000e#\u001c", "v2.0.8", "v2.0.8"};
      NAME = strings[1];
      BASE_VERSION = strings[3];
   }
}
