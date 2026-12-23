package org.rusherhack.client;

import java.io.DataOutput;
import java.io.UTFDataFormatException;
import java.util.Objects;

public final class TooltipDataOutput implements DataOutput {
   private int byteCount;
   public static final TooltipDataOutput tooltipDataOutput = new TooltipDataOutput();

   @Override
   public void writeBoolean(boolean flag) {
      this.addBytes(1);
   }

   @Override
   public void write(byte[] bytes) {
      Objects.requireNonNull(bytes, "b");
      this.addBytes(bytes.length);
   }

   public void reset() {
      this.byteCount = 0;
   }

   @Override
   public void writeByte(int n) {
      this.addBytes(1);
   }

   @Override
   public void writeDouble(double d) {
      this.addBytes(8);
   }

   @Override
   public void writeFloat(float f) {
      this.addBytes(4);
   }

   @Override
   public void writeShort(int n) {
      this.addBytes(2);
   }

   @Override
   public void writeBytes(String str) {
      Objects.requireNonNull(str, "s");
      this.addBytes(str.length());
   }

   @Override
   public void writeInt(int n) {
      this.addBytes(4);
   }

   public int getByteCount() {
      return this.byteCount;
   }

   @Override
   public void writeChars(String str) {
      Objects.requireNonNull(str, "s");
      this.addBytes(Math.multiplyExact(str.length(), 2));
   }

   @Override
   public void writeChar(int n) {
      this.addBytes(2);
   }

   @Override
   public void writeUTF(String str) {
      Objects.requireNonNull(str, "s");
      int n = 0;
      int n2 = 0;

      for (int i = n2; i < str.length(); i = ++n2) {
         char ch;
         char ch2 = ch = str.charAt(n2);
         if (ch2 >= 1 && ch <= 127) {
            n++;
         } else if (ch > 2047) {
            n += 3;
         } else {
            n += 2;
         }
      }

      if (n > 65535) {
         throw sneaky(new UTFDataFormatException("encoded string too long: " + n + " bytes"));
      }

      this.addBytes(2 + n);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   @Override
   public void write(int n) {
      this.addBytes(1);
   }

   private void addBytes(int n) {
      this.byteCount = Math.addExact(this.byteCount, n);
   }

   @Override
   public void writeLong(long l) {
      this.addBytes(8);
   }

   @Override
   public void write(byte[] bytes, int n, int n2) {
      Objects.requireNonNull(bytes, "b");
      Objects.checkFromIndexSize(n, n2, bytes.length);
      this.addBytes(n2);
   }
}
