package org.rusherhack.core.bind;

public interface IBindable {
   String db = "\u0004G\u001aG\u001e^\u001f";

   default String getBindReference() {
      return "unknown";
   }

   void onKeybindEvent();
}
