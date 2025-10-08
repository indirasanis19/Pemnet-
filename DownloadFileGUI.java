package DownloadFileGUI;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class DownloadFileGUI extends JFrame {
    private JTextField urlField;
    private JTextField saveField;
    private JButton downloadButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private Image backgroundImage;

    public DownloadFileGUI() {
        setTitle("JetDownloader");
        setSize(600, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        backgroundImage = new ImageIcon("D:\\Pemrograman Internet\\Pemnet-\\img.png").getImage();

        Color primary = new Color(51, 153, 255);
        Color textColor = new Color(245, 247, 250);
        Font font = new Font("Segoe UI", Font.PLAIN, 14);

        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("File Downloader");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(primary);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        JLabel urlLabel = new JLabel("URL File:");
        urlLabel.setFont(font);
        urlLabel.setForeground(textColor);
        panel.add(urlLabel, gbc);

        gbc.gridx = 1;
        urlField = new JTextField(30);
        urlField.setFont(font);
        urlField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(urlField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel saveLabel = new JLabel("Simpan sebagai:");
        saveLabel.setFont(font);
        saveLabel.setForeground(textColor);
        panel.add(saveLabel, gbc);

        gbc.gridx = 1;
        saveField = new JTextField(30);
        saveField.setFont(font);
        saveField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(saveField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        downloadButton = new JButton("Download File");
        downloadButton.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 15));
        downloadButton.setForeground(Color.WHITE);
        downloadButton.setBackground(primary);
        downloadButton.setFocusPainted(false);
        downloadButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        downloadButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        downloadButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary.darker(), 1, true),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        panel.add(downloadButton, gbc);

        gbc.gridy++;
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(500, 25));
        progressBar.setStringPainted(true);
        progressBar.setFont(font);
        progressBar.setForeground(primary);
        panel.add(progressBar, gbc);

        gbc.gridy++;
        statusLabel = new JLabel("Masukkan URL dan nama file, lalu klik Download.");
        statusLabel.setFont(new Font("Segoe UI Italic", Font.PLAIN, 13));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(statusLabel, gbc);

        add(panel);

        urlField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updatePlaceholder();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updatePlaceholder();
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updatePlaceholder();
            }

            private void updatePlaceholder() {
                String urlText = urlField.getText().trim();
                if (urlText.isEmpty())
                    return;

                String filename = guessFileName(urlText);
                saveField.setText(filename);
            }
        });

        downloadButton.addActionListener(e -> {
            String fileURL = urlField.getText();
            String saveFile = saveField.getText();

            if (fileURL.isEmpty() || saveFile.isEmpty()) {
                statusLabel.setText("URL atau nama file tidak boleh kosong!");
            } else {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File(saveFile));
                int userChoice = fileChooser.showSaveDialog(this);

                if (userChoice == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    String savePath = selectedFile.getAbsolutePath();

                    statusLabel.setText("Sedang mengunduh ke " + savePath);
                    startDownload(fileURL, savePath);
                } else {
                    statusLabel.setText("Download dibatalkan oleh pengguna.");
                }
            }
        });
    }

    private String guessFileName(String urlText) {
        String lower = urlText.toLowerCase();
        if (lower.endsWith(".mp3"))
            return ".mp3";
        if (lower.endsWith(".pdf"))
            return ".pdf";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg"))
            return ".jpg";
        if (lower.endsWith(".png"))
            return ".png";
        if (lower.endsWith(".zip"))
            return ".zip";
        if (lower.endsWith(".mp4"))
            return ".mp4";
        return "file_download";
    }

    private void startDownload(String fileURL, String saveFile) {
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    URL url = new URL(fileURL);
                    URLConnection conn = url.openConnection();
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    int fileSize = conn.getContentLength();

                    try (BufferedInputStream in = new BufferedInputStream(conn.getInputStream());
                            FileOutputStream fOut = new FileOutputStream(saveFile)) {

                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        int downloaded = 0;

                        while ((bytesRead = in.read(buffer, 0, buffer.length)) != -1) {
                            fOut.write(buffer, 0, bytesRead);
                            downloaded += bytesRead;

                            if (fileSize > 0) {
                                int progress = (int) ((double) downloaded / fileSize * 100);
                                publish(progress);
                                setProgress(progress);
                            }
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                int latestProgress = chunks.get(chunks.size() - 1);
                progressBar.setValue(latestProgress);
            }

            @Override
            protected void done() {
                statusLabel.setText("Download selesai!");
                progressBar.setValue(100);
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DownloadFileGUI().setVisible(true));
    }
}
