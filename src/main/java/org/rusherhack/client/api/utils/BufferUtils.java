package org.rusherhack.client.api.utils;

import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.MemoryUtil.MemoryAllocator;

public final class BufferUtils {
   public static final MemoryAllocator ALLOCATOR = MemoryUtil.getAllocator(false);

   public static ByteBuffer resize(ByteBuffer byteBuffer, int n) {
      long l;
      if ((l = ALLOCATOR.realloc(MemoryUtil.memAddress0(byteBuffer), n)) == 0L) {
         throw new OutOfMemoryError("Failed to resize buffer from " + byteBuffer.capacity() + " bytes to " + n + " bytes");
      } else {
         return MemoryUtil.memByteBuffer(l, n);
      }
   }

   public static ByteBuffer resourceToByteBuffer(ClassLoader classLoader, String str) {
      return inputStreamToByteBuffer(classLoader.getResourceAsStream(str));
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   public static ByteBuffer fileToByteBuffer(File file) {
      try {
         return inputStreamToByteBuffer(Files.newInputStream(file.toPath(), new OpenOption[0]));
      } catch (java.io.IOException e2) {
         throw sneaky(e2);
      }
   }

   public static ByteBuffer inputStreamToByteBuffer(InputStream inputStream) {
      ByteBuffer byteBuffer = MemoryUtil.memAlloc(Math.max(1024, 8192));
      try (ReadableByteChannel readableByteChannel = Channels.newChannel(inputStream)) {
         int n;
         while ((n = readableByteChannel.read(byteBuffer)) != -1) {
            if (n == 0) {
               int n2 = byteBuffer.capacity() * 3;
               byteBuffer = MemoryUtil.memRealloc(byteBuffer, n2 >> 1);
            }
         }
      } catch (java.io.IOException e2) {
         throw sneaky(e2);
      }
      byteBuffer.put((byte)0);
      byteBuffer.flip();
      return byteBuffer;
   }

   public static ByteBuffer create(int n) {
      long l;
      if ((l = ALLOCATOR.malloc(n)) == 0L) {
         throw new OutOfMemoryError("Failed to allocate " + n + " bytes");
      } else {
         return MemoryUtil.memByteBuffer(l, n);
      }
   }
}
