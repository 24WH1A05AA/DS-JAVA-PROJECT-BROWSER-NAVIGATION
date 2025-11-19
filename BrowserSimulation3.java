package browserNavigation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Node {
    String url;
    String timestamp;
    Node prev, next;

    Node(String url) {
        this.url = url;
        this.timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}

public class BrowserSimulation3 extends JFrame {

    JTextField urlField;
    JButton backBtn, forwardBtn, visitBtn, refreshBtn;
    JList<String> historyList;

    DefaultListModel<String> historyModel = new DefaultListModel<>();

    Node head = null, tail = null, current = null;

    JDesktopPane desktopPane;

    BrowserSimulation3() {
        setTitle("Refined Modern Browser");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ------------------- TOP NAV BAR (Gradient) -------------------
        JPanel topPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(155, 180, 245),
                        getWidth(), getHeight(), new Color(215, 225, 255)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        topPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        urlField = new JTextField(35);
        urlField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        urlField.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 140), 1));
        urlField.setCaretColor(Color.BLACK);

        backBtn = createButton("Back");
        forwardBtn = createButton("Forward");
        visitBtn = createPrimaryButton("Visit");
        refreshBtn = createWarningButton("Refresh");

        topPanel.add(backBtn);
        topPanel.add(forwardBtn);
        topPanel.add(urlField);
        topPanel.add(visitBtn);
        topPanel.add(refreshBtn);

        add(topPanel, BorderLayout.NORTH);

        // ------------------- DESKTOP PANE -------------------
        desktopPane = new JDesktopPane();
        desktopPane.setBackground(new Color(245, 247, 255));
        add(desktopPane, BorderLayout.CENTER);

        // ------------------- HISTORY PANEL -------------------
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setPreferredSize(new Dimension(320, 0));
        historyPanel.setBackground(new Color(238, 241, 255));

        JLabel historyLabel = new JLabel(" Browsing History");
        historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        historyLabel.setOpaque(true);
        historyLabel.setBackground(new Color(200, 210, 250));
        historyLabel.setBorder(new EmptyBorder(10, 10, 10, 10));

        historyPanel.add(historyLabel, BorderLayout.NORTH);

        historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Consolas", Font.PLAIN, 14));
        historyList.setBackground(new Color(250, 250, 255));
        historyList.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane historyScroll = new JScrollPane(historyList);
        historyPanel.add(historyScroll, BorderLayout.CENTER);

        add(historyPanel, BorderLayout.EAST);

        // ---------- Actions ----------
        visitBtn.addActionListener(e -> visitPage());
        backBtn.addActionListener(e -> goBack());
        forwardBtn.addActionListener(e -> goForward());
        refreshBtn.addActionListener(e -> refreshBrowser());

        updateButtons();

        setVisible(true);
    }

    // ------------------- BUTTON STYLES -------------------

    JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBackground(new Color(225, 230, 245));
        btn.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 190)));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(100, 32));
        return btn;
    }

    JButton createPrimaryButton(String text) {
        JButton btn = createButton(text);
        btn.setBackground(new Color(90, 130, 255));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createLineBorder(new Color(40, 70, 200)));
        return btn;
    }

    JButton createWarningButton(String text) {
        JButton btn = createButton(text);
        btn.setBackground(new Color(255, 160, 160));
        btn.setBorder(BorderFactory.createLineBorder(new Color(200, 70, 70)));
        return btn;
    }

    // ------------------- VISIT PAGE -------------------
    void visitPage() {
        String url = urlField.getText().trim();
        if (url.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a URL!");
            return;
        }

        Node newNode = new Node(url);

        if (current == null) {
            head = tail = current = newNode;
        } else {
            current.next = newNode;
            newNode.prev = current;
            current = newNode;
        }

        openInternalWindow(current.url, current.timestamp);
        updateHistory();
        updateButtons();
    }

    // ------------------- OPEN INTERNAL WINDOW -------------------
    void openInternalWindow(String page, String time) {
        JInternalFrame frame = new JInternalFrame(page, true, true, true, true);
        frame.setSize(650, 420);
        frame.setVisible(true);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        area.setBackground(new Color(255, 255, 255));
        area.setBorder(new EmptyBorder(15, 15, 15, 15));
        area.setText(
                "Webpage Content\n\n" +
                "URL: " + page + "\n" +
                "Visited: " + time + "\n\n" +
                "--------------------------------------------------\n" +
                "This is a simulated webpage content area.\n" +
                "You can add custom styled elements here."
        );

        frame.add(new JScrollPane(area), BorderLayout.CENTER);
        desktopPane.add(frame);
        frame.moveToFront();
    }

    // ------------------- HISTORY UPDATE -------------------
    void updateHistory() {
        historyModel.clear();
        Node temp = current;

        while (temp != null) {
            historyModel.addElement(temp.url + "   (" + temp.timestamp + ")");
            temp = temp.prev;
        }
    }

    // ------------------- BUTTON STATES -------------------
    void updateButtons() {
        backBtn.setEnabled(current != null && current.prev != null);
        forwardBtn.setEnabled(current != null && current.next != null);
    }

    // Back
    void goBack() {
        if (current != null && current.prev != null) {
            current = current.prev;
            openInternalWindow(current.url, current.timestamp);
            updateHistory();
            updateButtons();
        }
    }

    // Forward
    void goForward() {
        if (current != null && current.next != null) {
            current = current.next;
            openInternalWindow(current.url, current.timestamp);
            updateHistory();
            updateButtons();
        }
    }

    // Refresh (Clear all)
    void refreshBrowser() {
        head = tail = current = null;

        historyModel.clear();

        desktopPane.removeAll();
        desktopPane.repaint();

        updateButtons();

        JOptionPane.showMessageDialog(this,
                "Browser has been refreshed.\nHistory cleared.",
                "Refreshed",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BrowserSimulation3::new);
    }
}
