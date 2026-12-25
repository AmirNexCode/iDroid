// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.Arrays;

public final class SetupStepQueueTest {
    public static void main(String[] args) {
        callbackAfterBackDoesNotRefreshThePage();
        successfulProbeDuringFadeInRefreshesTheCurrentPage();
        rapidOppositeNavigationUsesTheIntendedStep();
        requestsQueueDuringAnActiveTransition();
        queuedNextStopsAtARequiredCheck();
    }

    private static void callbackAfterBackDoesNotRefreshThePage() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "firmware"), "gpu");
        long probeRevision = queue.revision();
        if (!"device".equals(queue.request(-1, false)))
            throw new AssertionError("Back did not navigate from GPU to device");
        if (queue.mayRefresh(probeRevision, "gpu", "device"))
            throw new AssertionError("a stale GPU callback could refresh the page after Back");
        if (!"device".equals(queue.intended()))
            throw new AssertionError("the GPU callback changed the intended destination");
    }

    private static void successfulProbeDuringFadeInRefreshesTheCurrentPage() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "firmware"), "gpu");
        long probeRevision = queue.revision();
        if (!queue.mayRefresh(probeRevision, "gpu", "gpu"))
            throw new AssertionError("a successful GPU result during fade-in was discarded");
        queue.request(1, true);
        if (queue.mayRefresh(probeRevision, "gpu", "gpu"))
            throw new AssertionError("a GPU result refreshed after navigation intent changed");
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
        if (!"gpu".equals(queue.pollNext("device", true)))
            throw new AssertionError("the final Next destination was not queued");
        if (!"device".equals(queue.pollNext("gpu", true)) || !"gpu".equals(queue.pollNext("device", true)))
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
        if (!"gpu".equals(queue.pollNext("device", true)))
            throw new AssertionError("the active transition did not release the first queued destination");
        if (!"firmware".equals(queue.pollNext("gpu", true)))
            throw new AssertionError("the active transition queue lost its later destination");
        if (queue.pollNext("firmware", true) != null)
            throw new AssertionError("the transition queue was not emptied");
    }

    private static void queuedNextStopsAtARequiredCheck() {
        SetupStepQueue<String> queue = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "background", "firmware"), "welcome");
        if (!"device".equals(queue.request(1, false)))
            throw new AssertionError("initial Next did not start the device check");
        queue.request(1, true);
        queue.request(1, true);
        if (queue.pollNext("device", true) == null)
            throw new AssertionError("valid device check did not allow the GPU step");
        long probeRevision = queue.revision();
        if (queue.pollNext("gpu", false) != null)
            throw new AssertionError("queued Next bypassed a required GPU check");
        if (!"gpu".equals(queue.intended()))
            throw new AssertionError("blocked queued navigation did not stop at the required step");
        if (!queue.mayRefresh(probeRevision, "gpu", "gpu"))
            throw new AssertionError("blocking queued Next invalidated the current GPU result");
    }
}
