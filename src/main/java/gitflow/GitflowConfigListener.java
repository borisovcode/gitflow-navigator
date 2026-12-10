package gitflow;

import com.intellij.util.messages.Topic;

/**
 * Notified on the EDT whenever a {@link GitflowProjectService} snapshot changes.
 */
public interface GitflowConfigListener {

    Topic<GitflowConfigListener> GITFLOW_CONFIG_CHANGED =
            Topic.create("Gitflow configuration changed", GitflowConfigListener.class);

    void gitflowConfigChanged();
}
