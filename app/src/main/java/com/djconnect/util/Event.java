package com.djconnect.util;

import androidx.annotation.Nullable;

/**
 * A wrapper for data exposed via LiveData that represents a one-shot event
 * (navigation, toasts, errors). Prevents the event from firing again on
 * configuration changes / re-subscription.
 */
public class Event<T> {

    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content once; null on subsequent calls. */
    @Nullable
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    /** Returns the content even if already handled (for logging, etc.). */
    public T peekContent() {
        return content;
    }
}
