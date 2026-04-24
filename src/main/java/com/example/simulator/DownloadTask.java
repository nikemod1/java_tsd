package com.example.simulator;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class DownloadTask implements Runnable {
    private final String fileName;
    private final int totalSizeMb;
    private final AtomicInteger downloadedMb = new AtomicInteger(0);
    private volatile boolean completed;
    private volatile long startTimeMs;
    private volatile long endTimeMs;

    public DownloadTask(String fileName, int totalSizeMb) {
        this.fileName = fileName;
        this.totalSizeMb = totalSizeMb;
    }

    @Override
    public void run() {
        startTimeMs = System.currentTimeMillis();
        while (downloadedMb.get() < totalSizeMb) {
            int nextChunk = ThreadLocalRandom.current().nextInt(1, 7);
            int sleepMs = ThreadLocalRandom.current().nextInt(200, 701);

            try {
                Thread.sleep(sleepMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }

            downloadedMb.updateAndGet(current -> Math.min(current + nextChunk, totalSizeMb));
        }

        completed = true;
        endTimeMs = System.currentTimeMillis();
    }

    public String getFileName() {
        return fileName;
    }

    public int getTotalSizeMb() {
        return totalSizeMb;
    }

    public int getDownloadedMb() {
        return downloadedMb.get();
    }

    public int getProgressPercent() {
        return (int) Math.round((downloadedMb.get() * 100.0) / totalSizeMb);
    }

    public boolean isCompleted() {
        return completed;
    }

    public long getDurationMs() {
        if (startTimeMs == 0) {
            return 0;
        }
        if (!completed) {
            return System.currentTimeMillis() - startTimeMs;
        }
        return endTimeMs - startTimeMs;
    }
}
