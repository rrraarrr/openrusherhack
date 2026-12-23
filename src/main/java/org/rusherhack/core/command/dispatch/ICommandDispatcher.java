package org.rusherhack.core.command.dispatch;

import org.rusherhack.core.command.ICommandSource;

public interface ICommandDispatcher<T> {
   T execute(ICommandSource commandSource, String str);

   T dispatch(ICommandSource commandSource, String str);
}
