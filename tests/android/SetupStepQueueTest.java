// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.Arrays;

public final class SetupStepQueueTest {
    public static void main(String[] args) {
        successfulProbeDuringFadeInRefreshesGpuPage();
        probeDuringFadeOutRefreshesAfterSettling();
        backBeforeProbeCompletionDoesNotRedirect();
        returningToGpuKeepsOutstandingProbeUseful();
        completedProbeOnDeviceRefreshesAfterReturningToGpu();
        probeAfterLeavingGpuDoesNotRedirect();
        doubleStartRendersDeviceBeforeConsumingQueuedNext();
        disabledDeviceCheckBlocksQueuedNext();
        requiredGpuRestrictionBlocksQueuedNext();
        enabledGpuCommandDoesNotPermitNavigation();
        failedGpuRetryAfterBackRejectsRapidForwardTaps();
        requiredBackgroundRestrictionBlocksQueuedNext();
        automaticForwardDestinationChecksIntermediateSteps();
        backCancelsAutomaticForwardContinuation();
        rapidNextBackNextUsesEachRenderedStep();
        blockedNextDoesNotDiscardQueuedBack();
    }

    private static void successfulProbeDuringFadeInRefreshesGpuPage() {
        SetupStepQueue<String> navigation = navigation("device", true);
        if (!"gpu".equals(navigation.request(1)))
            throw new AssertionError("Next did not begin the transition to GPU");
        navigation.pageRendered("gpu", false);
        if (navigation.probeCompleted("gpu"))
            throw new AssertionError("probe rendered before GPU fade-in settled");
        if (navigation.completeTransition() != null)
            throw new AssertionError("probe completion redirected navigation");
        if (!navigation.takeDeferredProbeRefresh())
            throw new AssertionError("successful probe during fade-in was not refreshed after settle");
    }

    private static void probeDuringFadeOutRefreshesAfterSettling() {
        SetupStepQueue<String> navigation = navigation("device", true);
        navigation.request(1);
        navigation.probeCompleted("gpu");
        navigation.pageRendered("gpu", false);
        if (navigation.completeTransition() != null || !navigation.takeDeferredProbeRefresh())
            throw new AssertionError("probe completed during fade-out was lost before the GPU page settled");
    }

    private static void backBeforeProbeCompletionDoesNotRedirect() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        if (!"device".equals(navigation.request(-1)))
            throw new AssertionError("Back did not begin transition away from GPU");
        if (navigation.probeCompleted("gpu"))
            throw new AssertionError("probe rendered while Back transition was active");
        navigation.pageRendered("device", true);
        if (navigation.completeTransition() != null)
            throw new AssertionError("probe completion redirected after Back");
        if (navigation.takeDeferredProbeRefresh())
            throw new AssertionError("a stale GPU result refreshed the Device page");
        if (!"device".equals(navigation.current()))
            throw new AssertionError("Back did not remain on Device");
    }

    private static void returningToGpuKeepsOutstandingProbeUseful() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        navigation.request(-1);
        navigation.pageRendered("device", true);
        navigation.completeTransition();
        if (!"gpu".equals(navigation.request(1)))
            throw new AssertionError("Next did not return to GPU");
        navigation.pageRendered("gpu", false);
        navigation.completeTransition();
        if (!navigation.probeCompleted("gpu"))
            throw new AssertionError("outstanding GPU probe did not refresh after returning to GPU");
    }

    private static void completedProbeOnDeviceRefreshesAfterReturningToGpu() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        if (!"device".equals(navigation.request(-1)))
            throw new AssertionError("Back did not leave GPU");
        navigation.pageRendered("device", true);
        if (navigation.completeTransition() != null)
            throw new AssertionError("unexpected navigation after Back settled");
        if (navigation.probeCompleted("gpu"))
            throw new AssertionError("probe result refreshed while Device was current");
        if (navigation.takeDeferredProbeRefresh())
            throw new AssertionError("GPU result was consumed while Device was current");
        if (!"gpu".equals(navigation.request(1)))
            throw new AssertionError("Next did not return to GPU");
        navigation.pageRendered("gpu", false);
        if (navigation.completeTransition() != null || !navigation.takeDeferredProbeRefresh())
            throw new AssertionError("completed probe result was lost after returning to GPU");
    }

    private static void probeAfterLeavingGpuDoesNotRedirect() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        navigation.request(-1);
        navigation.pageRendered("device", true);
        navigation.completeTransition();
        if (navigation.probeCompleted("gpu"))
            throw new AssertionError("probe rendered after the user had left GPU");
        if (navigation.takeDeferredProbeRefresh())
            throw new AssertionError("GPU result refreshed while Device was current");
        if (!"device".equals(navigation.current()))
            throw new AssertionError("GPU result changed the current step");
    }

    private static void doubleStartRendersDeviceBeforeConsumingQueuedNext() {
        SetupStepQueue<String> navigation = navigation("welcome", true);
        if (!"device".equals(navigation.request(1)))
            throw new AssertionError("Start did not enter Device");
        if (navigation.request(1) != null)
            throw new AssertionError("second Start bypassed the active transition");
        if (!"welcome".equals(navigation.current()))
            throw new AssertionError("destination changed before the Activity rendered it");
        navigation.pageRendered("device", true);
        if (!"device".equals(navigation.current()))
            throw new AssertionError("Device was not the rendered intermediate page");
        if (!"gpu".equals(navigation.completeTransition()))
            throw new AssertionError("queued Next was not evaluated after Device rendered");
    }

    private static void disabledDeviceCheckBlocksQueuedNext() {
        SetupStepQueue<String> navigation = navigation("welcome", true);
        navigation.request(1);
        navigation.request(1);
        navigation.pageRendered("device", false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("queued Next bypassed a disabled Device check");
        if (!"device".equals(navigation.current()))
            throw new AssertionError("navigation did not stop on the disabled Device check");
    }

    private static void requiredGpuRestrictionBlocksQueuedNext() {
        SetupStepQueue<String> navigation = navigation("device", true);
        navigation.request(1);
        navigation.request(1);
        navigation.pageRendered("gpu", false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("queued Next bypassed the required GPU restriction");
        if (!"gpu".equals(navigation.current()))
            throw new AssertionError("navigation did not stop on the restricted GPU page");
    }

    private static void enabledGpuCommandDoesNotPermitNavigation() {
        SetupStepQueue<String> navigation = navigation("device", true);
        navigation.request(1);
        navigation.request(1);
        navigation.pageRendered("gpu", true, false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("enabled GPU retry command was treated as forward navigation permission");
    }

    private static void failedGpuRetryAfterBackRejectsRapidForwardTaps() {
        SetupStepQueue<String> navigation = navigation("gpu", false);
        if (!"device".equals(navigation.request(-1)))
            throw new AssertionError("Back did not leave the failed GPU page");
        navigation.pageRendered("device", true);
        if (navigation.completeTransition() != null)
            throw new AssertionError("unexpected navigation after Device settled");
        if (!"gpu".equals(navigation.request(1)))
            throw new AssertionError("Next did not return to GPU");
        navigation.request(1);
        navigation.request(1);
        navigation.pageRendered("gpu", true, false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("queued Next taps bypassed the failed GPU check's Retry action");
        if (!"gpu".equals(navigation.current()))
            throw new AssertionError("navigation did not stop on GPU Retry");
    }

    private static void requiredBackgroundRestrictionBlocksQueuedNext() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        navigation.request(1);
        navigation.request(1);
        navigation.pageRendered("background", false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("queued Next bypassed the background-process restriction");
        if (!"background".equals(navigation.current()))
            throw new AssertionError("navigation did not stop on the restricted Background page");
    }

    private static void automaticForwardDestinationChecksIntermediateSteps() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        if (!"background".equals(navigation.request("firmware")))
            throw new AssertionError("automatic firmware route skipped its adjacent Background step");
        navigation.pageRendered("background", false);
        if (navigation.completeTransition() != null)
            throw new AssertionError("automatic firmware route bypassed a required Background check");
        if (!"background".equals(navigation.current()))
            throw new AssertionError("automatic route did not stop at the required step");
    }

    private static void backCancelsAutomaticForwardContinuation() {
        SetupStepQueue<String> navigation = navigation("gpu", true);
        if (!"background".equals(navigation.request("firmware")))
            throw new AssertionError("automatic route did not begin at the adjacent Background step");
        navigation.pageRendered("background", true);
        navigation.request(-1);
        if (!"gpu".equals(navigation.completeTransition()))
            throw new AssertionError("Back did not cancel the queued automatic forward continuation");
    }

    private static void rapidNextBackNextUsesEachRenderedStep() {
        SetupStepQueue<String> navigation = navigation("welcome", true);
        navigation.request(1);
        navigation.request(1);
        navigation.request(-1);
        navigation.request(1);
        navigation.pageRendered("device", true);
        if (!"gpu".equals(navigation.completeTransition()))
            throw new AssertionError("first queued Next did not advance from rendered Device");
        navigation.pageRendered("gpu", true);
        if (!"device".equals(navigation.completeTransition()))
            throw new AssertionError("queued Back did not use the rendered GPU step");
        navigation.pageRendered("device", true);
        if (!"gpu".equals(navigation.completeTransition()))
            throw new AssertionError("final Next did not use the rendered Device step");
    }

    private static void blockedNextDoesNotDiscardQueuedBack() {
        SetupStepQueue<String> navigation = navigation("device", true);
        navigation.request(1);
        navigation.request(1);
        navigation.request(-1);
        navigation.pageRendered("gpu", false);
        if (!"device".equals(navigation.completeTransition()))
            throw new AssertionError("a blocked Next discarded a later Back action");
    }

    private static SetupStepQueue<String> navigation(String initial, boolean canAdvance) {
        SetupStepQueue<String> navigation = new SetupStepQueue<>(
                Arrays.asList("welcome", "device", "gpu", "background", "firmware"), initial);
        navigation.pageRendered(initial, canAdvance);
        return navigation;
    }
}