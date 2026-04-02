import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductMaker {

    private static final int ID_LEN = 6;
    private static final int NAME_LEN = 35;
    private static final int DESC_LEN = 75;
    private static final int RECORD_SIZE = (ID_LEN + NAME_LEN + DESC_LEN) * 2 + Double.BYTES;

    JButton addButton;
    JFileChooser fileChooser;
    File selectedFile;
    JFrame frame;
    JPanel panel;
    JTextField nameField;
    JTextField descField;
    JTextField priceField;
    JButton cancelButton;

    public RandProductMaker() {
        frame = new JFrame();
        frame.setTitle("RandProductMaker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        frame.setContentPane(panel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Name:"), gbc);

        nameField = new JTextField(22);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Description:"), gbc);

        descField = new JTextField(22);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(descField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Price:"), gbc);

        priceField = new JTextField(22);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(priceField, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        addButton = new JButton("Add");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        fileChooser = new JFileChooser();

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            String priceText = priceField.getText().trim();

            if (name.isEmpty() || desc.isEmpty() || priceText.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all the fields");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceText);
                if (price < 0) {
                    JOptionPane.showMessageDialog(frame, "Price must be 0 or greater.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid numeric price.");
                return;
            }

            if (!ensureOutputFileSelected()) {
                return;
            }

            try {
                appendRecord(name, desc, price);
                clearFields();
                JOptionPane.showMessageDialog(frame, "Record added successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error writing record: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> {
            frame.dispose();
        });

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private boolean ensureOutputFileSelected() {
        if (selectedFile != null) {
            return true;
        }

        int option = fileChooser.showSaveDialog(frame);
        if (option != JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(frame, "File selection cancelled.");
            return false;
        }

        selectedFile = fileChooser.getSelectedFile();
        return true;
    }

    private void appendRecord(String name, String desc, double price) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(selectedFile, "rw")) {
            raf.seek(raf.length());

            long recordIndex = raf.length() / RECORD_SIZE;
            String id = String.format("%06d", recordIndex + 1);

            writeFixedString(raf, id, ID_LEN);
            writeFixedString(raf, name, NAME_LEN);
            writeFixedString(raf, desc, DESC_LEN);
            raf.writeDouble(price);
        }
    }

    private void writeFixedString(RandomAccessFile raf, String value, int length) throws IOException {
        String normalized = value == null ? "" : value.trim();
        if (normalized.length() > length) {
            normalized = normalized.substring(0, length);
        } else {
            normalized = String.format("%-" + length + "s", normalized);
        }
        raf.writeChars(normalized);
    }

    private void clearFields() {
        nameField.setText("");
        descField.setText("");
        priceField.setText("");
        nameField.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RandProductMaker::new);
    }

}
