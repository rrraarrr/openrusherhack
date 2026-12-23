package org.rusherhack.client.impl.manager;

public interface ISearchProvider {
   Runnable getAction();

   String getDisplayText();
}
