import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch {
    private static final int ID_LEN = 6;
    private static final int NAME_LEN = 35;
    private static final int DESC_LEN = 75;
    private static final int RECORD_SIZE = (ID_LEN + NAME_LEN + DESC_LEN) * 2 + Double.BYTES;

    JFrame frame;
    JPanel panel;
    JTextArea textField;
    JButton closeButton;
    JButton searchButton;
    JButton chooseFileButton;
    JTextField entryField;
    JFileChooser fileChooser;
    File selectedFile;

    public RandProductSearch() {
        frame = new JFrame();
        frame.setTitle("RandProductSearch");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        frame.setContentPane(panel);

        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        entryField = new JTextField();
        topPanel.add(entryField, BorderLayout.CENTER);

        chooseFileButton = new JButton("Choose File");
        chooseFileButton.addActionListener(e -> chooseFile());
        topPanel.add(chooseFileButton, BorderLayout.WEST);

        searchButton = new JButton("Search");
        searchButton.addActionListener(e -> runSearch());
        topPanel.add(searchButton, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);

        textField = new JTextArea(12, 60);
        textField.setEditable(false);
        textField.setLineWrap(true);
        textField.setWrapStyleWord(true);
        panel.add(new JScrollPane(textField), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> {
            frame.dispose();
        });
        bottomPanel.add(closeButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        fileChooser = new JFileChooser();

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

    }

    private void runSearch() {
        String query = entryField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter search text first.");
            return;
        }

        if (!ensureFileSelected()) {
            return;
        }

        String normalizedQuery = query.toLowerCase();
        StringBuilder results = new StringBuilder();

        try (RandomAccessFile raf = new RandomAccessFile(selectedFile, "r")) {
            long totalRecords = raf.length() / RECORD_SIZE;

            for (long i = 0; i < totalRecords; i++) {
                String id = readFixedString(raf, ID_LEN).trim();
                String name = readFixedString(raf, NAME_LEN).trim();
                String desc = readFixedString(raf, DESC_LEN).trim();
                double cost = raf.readDouble();

                String combined = (id + " " + name + " " + desc).toLowerCase();
                if (combined.contains(normalizedQuery)) {
                    results
                            .append("ID: ").append(id)
                            .append(" | Name: ").append(name)
                            .append(" | Description: ").append(desc)
                            .append(" | Cost: ").append(cost)
                            .append('\n');
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Error reading file: " + ex.getMessage());
            return;
        }

        if (results.length() == 0) {
            textField.setText("No matching products found for: " + query);
        } else {
            textField.setText(results.toString());
        }
    }

    private boolean ensureFileSelected() {
        if (selectedFile != null) {
            return true;
        }
        return chooseFile();
    }

    private boolean chooseFile() {
        int option = fileChooser.showOpenDialog(frame);
        if (option != JFileChooser.APPROVE_OPTION) {
            return false;
        }

        selectedFile = fileChooser.getSelectedFile();
        frame.setTitle("RandProductSearch - " + selectedFile.getName());
        return true;
    }

    private String readFixedString(RandomAccessFile raf, int length) throws IOException {
        char[] chars = new char[length];
        for (int i = 0; i < length; i++) {
            chars[i] = raf.readChar();
        }
        return new String(chars);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RandProductSearch::new);
    }
}
