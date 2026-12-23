package org.rusherhack.core.setting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.StringJoiner;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ListSetting$5 extends AbstractCommand {
   public final ListSetting this$0;

   @CommandExecutor
   private String list() {
      StringJoiner joiner = new StringJoiner(", ");
      ArrayList list;
      (list = new ArrayList(this.this$0.getList())).sort(Comparator.comparing(this.this$0::getElementDisplayName));
      Object[] args = new Object[]{this.this$0.getDisplayString(), null};
      args[1] = list.size();
      StringBuilder sb = new StringBuilder(String.format("%s {%s}: ", args));
      Iterator it = list.iterator();

      while (it.hasNext()) {
         Object obj = it.next();
         joiner.add(this.this$0.getElementDisplayName(obj));
      }

      return sb.append(joiner).toString();
   }

   public ListSetting$5(ListSetting listSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = listSetting;
   }
}
