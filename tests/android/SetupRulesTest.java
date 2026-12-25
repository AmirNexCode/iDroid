// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

public final class SetupRulesTest {
    public static void main(String[] args) {
        gpuBlockMatrix();
        gpuAdvanceMatrix();
        progressPercentages();
    }

    private static void gpuBlockMatrix() {
        check(!SetupRules.gpuBlocked(false, false), "GPU rendering does not need consent");
        check(!SetupRules.gpuBlocked(false, true), "consent irrelevant when GPU renders");
        check(SetupRules.gpuBlocked(true, false), "CPU rendering without consent must block");
        check(!SetupRules.gpuBlocked(true, true), "explicit CPU consent allows CPU rendering");
    }

    private static void gpuAdvanceMatrix() {
        // Unknown result (probe still running or not rendered) can never advance.
        check(!SetupRules.gpuCanAdvance(false, false, false, false), "unknown result advanced");
        check(!SetupRules.gpuCanAdvance(false, false, true, false), "unknown result advanced with consent");

        // Failed/inconclusive check maps to cpuRendering=true: Retry is separate and cannot advance.
        check(!SetupRules.gpuCanAdvance(true, true, false, false), "blocked failure advanced Next");
        check(SetupRules.gpuCanAdvance(true, true, true, false), "explicit consent after failure did not advance");

        // Working GPU allows Next, unless the button is repurposed as the app's Start action.
        check(SetupRules.gpuCanAdvance(true, false, false, false), "working GPU blocked");
        check(!SetupRules.gpuCanAdvance(true, false, false, true), "Start action used as Next");
    }

    private static void progressPercentages() {
        check(SetupRules.progressPercent(0, 6) == 0, "first step not 0");
        check(SetupRules.progressPercent(1, 6) == 20, "second step not 20");
        check(SetupRules.progressPercent(2, 6) == 40, "third step not 40");
        check(SetupRules.progressPercent(3, 6) == 60, "fourth step not 60");
        check(SetupRules.progressPercent(4, 6) == 80, "fifth step not 80");
        check(SetupRules.progressPercent(5, 6) == 100, "last step not 100");
        check(SetupRules.progressPercent(0, 1) == 0, "single step not 0");
        check(SetupRules.progressPercent(-1, 6) == 0, "negative index not clamped");
        check(SetupRules.progressPercent(99, 6) == 100, "large index not clamped");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
