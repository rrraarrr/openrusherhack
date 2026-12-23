package org.rusherhack.core.utils;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;

public final class ColorUtils {
   public static final HashMap<String[], Color> COLOR_MAP = new HashMap<>();

   public static int getRainbowRGB(long l, float f, float f2, float f3) {
      long l2 = System.currentTimeMillis() + l;
      float f4 = Math.max(360.0F / (0.05F * f), 1.0F);
      return Color.HSBtoRGB((float)(l2 % (int)f4) / f4, f2, f3);
   }

   public static Color transparency(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public static Color getRainbow(long l, float f, float f2, float f3) {
      return new Color(getRainbowRGB(l, f, f2, f3));
   }

   public static int getHex(int n, int n2, int n3, int n4) {
      return n4 << 24 | n << 16 | n2 << 8 | n3;
   }

   public static int getGradientRGB(Color[] colors, long l, float f) {
      int[] ints = new int[colors.length];

      for (int i = 0; i < colors.length; ) {
         int n = i;
         int n2 = colors[i].getRGB();
         i++;
         ints[n] = n2;
      }

      return getGradientRGB(ints, l, f);
   }

   public static int transparency(int n, int n2) {
      return n2 << 24 | (n >> 16 & 0xFF) << 16 | (n >> 8 & 0xFF) << 8 | n & 0xFF;
   }

   public static int interpolateColor(int n, int n2, double d) {
      float[] floats = getRGBA(n);
      float[] floats2 = getRGBA(n2);
      double d2 = floats[0] + d * (floats2[0] - floats[0]);
      double d3 = floats[1];
      float f = floats2[1];
      double d4 = d3 + d * (f - floats[1]);
      double d5 = floats[2] + d * (floats2[2] - floats[2]);
      double d6 = floats[3] + d * (floats2[3] - floats[3]);
      double d7 = d2 * 255.0;
      double d8 = d4 * 255.0;
      double d9 = d5 * 255.0;
      double d10;
      return (int)(Math.round(d10 = d6 * 255.0) << 24 | Math.round(d7) << 16 | Math.round(d8) << 8 | Math.round(d9));
   }

   static {
      COLOR_MAP.put(new String[]{"black"}, Color.BLACK);
      COLOR_MAP.put(new String[]{"blue"}, Color.BLUE);
      COLOR_MAP.put(new String[]{"cyan"}, Color.CYAN);
      HashMap map = COLOR_MAP;
      String[] strings = new String[]{"darkgray", null};
      strings[1] = "darkgrey";
      map.put(strings, Color.DARK_GRAY);
      map = COLOR_MAP;
      strings = new String[]{"gray", null};
      strings[1] = "grey";
      map.put(strings, Color.GRAY);
      COLOR_MAP.put(new String[]{"green"}, Color.GREEN);
      COLOR_MAP.put(new String[]{"yellow"}, Color.YELLOW);
      COLOR_MAP.put(new String[]{"lightgray"}, Color.LIGHT_GRAY);
      COLOR_MAP.put(new String[]{"magenta"}, Color.MAGENTA);
      COLOR_MAP.put(new String[]{"purple"}, new Color(8323327));
      COLOR_MAP.put(new String[]{"orange"}, Color.ORANGE);
      COLOR_MAP.put(new String[]{"pink"}, Color.PINK);
      COLOR_MAP.put(new String[]{"red"}, Color.RED);
      COLOR_MAP.put(new String[]{"white"}, Color.WHITE);
   }

   public static Color parseColor(String str) {
      Color color = null;
      Iterator it = COLOR_MAP.keySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         String[] strings2 = strings = (String[])it.next();
         int n = strings2.length;

         for (int i = 0; i < n; i++) {
            if (strings2[i].equalsIgnoreCase(str)) {
               color = COLOR_MAP.get(strings);
               break;
            }
         }
      }

      if (color == null) {
         boolean flag = true;
         if (str.startsWith("#") && str.length() == 7) {
            flag = false;
         } else if (str.toLowerCase().startsWith("0x") && str.length() == 8) {
            flag = false;
         }

         try {
            return new Color(Long.decode(str).intValue(), flag);
         } catch (NumberFormatException e) {
         }
      }

      return color;
   }

   public static float[] getRGBA(int n) {
      float f = (n >> 24 & 0xFF) / 255.0F;
      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      float[] floats = new float[]{f2, 0.0F, 0.0F, 0.0F};
      floats[1] = f3;
      floats[2] = f4;
      floats[3] = f;
      return floats;
   }

   public static int transparency(int n, float f) {
      return transparency(n, (int)(f * 255.0F));
   }

   public static Color transparency(Color color, float f) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(f * 255.0F));
   }

   public static int getGradientRGB(int[] ints, long l, float f) {
      long l2 = System.currentTimeMillis() + l;
      float f2 = Math.max(360.0F / (0.05F * f), 1.0F);
      float f3;
      int n = (int)(f3 = (float)(l2 % (int)f2) / f2 * ints.length);
      float f4 = f3 - n;
      int n2 = ints[n];
      int n3 = ints[(n + 1) % ints.length];
      return interpolateColor(n2, n3, f4);
   }

   public static int blendColors(int[] ints, float f) {
      float f2;
      int n = (int)(f2 = f * ints.length);
      float f3 = f2 - n;
      int n2 = ints.length;
      int n3 = ints[Math.min(n, n2 - 1)];
      int n4 = ints[(n + 1) % ints.length];
      return interpolateColor(n3, n4, f3);
   }

   public static int brightness(int n, float f) {
      float[] floats;
      float f2 = (floats = Color.RGBtoHSB(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, (float[])null))[0];
      return Color.HSBtoRGB(f2, floats[1], floats[2] * f);
   }

   public static Color getGradient(Color[] colors, long l, float f) {
      int[] ints = new int[colors.length];

      for (int i = 0; i < colors.length; ) {
         int n = i;
         int n2 = colors[i].getRGB();
         i++;
         ints[n] = n2;
      }

      return new Color(getGradientRGB(ints, l, f));
   }
}
