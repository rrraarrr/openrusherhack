package org.rusherhack.net.fabricmc.mapping.reader.v2;

public interface TinyVisitor {
   default void start(TinyMetadata metadata) {
   }

   default void pushClass(MappingGetter name) {
   }

   default void pushField(MappingGetter name, String descriptor) {
   }

   default void pushMethod(MappingGetter name, String descriptor) {
   }

   default void pushParameter(MappingGetter name, int localVariableIndex) {
   }

   default void pushLocalVariable(MappingGetter name, int localVariableIndex, int localVariableStartOffset, int localVariableTableIndex) {
   }

   default void pushComment(String comment) {
   }

   default void pop(int count) {
   }
}
