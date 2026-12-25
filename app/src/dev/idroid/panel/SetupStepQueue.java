// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.ArrayDeque;

/** Navigation requests received while a setup page transition is running. */
final class SetupStepQueue<T> {
    private final ArrayDeque<T> pending = new ArrayDeque<>();

    void offer(T step) {
        if (pending.isEmpty() || !pending.peekLast().equals(step)) pending.addLast(step);
    }

    T pollNext(T current) {
        T step;
        while ((step = pending.pollFirst()) != null) {
            if (!step.equals(current)) return step;
        }
        return null;
    }
}
