// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.Arrays;

public final class SetupStepQueueTest {
    public static void main(String[] args) {
        callbackAfterBackDoesNotRefreshThePage();
        rapidOppositeNavigationUsesTheIntendedStep();
        requestsQueueDuringAnActiveTransition();
    }

    private static void callbackAfterBackDoesNotRefreshThePage() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "firmware"), "gpu");
        long probeRevision = queue.revision();
        if (!"device".equals(queue.request(-1, false)))
            throw new AssertionError("Back did not navigate from GPU to device");
        if (queue.mayRefresh(probeRevision, "device", false))
            throw new AssertionError("a stale GPU callback could refresh the page after Back");
        if (!"device".equals(queue.intended()))
            throw new AssertionError("the GPU callback changed the intended destination");
    }

    private static void rapidOppositeNavigationUsesTheIntendedStep() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "firmware"), "welcome");
        if (!"device".equals(queue.request(1, false)))
            throw new AssertionError("Next did not begin the device transition");
        queue.request(1, true);
        queue.request(-1, true);
        queue.request(1, true);
        if (!"gpu".equals(queue.intended()))
            throw new AssertionError("Next/Back/Next was not based on each intended step");
        if (!"gpu".equals(queue.pollNext("device")))
            throw new AssertionError("the final Next destination was not queued");
        if (!"device".equals(queue.pollNext("gpu")) || !"gpu".equals(queue.pollNext("device")))
            throw new AssertionError("the rapid navigation sequence lost an intermediate destination");
    }

    private static void requestsQueueDuringAnActiveTransition() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "firmware"), "welcome");
        if (!"device".equals(queue.request(1, false)))
            throw new AssertionError("initial transition did not start");
        if (queue.request(1, true) != null)
            throw new AssertionError("a queued request started before the active transition ended");
        if (queue.request(1, true) != null)
            throw new AssertionError("a second queued request started before the active transition ended");
        if (!"gpu".equals(queue.pollNext("device")))
            throw new AssertionError("the active transition did not release the first queued destination");
        if (!"firmware".equals(queue.pollNext("gpu")))
            throw new AssertionError("the active transition queue lost its later destination");
        if (queue.pollNext("firmware") != null)
            throw new AssertionError("the transition queue was not emptied");
    }
}
