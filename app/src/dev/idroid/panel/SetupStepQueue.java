// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.ArrayDeque;
import java.util.List;

/** Navigation requests received while a setup page transition is running. */
final class SetupStepQueue<T> {
    private final List<T> steps;
    private final ArrayDeque<T> pending = new ArrayDeque<>();
    private T intended;
    private long revision;

    SetupStepQueue(List<T> steps, T initial) {
        this.steps = steps;
        intended = initial;
    }

    T request(int direction, boolean transitioning) {
        int index = steps.indexOf(intended);
        int destination = Math.max(0, Math.min(steps.size() - 1, index + direction));
        if (destination == index) return null;
        return request(steps.get(destination), transitioning);
    }

    T request(T step, boolean transitioning) {
        if (steps.indexOf(step) < 0) throw new IllegalArgumentException("Unknown setup step");
        if (step.equals(intended)) return null;
        intended = step;
        revision++;
        if (transitioning) {
            offer(step);
            return null;
        }
        return step;
    }

    T intended() {
        return intended;
    }

    long revision() {
        return revision;
    }

    boolean mayRefresh(long requestRevision, T probedStep, T rendered) {
        return requestRevision == revision && probedStep.equals(rendered);
    }

    void synchronize(T current) {
        if (pending.isEmpty() && !current.equals(intended)) {
            intended = current;
            revision++;
        }
    }

    private void offer(T step) {
        if (pending.isEmpty() || !pending.peekLast().equals(step)) pending.addLast(step);
    }

    T pollNext(T current, boolean canAdvance) {
        int currentIndex = steps.indexOf(current);
        T step;
        while ((step = pending.pollFirst()) != null) {
            if (steps.indexOf(step) > currentIndex && !canAdvance) {
                pending.clear();
                intended = current;
                return null;
            }
            if (!step.equals(current)) return step;
        }
        intended = current;
        return null;
    }
}
