package org.rusherhack.core.command;

import java.lang.reflect.Method;
import java.util.List;

public record CommandData$MethodData(Method method, List<CommandData$ArgumentData> list) {

   public Method method() {
      return this.method;
   }

   public List<CommandData$ArgumentData> arguments() {
      return this.list;
   }
}
