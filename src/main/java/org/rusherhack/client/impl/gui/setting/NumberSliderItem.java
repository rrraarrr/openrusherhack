package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import java.awt.Color;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.local.LocalAccess;

public final class NumberSliderItem extends SettingRowBase<NumberSetting<?>> {
   private boolean U = false;
   private double displayProgress = 0.0;
   private boolean editing = false;
   private final Animation animation;
   private String inputBuffer;
   private static final long z = 500L;
   private static final Object[] R = null;
   private static final String[] S = null;

   @Override
   public String getLabelText() {
      return this.editing ? this.inputBuffer + "_" : ((NumberSetting)super.setting).getDisplayName();
   }

   @Override
   public boolean charTyped(char ch) {
      if (!this.editing) {
         return super.charTyped(ch);
      }

      label23: {
         if (!Character.isDigit(ch) && ch != '.' && ch != '-') {
            break label23;
         }

         this.inputBuffer = this.inputBuffer + ch;
      }

      return true;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (this.editing) {
         switch (n) {
            case 256:
            case 257:
               this.editing = false;

               try {
                  this.applyInput();
               } catch (NumberFormatException e) {
                  this.animation.restart().play();
               }

               return true;
            case 258:
            default:
               return true;
            case 259:
               if (this.inputBuffer.length() > 0) {
                  String str = this.inputBuffer;
                  int n4 = this.inputBuffer.length();
                  this.inputBuffer = str.substring(0, n4 - 1);
               }

               return true;
         }
      } else {
         return super.keyTyped(n, n2, n3);
      }
   }

   public NumberSliderItem(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, NumberSetting<?> setting) {
      super(panelBase, classicPanelItem, setting);
      this.animation = new Animation(Easing.SINE_PULSE, z);
      this.inputBuffer = "";
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2)) {
         switch (n) {
            case 0:
               boolean flag = false;
               this.U = true;
               return true;
            case 2:
               this.editing = true;
               this.inputBuffer = ((Number)((NumberSetting)super.setting).getValue()).toString();
               return true;
            default:
               boolean flag2 = this.editing;

               label26: {
                  if (!flag2) {
                     break label26;
                  }

                  this.editing = false;
                  this.applyInput();
               }

               return true;
         }
      } else {
         if (!this.editing) {
            return super.mouseClicked(d, d2, n);
         }

         this.editing = false;
         this.applyInput();
         return super.mouseClicked(d, d2, n);
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {

      label23: {
         if (n != 0) {
            break label23;
         }

         if (this.U) {
            this.U = false;
         }
      }

      super.mouseReleased(d, d2, n);
   }

   @Override
   public boolean drawBackground() {
      return false;
   }

   @Override
   public String getValueText() {
      return this.editing ? "" : ((NumberSetting)super.setting).getDisplayValue();
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getPanel().getRenderer();
      this.getPanel().getFontRenderer();
      int n = this.backgroundColor = this.getBackgroundColor(d, d2);
      Number number = ((NumberSetting)this.setting).getMinimum();
      Number number2 = ((NumberSetting)this.setting).getMaximum();
      if (this.U) {
         double d3 = (d - this.getX()) / this.getWidth();
         double d4 = MathUtils.clamp(
            MathUtils.round(number.doubleValue() + (number2.doubleValue() - number.doubleValue()) * d3, 2), number.doubleValue(), number2.doubleValue()
         );
         NumberSetting setting = (NumberSetting)this.setting;
         setting.setValue(d4, true, true);
      }

      renderer.drawRectangle(0.0, 0.0, this.getWidth(), this.getHeight(false), ClassicPanelItem.color2.getRGB());
      double d5 = (((Number)((NumberSetting)this.setting).getValue()).doubleValue() - number.doubleValue()) / (number2.doubleValue() - number.doubleValue());
      this.displayProgress = (float)MathUtils.interpolate(d5, this.displayProgress, 0.2);
      double d6 = MathUtils.clamp(this.getWidth() * this.displayProgress, 0.0, this.getWidth());
      renderer.drawRectangle(0.0, 0.0, MathUtils.round(d6, 0.1), this.getHeight(false), n);
      if (this.animation.isPlaying()) {
         double d7 = this.animation.get();
         renderer.drawRectangle(
            0.0, 0.0, this.getWidth(), this.getHeight(false), ColorUtils.transparency(Color.RED, (int)Math.max(255.0 * d7, 100.0)).getRGB()
         );
      }

      super.render(context, d, d2);
   }

   private void applyInput() {

      try {
         ((NumberSetting)this.setting).setValue(Double.parseDouble(this.inputBuffer));
      } catch (NumberFormatException e) {
         Logger logger = RusherHackClient.logger;
         Object[] args = new Object[]{this.inputBuffer, null};
         args[1] = e;
         logger.error("Failed to parse double: {0}", args);
      }
   }

   private static int G(long l, long l2) {
      long l3 = l ^ (l2 << 48 | l2);
      int n = (int)(l3 >>> 46);
      if (S[n] != null) {
         return n;
      }

      Object obj = R[n];
      if (!(obj instanceof String)) {
         return n;
      }


      byte b = switch ((int)(l3 >>> 42 & 63L)) {
         case 0 -> 25;
         case 1 -> 7;
         case 2 -> 38;
         case 3 -> 34;
         case 4 -> 62;
         case 5 -> 63;
         case 6 -> 30;
         case 7 -> 56;
         case 8 -> 1;
         case 9 -> 40;
         case 10 -> 54;
         case 11 -> 47;
         case 12 -> 0;
         case 13 -> 35;
         case 14 -> 48;
         case 15 -> 4;
         case 16 -> 6;
         case 17 -> 42;
         case 18 -> 49;
         case 19 -> 24;
         case 20 -> 22;
         case 21 -> 46;
         case 22 -> 13;
         case 23 -> 3;
         case 24 -> 29;
         case 25 -> 58;
         case 26 -> 16;
         case 27 -> 61;
         case 28 -> 23;
         case 29 -> 60;
         case 30 -> 5;
         case 31 -> 26;
         case 32 -> 32;
         case 33 -> 36;
         case 34 -> 14;
         case 35 -> 53;
         case 36 -> 50;
         case 37 -> 12;
         case 38 -> 8;
         case 39 -> 9;
         case 40 -> 51;
         case 41 -> 41;
         case 42 -> 43;
         case 43 -> 39;
         case 44 -> 20;
         case 45 -> 18;
         case 46 -> 37;
         case 47 -> 52;
         case 48 -> 45;
         case 49 -> 19;
         case 50 -> 28;
         case 51 -> 17;
         case 52 -> 27;
         case 53 -> 10;
         case 54 -> 11;
         case 55 -> 31;
         case 56 -> 2;
         case 57 -> 44;
         case 58 -> 55;
         case 59 -> 33;
         case 60 -> 15;
         case 61 -> 21;
         case 62 -> 57;
         default -> 59;
      };
      int[] ints = new int[6];

      for (int i = 0; i < 6; i++) {
         int n2 = 7 * (5 - i);
         int n3 = (int)(l3 >>> n2 & 127L);
         int n4 = n3 - b;
         if (n4 < 0) {
            n4 += 128;
         }

         ints[i] = n4;
      }

      char[] chars = ((String)obj).toCharArray();

      for (int j = 0; j < chars.length; j++) {
         int n5 = ints[j % ints.length];
         if (n5 == 0) {
            break;
         }

         chars[j] = (char)(chars[j] ^ n5);
      }

      S[n] = new String(chars);
      return n;
   }

   private static Class H(long l, long l2) {
      int n = G(l, l2);
      Object obj = R[n];

      try {
         if (obj instanceof String) {
            Class cls = Class.forName(S[n]);
            R[n] = cls;
            return cls;
         }
      } catch (Exception e) {
         throw new RuntimeException(e.toString());
      }

      return (Class)obj;
   }

   private static Field q(Class cls, String str, Class cls2) {
      for (Field field : cls.getDeclaredFields()) {
         if (field.getName().equals(str) && field.getType() == cls2) {
            return field;
         }
      }

      return null;
   }

   private static Field r(Class cls, String str, Class cls2) {
      Field field = q(cls, str, cls2);
      if (field != null) {
         return field;
      }

      Class[] classArray = cls.getInterfaces();
      if (classArray != null) {
         for (int i = 0; i < classArray.length; i++) {
            Field field2 = r(classArray[i], str, cls2);
            if (field2 != null) {
               return field2;
            }
         }
      }

      return null;
   }

   private static Field I(long l, long l2) {
      int n = G(l, l2);
      Object obj = R[n];
      if (!(obj instanceof String)) {
         return (Field)obj;
      }

      String str = S[n];
      int n2 = str.indexOf(8);
      Class cls = H(Long.parseLong(str.substring(0, n2), 36), 0L);
      int n3 = str.indexOf(8, ++n2);
      String str2 = str.substring(n2, n3);
      Class cls2 = H(Long.parseLong(str.substring(++n3), 36), 0L);
      Class cls3 = cls;

      while (true) {
         Field field = q(cls3, str2, cls2);
         if (field != null) {
            R[n] = field;
            return field;
         }

         Class[] classArray = cls3.getInterfaces();
         if (classArray != null) {
            for (int i = 0; i < classArray.length; i++) {
               Field field2 = r(classArray[i], str2, cls2);
               if (field2 != null) {
                  R[n] = field2;
                  return field2;
               }
            }
         }

         if (cls3.getName().equals("java.lang.Object")) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchFieldException in ").append(cls.getName()).append(' ').append(cls2.getName()).append(' ').append(str2);
            throw new RuntimeException(stringBuffer.toString());
         }

         cls3 = cls3.getSuperclass();
         if (cls3 == null) {
            cls3 = H(710088946475462L, 0L);
         }
      }
   }

   private static Method q(Class cls, String str, Class cls2, int n, Class[] classArray) {
      label33:
      for (Method method : cls.getDeclaredMethods()) {
         if (method.getName().equals(str) && method.getReturnType() == cls2) {
            Class[] classArray2 = method.getParameterTypes();
            if (classArray2.length == n) {
               for (int i = 0; i < n; i++) {
                  if (classArray2[i] != classArray[i]) {
                     continue label33;
                  }
               }

               return method;
            }
         }
      }

      return null;
   }

   private static Method r(Class cls, String str, Class cls2, int n, Class[] classArray) {
      Method method = q(cls, str, cls2, n, classArray);
      if (method != null) {
         return method;
      }

      Class[] classArray2 = cls.getInterfaces();
      if (classArray2 != null) {
         for (int i = 0; i < classArray2.length; i++) {
            Method method2 = r(classArray2[i], str, cls2, n, classArray);
            if (method2 != null) {
               return method2;
            }
         }
      }

      return null;
   }

   private static Method J(long l, long l2) {
      int n = G(l, l2);
      Object obj = R[n];
      if (!(obj instanceof String)) {
         return (Method)obj;
      }

      String str = S[n];
      int n2 = str.indexOf(8);
      Class cls = H(Long.parseLong(str.substring(0, n2), 36), 0L);
      int n3 = str.indexOf(8, ++n2);
      String str2 = str.substring(n2, n3);
      int n4 = -1;
      int n5 = n3;

      do {
         n4++;
         n5++;
      } while ((n5 = str.indexOf(8, n5)) > -1);

      int n6;
      Class[] classArray = new Class[n6 = n4 - 1];
      Class cls2 = null;
      int n7 = n3 + 1;

      for (int i = 0; i < n4; i++) {
         int n8 = str.indexOf(8, n7);
         cls2 = H(Long.parseLong(str.substring(n7, n8), 36), 0L);
         if (i < n6) {
            classArray[i] = cls2;
         }

         n7 = n8 + 1;
      }

      Class cls3 = cls;

      while (true) {
         Method method = q(cls3, str2, cls2, n6, classArray);
         if (method != null) {
            R[n] = method;
            return method;
         }

         if (cls3.getName().equals("java.lang.Object")) {
            break;
         }

         if ((cls3 = cls3.getSuperclass()) == null) {
            Class cls4 = H(710088946475462L, 0L);
            break;
         }
      }

      Class cls5 = cls;

      while (true) {
         Class[] classArray2;
         if ((classArray2 = cls5.getInterfaces()) != null) {
            for (int j = 0; j < classArray2.length; j++) {
               Method method2 = r(classArray2[j], str2, cls2, n6, classArray);
               if (method2 != null) {
                  R[n] = method2;
                  return method2;
               }
            }
         }

         if (cls5.getName().equals("java.lang.Object")) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchMethodException in ").append(cls.getName()).append(' ').append(cls2.getName()).append(' ').append(str2).append('(');
            int n9 = 0;

            while (n9 < n6) {
               stringBuffer.append(classArray[n9].getName());
               if (++n9 < n6) {
                  stringBuffer.append(", ");
               }
            }

            stringBuffer.append(')');
            throw new RuntimeException(stringBuffer.toString());
         }

         if ((cls5 = cls5.getSuperclass()) == null) {
            cls5 = H(710088946475462L, 0L);
         }
      }
   }

   private static MethodHandle i(Lookup lookup, MutableCallSite mutableCallSite, String str, MethodType methodType, long l, long l2) {
      char ch = str.charAt(0);
      Field field = null;
      Method method = null;

      try {
         MethodHandle methodHandle;
         if (ch != 'U' && ch != 210 && ch != 'j' && ch != 'Z') {
            method = J(l, l2);
            Class cls = method.getDeclaringClass();
            String name = method.getName();
            MethodType methodType2 = MethodType.methodType(method.getReturnType(), method.getParameterTypes());
            if (ch == 'r') {
               methodHandle = LocalAccess.findVirtual(lookup, cls, name, methodType2);
            } else if (ch == 'u') {
               methodHandle = LocalAccess.findStatic(lookup, cls, name, methodType2);
            } else {
               methodHandle = LocalAccess.findSpecial(lookup, cls, name, methodType2, cls);
            }
         } else {
            field = I(l, l2);
            Class cls2 = field.getDeclaringClass();
            String name2 = field.getName();
            Class cls3 = field.getType();
            if (ch == 'U') {
               methodHandle = lookup.findGetter(cls2, name2, cls3);
            } else if (ch == 210) {
               methodHandle = lookup.findSetter(cls2, name2, cls3);
            } else if (ch == 'j') {
               methodHandle = lookup.findStaticGetter(cls2, name2, cls3);
            } else {
               methodHandle = lookup.findStaticSetter(cls2, name2, cls3);
            }
         }

         return MethodHandles.dropArguments(methodHandle, methodType.parameterCount() - 2, long.class, long.class);
      } catch (Exception e) {
         StringBuilder sb = new StringBuilder();
         sb.append(e.getClass().getName())
            .append(" : ")
            .append(field != null ? field.toString() : (method != null ? method.toString() : " null "))
            .append(" : ")
            .append(e.toString());
         throw new RuntimeException(sb.toString());
      }
   }

   private static Object i(Lookup lookup, MutableCallSite mutableCallSite, String str, MethodType methodType, Object[] args) throws Throwable {
      int n = args.length - 2;
      long l = (Long)args[n];
      long l2 = (Long)args[++n];
      MethodHandle methodHandle = i(lookup, mutableCallSite, str, methodType, l, l2);
      mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
      return (Object)methodHandle.asSpreader(Object[].class, args.length).invoke(args);
   }

   private static CallSite l(Lookup lookup, String str, MethodType methodType) {
      throw new UnsupportedOperationException("org/rusherhack/client/impl/Ç : " + str + " : " + methodType.toString());
   }
}
