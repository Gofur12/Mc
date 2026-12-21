package dev.nebulamusicmusic.lib.jaad.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public interface Utils {
   boolean isDebug = Boolean.parseBoolean(System.getProperty("dev.nebulamusicmusic.lib.jaad.debug", "false").toLowerCase(Locale.ROOT));

   static boolean[] copyOf(boolean[] array) {
      return array == null ? null : Arrays.copyOf(array, array.length);
   }

   static int[] copyOf(int[] array) {
      return array == null ? null : Arrays.copyOf(array, array.length);
   }

   static float[] copyOf(float[] array) {
      return array == null ? null : Arrays.copyOf(array, array.length);
   }

   static void copyRange(int[] array, int srcPos, int destPos, int length) {
      System.arraycopy(array, srcPos, array, destPos, length);
   }

   static int clip(int idx, int min, int max) {
      idx = Math.max(idx, min);
      return Math.min(idx, max);
   }

   @SafeVarargs
   static <E> List<E> listOf(E... elements) {
      return elements.length == 0 ? Collections.emptyList() : Collections.unmodifiableList(Arrays.asList(elements));
   }

   static <E> List<E> listCopyOf(Collection<? extends E> coll) {
      return coll == Collections.emptyList() ? (List)coll : listOf((E[])coll.toArray());
   }

   static int readNBytes(InputStream in, byte[] b, int off, int len) throws IOException {
      if (off >= 0 && off + len <= b.length) {
         int n = 0;

         while (n < len) {
            int count = in.read(b, off + n, len - n);
            if (count < 0) {
               break;
            }

            n += count;
         }

         return n;
      } else {
         throw new ArrayIndexOutOfBoundsException();
      }
   }

   static int readNBytes(InputStream in, byte[] b) throws IOException {
      return readNBytes(in, b, 0, b.length);
   }
}
