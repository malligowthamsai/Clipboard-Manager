import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ClipboardManager {

    static DefaultListModel<String> listModel = new DefaultListModel<>();
    static JList<String> list = new JList<>(listModel);

    static java.util.List<String> fullHistory = new ArrayList<>();

    static String lastText = "";
    static final String FILE_NAME = "clipboard_history.txt";

    public static void main(String[] args) {

        JFrame frame = new JFrame("Clipboard Manager");
        frame.setSize(450, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10,10));

        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(mainPanel);

        // 🔍 Search
        JTextField searchField = new JTextField();
        searchField.setBorder(BorderFactory.createTitledBorder("Search"));

        // 📋 List
        list.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(list);

        // 🔘 Buttons
        JPanel bottomPanel = new JPanel();

        JButton clearBtn = new JButton("Clear History");

        bottomPanel.add(clearBtn);

        mainPanel.add(searchField, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // 🔄 Load history
        loadHistory();

        // 🔁 Clipboard monitor
        new Thread(() -> {
            while (true) {
                try {
                    String data = getClipboardText();

                    if (data != null && !data.equals(lastText)) {
                        lastText = data;

                        String entry = getTime() + " → " + data;

                        SwingUtilities.invokeLater(() -> {

                            fullHistory.add(0, entry);
                            listModel.add(0, entry);

                            if (listModel.size() > 10) {
                                listModel.removeElementAt(10);
                            }

                            saveHistory();
                        });
                    }

                    Thread.sleep(1000);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();

        // 🔁 Click to copy again
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = list.getSelectedValue();
                if (selected != null) {
                    String text = selected.split("→")[1].trim();
                    setClipboardText(text);
                }
            }
        });

        // 🔍 Search
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {

                String keyword = searchField.getText().toLowerCase();
                listModel.clear();

                for (String item : fullHistory) {
                    if (item.toLowerCase().contains(keyword)) {
                        listModel.addElement(item);
                    }
                }
            }
        });

        // 🧹 Clear
        clearBtn.addActionListener(e -> {
            fullHistory.clear();
            listModel.clear();
            saveHistory();
        });

        frame.setVisible(true);
    }

    // 📋 Clipboard get
    public static String getClipboardText() {
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            return (String) clipboard.getData(DataFlavor.stringFlavor);
        } catch (Exception e) {
            return null;
        }
    }

    // 📋 Clipboard set
    public static void setClipboardText(String text) {
        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
    }

    // ⏱ Time
    public static String getTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    // 💾 Save
    public static void saveHistory() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (String item : fullHistory) {
                writer.println(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 📂 Load
    public static void loadHistory() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                fullHistory.add(line);
                listModel.addElement(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
