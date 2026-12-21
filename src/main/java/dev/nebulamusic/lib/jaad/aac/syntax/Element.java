package dev.nebulamusicmusic.lib.jaad.aac.syntax;

import java.util.AbstractList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntFunction;
import dev.nebulamusicmusic.lib.jaad.aac.DecoderConfig;
import dev.nebulamusicmusic.lib.jaad.util.Utils;

public interface Element {
   static Element.Type readType(BitStream in) {
      return Element.Type.get(in.readBits(3));
   }

   Element.InstanceTag getElementInstanceTag();

   void decode(BitStream var1);

   static <T extends Element.InstanceTag> List<T> createTagList(final int count, final IntFunction<T> newTag) {
      List<T> tags = new AbstractList<T>() {
         @Override
         public int size() {
            return count;
         }

         public T get(int index) {
            return newTag.apply(index);
         }
      };
      return Utils.listCopyOf(tags);
   }

   static Map<Element.Type, IntFunction<Element.InstanceTag>> tagFactory() {
      Map<Element.Type, IntFunction<Element.InstanceTag>> types = new EnumMap<>(Element.Type.class);
      types.put(Element.Type.PCE, PCE.TAGS::get);
      types.put(Element.Type.SCE, SCE.TAGS::get);
      types.put(Element.Type.CPE, CPE.TAGS::get);
      types.put(Element.Type.LFE, LFE.TAGS::get);
      types.put(Element.Type.CCE, CCE.TAGS::get);
      types.put(Element.Type.DSE, DSE.TAGS::get);
      return types;
   }

   abstract class InstanceTag {
      protected final int id;
      transient String toString;

      protected InstanceTag(int id) {
         this.id = id;
      }

      public int getId() {
         return this.id;
      }

      public abstract Element.Type getType();

      public abstract Element newElement(DecoderConfig var1);

      @Override
      public int hashCode() {
         return this.getType().ordinal() + 8 * this.id;
      }

      @Override
      public boolean equals(Object obj) {
         return this.getClass().equals(obj.getClass()) && this.equalsTag((Element.InstanceTag)obj);
      }

      boolean equalsTag(Element.InstanceTag other) {
         return this.id == other.id && Objects.equals(this.getId(), other.getId());
      }

      @Override
      public String toString() {
         if (this.toString == null) {
            this.toString = String.format("%s:[%d]", this.getType().name(), this.id);
         }

         return this.toString;
      }
   }

   enum Type {
      SCE,
      CPE,
      CCE,
      LFE,
      DSE,
      PCE,
      FIL,
      END;

      public static final List<Element.Type> VALUES = Utils.listOf(values());

      public static Element.Type get(int i) {
         return VALUES.get(i);
      }
   }
}
