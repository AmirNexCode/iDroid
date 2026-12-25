// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.ArrayDeque;
import java.util.List;

/** Navigation requests received while a setup page transition is running. */
final class SetupStepQueue<T> {
    private final List<T> steps;
    private final ArrayDeque<Action> pending = new ArrayDeque<>();
    private T current;
    private T probeRefreshStep;
    private boolean transitioning;
    private boolean canAdvance;

    private final class Action {
        final int direction;
        final T destination;

        Action(int direction, T destination) {
            this.direction = direction;
            this.destination = destination;
        }
    }

    SetupStepQueue(List<T> steps, T initial) {
        this.steps = steps;
        current = initial;
    }

    T request(int direction) {
        if (direction == 0) return null;
        pending.removeIf(action -> action.destination != null);
        return request(new Action(direction, null));
    }

    T request(T step) {
        if (steps.indexOf(step) < 0) throw new IllegalArgumentException("Unknown setup step");
        return request(new Action(0, step));
    }

    private T request(Action action) {
        if (transitioning) {
            pending.addLast(action);
            return null;
        }
        return begin(action);
    }

    private T begin(Action action) {
        int index = steps.indexOf(current);
        int destination = action.destination == null
                ? Math.max(0, Math.min(steps.size() - 1, index + action.direction))
                : steps.indexOf(action.destination);
        if (destination == index || destination > index && !canAdvance) return null;
        if (destination > index + 1) {
            pending.addFirst(new Action(0, action.destination));
            destination = index + 1;
        }
        transitioning = true;
        return steps.get(destination);
    }

    void pageRendered(T step, boolean canAdvance) {
        current = step;
        this.canAdvance = canAdvance;
    }

    void pageRendered(T step, boolean actionEnabled, boolean actionAdvancesSetup) {
        pageRendered(step, actionEnabled && actionAdvancesSetup);
    }

    boolean probeCompleted(T probedStep) {
        if (transitioning || !current.equals(probedStep)) {
            probeRefreshStep = probedStep;
            return false;
        }
        probeRefreshStep = null;
        return true;
    }

    boolean takeDeferredProbeRefresh() {
        if (transitioning || probeRefreshStep == null || !current.equals(probeRefreshStep)) return false;
        probeRefreshStep = null;
        return true;
    }

    T completeTransition() {
        transitioning = false;
        while (!pending.isEmpty()) {
            T destination = begin(pending.removeFirst());
            if (destination != null) return destination;
        }
        return null;
    }

    void synchronize(T step) {
        if (!transitioning) current = step;
    }

    T current() {
        return current;
    }
}
