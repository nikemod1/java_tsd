package com.example.simulator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileDownloadSimulatorApp {
    public static void main(String[] args) throws InterruptedException {
    List<DownloadTask> tasks = Arrays.asList(
                new DownloadTask("video-course.zip", 60),
                new DownloadTask("design-assets.rar", 45),
                new DownloadTask("database-backup.tar", 80),
                new DownloadTask("presentation.pptx", 25)
        );

        List<Thread> workerThreads = new ArrayList<>();
        for (int i = 0; i < tasks.size(); i++) {
            Thread worker = new Thread(tasks.get(i), "download-worker-" + (i + 1));
            workerThreads.add(worker);
            worker.start();
        }

        Thread trackingThread = new Thread(new DownloadTracker(tasks), "download-tracker");
        trackingThread.start();

        for (Thread worker : workerThreads) {
            worker.join();
        }
        trackingThread.join();

        System.out.println("\nAll files downloaded successfully.");
        printSummary(tasks);
    }

    private static void printSummary(List<DownloadTask> tasks) {
        System.out.println("\n================ Download Summary ================");
        for (DownloadTask task : tasks) {
            System.out.printf("%-24s Size: %3d MB  Duration: %5.1fs%n",
                    task.getFileName(),
                    task.getTotalSizeMb(),
                    task.getDurationMs() / 1000.0);
        }
    }
}
