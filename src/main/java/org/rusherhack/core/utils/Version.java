package org.rusherhack.core.utils;

public final class Version implements Comparable<Version> {
   private final int minor;
   private final int major;
   private final int patch;

   @Override
   public int hashCode() {
      return this.major * 10000 + this.minor * 100 + this.patch;
   }

   public int getPatch() {
      return this.patch;
   }

   public static Version fromString(String str) {
      String[] strings = str.replaceAll("[^0-9.]", "").split("\\.");
      int[] ints = new int[3];

      for (int i = 0; i < strings.length; ) {
         int n = i;
         int n2 = Integer.parseInt(strings[i]);
         i++;
         ints[n] = n2;
      }

      int n3 = ints[0];
      return new Version(n3, ints[1], ints[2]);
   }

   public int getMinor() {
      return this.minor;
   }

   public int compareTo(Version version) {
      if (this.major != version.major) {
         return this.major - version.major;
      }

      if (this.minor != version.minor) {
         return this.minor - version.minor;
      }

      if (this.patch != version.patch) {
         return this.patch - version.patch;
      }

      return 0;
   }

   public Version(int n, int n2, int n3) {
      this.major = n;
      this.minor = n2;
      this.patch = n3;
   }

   public String getString(boolean flag) {
      StringBuilder sb = new StringBuilder();
      sb.append(this.major);
      sb.append(".");
      sb.append(this.minor);
      if (flag || this.patch != 0) {
         sb.append(".");
         sb.append(this.patch);
      }

      return sb.toString();
   }

   public int getMajor() {
      return this.major;
   }

   @Override
   public String toString() {
      return this.getString(true);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof Version version) {
         if (this.major == version.major && this.minor == version.minor && this.patch == version.patch) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
