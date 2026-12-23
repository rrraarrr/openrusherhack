package org.rusherhack.client;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;
import org.apache.commons.codec.binary.Base64;

public final class MojangSessionHelper {
   private static Cipher cipher;
   private static KeySpec keySpec;
   public static final String ALGORITHM = "DESede";
   private static byte[] bytes;
   private static SecretKey secretKey;
   private static SecretKeyFactory secretKeyFactory;

   public static String sha1Hex(String str) {
      try {
         MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
         byte[] bytes2 = str.getBytes(StandardCharsets.ISO_8859_1);
         int n = str.length();
         byte b = 0;
         messageDigest.update(bytes2, b, n);
         return bytesToHex(messageDigest.digest());
      } catch (java.security.NoSuchAlgorithmException e) {
         throw new RuntimeException(e);
      }
   }

   static {
      try {
         bytes = "ThisIstesttaThisIstestta".getBytes("UTF8");
         keySpec = new DESedeKeySpec(bytes);
         secretKeyFactory = SecretKeyFactory.getInstance("DESede");
         cipher = Cipher.getInstance("DESede");
         secretKey = secretKeyFactory.generateSecret(keySpec);
      } catch (Throwable e) {
      }
   }

   public static String bytesToHex(byte[] bytes2) {
      StringBuilder sb = new StringBuilder();
      int n = bytes2.length;

      int n2;
      for (int i = n2 = 0; i < n; i = ++n2) {
         byte b;
         int n3 = (b = bytes2[n2]) >>> 2 & 15;
         int n4 = 0;

         do {
            byte b2;
            if (n3 <= 9) {
               b2 = b;
               sb.append((char)(48 + n3));
            } else {
               sb.append((char)(97 + (n3 - 10)));
               b2 = b;
            }

            n3 = b2 & 15;
            i = n4;
            n4++;
         } while (i < 1);
      }

      return sb.toString();
   }

   public static String decrypt(String str) {
      Object obj = null;

      try {
         cipher.init(2, secretKey);
         byte[] bytes2 = Base64.decodeBase64(str);
         byte[] bytes3 = cipher.doFinal(bytes2);
         return new String(bytes3);
      } catch (Exception e) {
         return (String)obj;
      }
   }

   public static String encrypt(String str) {
      Object obj = null;

      try {
         cipher.init(1, secretKey);
         byte[] bytes2 = str.getBytes("UTF8");
         byte[] bytes3 = cipher.doFinal(bytes2);
         return new String(Base64.encodeBase64(bytes3));
      } catch (Exception e) {
         return (String)obj;
      }
   }
}
