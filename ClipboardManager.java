import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.util.*;

public class ClipboardManager {

    static DefaultListModel<String> listModel = new DefaultListModel<>();
    static JList<String> list = new JList<>(listModel);

    static String lastText = "";

    public static void main(String[] args) {

        JFrame frame = new JFrame("Clipboard Manager");
        frame.setSize(400, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10,10));

        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(mainPanel);

        // 🔍 Search Field
        JTextField searchField = new JTextField();
        searchField.setBorder(BorderFactory.createTitledBorder("Search"));

        // 📋 List UI
        list.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(list);

        mainPanel.add(searchField, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 🔁 Clipboard Monitoring Thread
        new Thread(() -> {
            while (true) {
                try {
                    String data = getClipboardText();

                    if (data != null && !data.equals(lastText)) {
                        lastText = data;

                        SwingUtilities.invokeLater(() -> {
                            listModel.add(0, data);

                            if (listModel.size() > 10) {
                                listModel.removeElementAt(10);
                            }
                        });
                    }

                    Thread.sleep(1000);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();

        // 🔁 Click to Copy Again
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = list.getSelectedValue();
                if (selected != null) {
                    setClipboardText(selected);
                }
            }
        });

        // 🔍 Search Logic
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                String keyword = searchField.getText().toLowerCase();

                DefaultListModel<String> filtered = new DefaultListModel<>();

                for (int i = 0; i < listModel.size(); i++) {
                    String item = listModel.get(i);
                    if (item.toLowerCase().contains(keyword)) {
                        filtered.addElement(item);
                    }
                }

                list.setModel(filtered);
            }
        });

        frame.setVisible(true);
    }

    // 📋 Get Clipboard Text
    public static String getClipboardText() {
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            return (String) clipboard.getData(DataFlavor.stringFlavor);
        } catch (Exception e) {
            return null;
        }
    }

    // 📋 Set Clipboard Text
    public static void setClipboardText(String text) {
        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
    }
}
