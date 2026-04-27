package com.example.simulator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class MonitoringDashboardUI {
    private static final int REFRESH_INTERVAL_MS = 500;

    private final List<DownloadTask> tasks;
    private final List<Thread> workerThreads = new ArrayList<>();
    private final DefaultTableModel downloadsModel;
    private final JTextArea eventLog;

    private final JProgressBar overallProgressBar;
    private final JLabel completedLabel;
    private final JLabel throughputLabel;
    private final JButton startButton;

    private boolean simulationStarted;
    private long simulationStartMs;

    public MonitoringDashboardUI() {
        tasks = Arrays.asList(
                new DownloadTask("video-course.zip", 60),
                new DownloadTask("design-assets.rar", 45),
                new DownloadTask("database-backup.tar", 80),
                new DownloadTask("presentation.pptx", 25)
        );

        downloadsModel = new DefaultTableModel(
                new Object[]{"File", "Progress", "Downloaded", "Status", "Duration (s)"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (DownloadTask task : tasks) {
            downloadsModel.addRow(new Object[]{task.getFileName(), "0%", "0 / " + task.getTotalSizeMb() + " MB", "PENDING", "0.0"});
        }

        eventLog = new JTextArea(10, 40);
        eventLog.setEditable(false);
        eventLog.setFont(new Font("Consolas", Font.PLAIN, 13));
        eventLog.setBackground(new Color(16, 23, 34));
        eventLog.setForeground(new Color(198, 245, 227));
        eventLog.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        overallProgressBar = createMetricBar("Overall Progress", 0);
        completedLabel = createInfoLabel("Completed: 0 / " + tasks.size());
        throughputLabel = createInfoLabel("Average Throughput: 0.0 MB/s");
        startButton = new JButton("Start Monitoring");
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> startSimulation());
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(230, 243, 255));
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private JProgressBar createMetricBar(String label, int value) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(value);
        bar.setStringPainted(true);
        bar.setString(label + " " + value + "%");
        bar.setForeground(new Color(83, 225, 188));
        bar.setBackground(new Color(27, 37, 51));
        return bar;
    }

    private void buildAndShow() {
        JFrame frame = new JFrame("Monitoring Dashboard (Java)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 640));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(10, 15, 24));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Realtime Monitoring Console");
        title.setForeground(new Color(209, 236, 255));
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 12, 12));
        center.setOpaque(false);

        JTable downloadsTable = new JTable(downloadsModel);
        downloadsTable.setRowHeight(28);
        downloadsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        downloadsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane downloadsScroll = new JScrollPane(downloadsTable);
        downloadsScroll.setBorder(BorderFactory.createTitledBorder("File Download Status"));

        JScrollPane logScroll = new JScrollPane(eventLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Recent Events"));

        center.add(downloadsScroll);
        center.add(logScroll);

        JPanel metrics = new JPanel();
        metrics.setLayout(new BoxLayout(metrics, BoxLayout.Y_AXIS));
        metrics.setOpaque(false);
        metrics.setBorder(BorderFactory.createTitledBorder("Monitoring Metrics"));

        metrics.add(overallProgressBar);
        metrics.add(completedLabel);
        metrics.add(throughputLabel);
        metrics.add(startButton);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        content.add(center, BorderLayout.CENTER);
        content.add(metrics, BorderLayout.SOUTH);

        root.add(content, BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        startRefreshLoop();
        logEvent("Dashboard ready. Click Start Monitoring to begin downloads.");
    }

    private void startRefreshLoop() {
        Timer timer = new Timer(REFRESH_INTERVAL_MS, e -> refreshDashboard());
        timer.start();
    }

    private synchronized void startSimulation() {
        if (simulationStarted) {
            return;
        }

        simulationStarted = true;
        simulationStartMs = System.currentTimeMillis();
        startButton.setEnabled(false);
        startButton.setText("Running...");

        for (int i = 0; i < tasks.size(); i++) {
            DownloadTask task = tasks.get(i);
            Thread worker = new Thread(task, "download-worker-ui-" + (i + 1));
            workerThreads.add(worker);
            worker.start();
            logEvent("Started: " + task.getFileName());
        }
    }

    private void refreshDashboard() {
        int totalDownloadedMb = 0;
        int totalSizeMb = 0;
        int completedCount = 0;

        for (int row = 0; row < tasks.size(); row++) {
            DownloadTask task = tasks.get(row);

            int downloadedMb = task.getDownloadedMb();
            int sizeMb = task.getTotalSizeMb();
            int progress = task.getProgressPercent();
            String status = getStatus(task);
            double durationSec = task.getDurationMs() / 1000.0;

            downloadsModel.setValueAt(progress + "%", row, 1);
            downloadsModel.setValueAt(downloadedMb + " / " + sizeMb + " MB", row, 2);
            downloadsModel.setValueAt(status, row, 3);
            downloadsModel.setValueAt(String.format("%.1f", durationSec), row, 4);

            totalDownloadedMb += downloadedMb;
            totalSizeMb += sizeMb;
            if (task.isCompleted()) {
                completedCount++;
            }
        }

        int overall = totalSizeMb == 0 ? 0 : (int) Math.round((totalDownloadedMb * 100.0) / totalSizeMb);
        updateBar(overallProgressBar, "Overall Progress", overall);
        completedLabel.setText("Completed: " + completedCount + " / " + tasks.size());

        double throughput = calculateThroughput(totalDownloadedMb);
        throughputLabel.setText(String.format("Average Throughput: %.1f MB/s", throughput));

        if (simulationStarted && completedCount == tasks.size()) {
            startButton.setText("Completed");
            if (startButton.isEnabled()) {
                return;
            }
            startButton.setEnabled(true);
            logEvent("All downloads completed successfully.");
        }
    }

    private String getStatus(DownloadTask task) {
        if (task.isCompleted()) {
            return "DONE";
        }
        if (task.getDownloadedMb() > 0) {
            return "DOWNLOADING";
        }
        return "PENDING";
    }

    private double calculateThroughput(int totalDownloadedMb) {
        if (!simulationStarted) {
            return 0.0;
        }

        double elapsedSec = Math.max(1.0, (System.currentTimeMillis() - simulationStartMs) / 1000.0);
        return totalDownloadedMb / elapsedSec;
    }

    private void updateBar(JProgressBar bar, String label, int value) {
        bar.setValue(value);
        bar.setString(label + " " + value + "%");

        if (value > 80) {
            bar.setForeground(new Color(247, 107, 114));
        } else if (value > 60) {
            bar.setForeground(new Color(247, 191, 88));
        } else {
            bar.setForeground(new Color(83, 225, 188));
        }
    }

    private void logEvent(String message) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        eventLog.insert("[" + time + "] " + message + "\n", 0);

        String[] lines = eventLog.getText().split("\n");
        if (lines.length > 40) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < 40; i++) {
                builder.append(lines[i]).append('\n');
            }
            eventLog.setText(builder.toString());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MonitoringDashboardUI().buildAndShow();
        });
    }
}
