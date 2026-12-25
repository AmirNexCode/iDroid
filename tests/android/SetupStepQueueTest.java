// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

public final class SetupStepQueueTest {
    public static void main(String[] args) {
        SetupStepQueue<String> queue = new SetupStepQueue<>();
        queue.offer("firmware");
        queue.offer("firmware");
        queue.offer("gpu");
        if (!"firmware".equals(queue.pollNext("device")))
            throw new AssertionError("firmware request was lost");
        queue.offer("gpu");
        queue.offer("watch");
        queue.offer("gpu");
        if (!"watch".equals(queue.pollNext("gpu")))
            throw new AssertionError("current step blocked a later navigation request");
        if (!"gpu".equals(queue.pollNext("watch")))
            throw new AssertionError("repeated destination after an intervening request was lost");
        if (queue.pollNext("gpu") != null)
            throw new AssertionError("duplicate navigation request was retained");
    }
}
