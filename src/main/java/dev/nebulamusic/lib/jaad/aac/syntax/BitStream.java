package dev.nebulamusicmusic.lib.jaad.aac.syntax;

public interface BitStream {
   int getPosition();

   int getBitsLeft();

   int readBits(int var1);

   default byte readByte(int n) {
      if (n > 8) {
         throw new IllegalArgumentException();
      } else {
         return (byte)this.readBits(n);
      }
   }

   default short readShort(int n) {
      if (n > 16) {
         throw new IllegalArgumentException();
      } else {
         return (short)this.readBits(n);
      }
   }

   int readBit();

   boolean readBool();

   int peekBits(int var1);

   void skipBits(int var1);

   void skipBit();

   void byteAlign();

   BitStream readSubStream(int var1);

   static BitStream open(byte[] data) {
      return new ByteArrayBitStream(data);
   }
}
