package com.example.simulator;

import java.util.List;

public class DownloadTracker implements Runnable {
    private final List<DownloadTask> tasks;

    public DownloadTracker(List<DownloadTask> tasks) {
        this.tasks = tasks;
    }

    @Override
    public void run() {
        while (true) {
            printSnapshot();

            boolean allDone = tasks.stream().allMatch(DownloadTask::isCompleted);
            if (allDone) {
                break;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void printSnapshot() {
        System.out.println("\n---------------------------------------------------------------");
        System.out.println("File Download Progress");
        System.out.println("---------------------------------------------------------------");
        for (DownloadTask task : tasks) {
            String status = task.isCompleted() ? "DONE" : "DOWNLOADING";
            System.out.printf(
                    "%-24s %4d%% (%3d/%3d MB)  %-11s Time: %5.1fs%n",
                    task.getFileName(),
                    task.getProgressPercent(),
                    task.getDownloadedMb(),
                    task.getTotalSizeMb(),
                    status,
                    task.getDurationMs() / 1000.0
            );
        }
    }
}
