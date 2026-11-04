package burp.opsjwt.ui;

import burp.opsjwt.logic.JWTCracker;
import burp.opsjwt.utils.JsonFormatter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.awt.geom.Path2D;

public class DecodePanel extends JPanel {
    private final JTextArea tokenArea;
    private final JTextField secretField;
    private final JComboBox<String> encodingCombo;
    
    private final JTextArea headerArea;
    private final JTextArea payloadArea;
    private final JLabel signatureStatusLabel;
    private final JTextArea signatureDetailArea;

    private final JLabel tokenStatusLabel;
    private final JLabel iatLabel;
    private final JLabel nbfLabel;
    private final JLabel expLabel;

    private JSplitPane mainSplit;
    private JSplitPane leftSplit;
    private JSplitPane rightSplit1;
    private JSplitPane rightSplit2;
    private JPanel headerPanel;
    private JPanel signaturePanel;
    private JPanel secretPanel;
    private JPanel secretWrapper;
    private JPanel payloadWrapper;

    private boolean isUpdating = false;

    public DecodePanel() {
        setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Left Panel (Token & Secret) ---
        JPanel leftPanel = new JPanel(new BorderLayout());

        // 1. Token Area
        tokenArea = new JTextArea();
        tokenArea.setLineWrap(true);
        tokenArea.setWrapStyleWord(true);
        tokenArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane tokenScroll = new JScrollPane(tokenArea);
        
        JPanel tokenPanel = new JPanel(new BorderLayout());
        tokenPanel.setBorder(BorderFactory.createTitledBorder("JWT Token"));
        tokenPanel.add(tokenScroll, BorderLayout.CENTER);

        tokenStatusLabel = new JLabel("Please enter a JWT Token");
        tokenStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        tokenStatusLabel.setForeground(Color.GRAY);
        tokenStatusLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 2));

        JPanel tokenWrapper = new JPanel(new BorderLayout(2, 2));
        tokenWrapper.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        tokenWrapper.add(tokenPanel, BorderLayout.CENTER);
        tokenWrapper.add(tokenStatusLabel, BorderLayout.SOUTH);

        // 2. Secret Area
        secretPanel = new JPanel(new BorderLayout());
        secretPanel.setBorder(BorderFactory.createTitledBorder("Secret"));

        secretField = new JTextField();
        secretField.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel secretFieldWrapper = new JPanel(new BorderLayout());
        secretFieldWrapper.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        secretFieldWrapper.add(secretField, BorderLayout.CENTER);
        secretPanel.add(secretFieldWrapper, BorderLayout.CENTER);

        signatureStatusLabel = new JLabel(" ", JLabel.LEFT);
        signatureStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        signatureStatusLabel.setForeground(Color.GRAY);

        JPanel statusAndConfigPanel = new JPanel(new BorderLayout());
        statusAndConfigPanel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 5));
        statusAndConfigPanel.add(signatureStatusLabel, BorderLayout.WEST);

        JPanel secretConfigPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JLabel formatLabel = new JLabel("Format:");
        formatLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        secretConfigPanel.add(formatLabel);
        encodingCombo = new JComboBox<>(new String[]{"UTF-8", "Base64 (Enc)", "Base64 (Dec)", "MD5"});
        encodingCombo.setFont(new Font("SansSerif", Font.PLAIN, 11)); // 稍微减小下拉菜单字体以搭配紧凑布局
        secretConfigPanel.add(encodingCombo);
        statusAndConfigPanel.add(secretConfigPanel, BorderLayout.EAST);

        secretWrapper = new JPanel(new BorderLayout(2, 2));
        secretWrapper.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        secretWrapper.add(secretPanel, BorderLayout.CENTER);
        secretWrapper.add(statusAndConfigPanel, BorderLayout.SOUTH);

        leftSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tokenWrapper, secretWrapper);
        leftSplit.setResizeWeight(1.0);
        leftSplit.setDividerSize(8);
        leftPanel.add(leftSplit, BorderLayout.CENTER);

        // --- Right Panel (Header, Payload, Signature) ---
        // 1. Header Area
        headerArea = new JTextArea(4, 20);
        headerArea.setEditable(false);
        headerArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane headerScroll = new JScrollPane(headerArea);
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5),
            BorderFactory.createTitledBorder("Header (Decoded)")
        ));
        headerPanel.add(headerScroll, BorderLayout.CENTER);

        // 2. Payload Area
        payloadArea = new JTextArea();
        payloadArea.setEditable(false);
        payloadArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane payloadScroll = new JScrollPane(payloadArea);
        
        JPanel payloadPanel = new JPanel(new BorderLayout());
        payloadPanel.setBorder(BorderFactory.createTitledBorder("Payload (Decoded)"));
        payloadPanel.add(payloadScroll, BorderLayout.CENTER);

        JPanel timeInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        timeInfoPanel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 2));
        
        iatLabel = new JLabel("iat: N/A");
        iatLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        iatLabel.setForeground(Color.DARK_GRAY);
        iatLabel.setIcon(new SvgIcon("iat"));
        iatLabel.setIconTextGap(5);
        
        nbfLabel = new JLabel("nbf: N/A");
        nbfLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        nbfLabel.setForeground(Color.DARK_GRAY);
        nbfLabel.setIconTextGap(5);
        nbfLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        expLabel = new JLabel("exp: N/A");
        expLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        expLabel.setForeground(Color.DARK_GRAY);
        expLabel.setIconTextGap(5);
        expLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        timeInfoPanel.add(iatLabel);
        timeInfoPanel.add(nbfLabel);
        timeInfoPanel.add(expLabel);

        payloadWrapper = new JPanel(new BorderLayout(2, 2));
        payloadWrapper.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        payloadWrapper.add(payloadPanel, BorderLayout.CENTER);
        payloadWrapper.add(timeInfoPanel, BorderLayout.SOUTH);

        // 3. Signature Area
        signaturePanel = new JPanel(new BorderLayout(5, 5));
        signaturePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5),
            BorderFactory.createTitledBorder("Signature")
        ));

        signatureDetailArea = new JTextArea(1, 20);
        signatureDetailArea.setEditable(false);
        signatureDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane signatureDetailScroll = new JScrollPane(signatureDetailArea);
        signaturePanel.add(signatureDetailScroll, BorderLayout.CENTER);

        // Right Splits
        rightSplit1 = new JSplitPane(JSplitPane.VERTICAL_SPLIT, headerPanel, payloadWrapper);
        rightSplit1.setResizeWeight(0.0);
        rightSplit1.setDividerSize(8);

        rightSplit2 = new JSplitPane(JSplitPane.VERTICAL_SPLIT, rightSplit1, signaturePanel);
        rightSplit2.setResizeWeight(1.0);
        rightSplit2.setDividerSize(8);

        // --- Main Split (Left & Right) ---
        mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightSplit2);
        mainSplit.setResizeWeight(0.55);
        mainSplit.setDividerSize(8);
        add(mainSplit, BorderLayout.CENTER);

        // --- Event Listeners ---
        DocumentListener liveUpdateListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { triggerUpdate(); }
            @Override
            public void removeUpdate(DocumentEvent e) { triggerUpdate(); }
            @Override
            public void changedUpdate(DocumentEvent e) { triggerUpdate(); }
        };

        tokenArea.getDocument().addDocumentListener(liveUpdateListener);
        secretField.getDocument().addDocumentListener(liveUpdateListener);
        encodingCombo.addActionListener(e -> triggerUpdate());
    }

    private void triggerUpdate() {
        if (isUpdating) return;
        SwingUtilities.invokeLater(this::updateDecode);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> {
            mainSplit.setDividerLocation(0.55);
            int targetDivider = leftSplit.getHeight() - secretWrapper.getPreferredSize().height - leftSplit.getDividerSize();
            leftSplit.setDividerLocation(targetDivider);
            rightSplit1.setDividerLocation(headerPanel.getPreferredSize().height + rightSplit1.getDividerSize());
            rightSplit2.setDividerLocation(targetDivider);
        });
    }

    public void setTokenAndSecret(String token, String secret, String encoding) {
        isUpdating = true;
        try {
            tokenArea.setText(token != null ? token : "");
            secretField.setText(secret != null && !secret.isEmpty() ? secret : "");
            if (encoding != null && !encoding.isEmpty()) {
                encodingCombo.setSelectedItem(encoding);
            } else {
                encodingCombo.setSelectedIndex(0);
            }
        } finally {
            isUpdating = false;
        }
        updateDecode();
    }

    private void updateDecode() {
        String token = tokenArea.getText().trim();
        if (token.isEmpty()) {
            clearFields();
            return;
        }

        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            headerArea.setText("Invalid JWT format (must have at least Header and Payload separated by dot)");
            payloadArea.setText("");
            signatureStatusLabel.setText("✗ Invalid Signature");
            signatureStatusLabel.setForeground(Color.RED);
            signatureDetailArea.setText("JWT must consist of header, payload, and signature separated by dots.");
            
            tokenStatusLabel.setText("✗ Invalid JWT Format");
            tokenStatusLabel.setForeground(Color.RED);
            iatLabel.setText("Issued At (iat): N/A");
            expLabel.setText("Expiration Time (exp): N/A");
            return;
        }

        String headerJson = "";
        String payloadJson = "";
        String alg = "HS256";
        boolean headerDecoded = false;
        boolean payloadDecoded = false;

        // 1. Decode Header
        try {
            byte[] headerBytes = Base64.getUrlDecoder().decode(parts[0]);
            headerJson = new String(headerBytes, StandardCharsets.UTF_8);
            headerArea.setText(JsonFormatter.format(headerJson));
            
            // Extract Algorithm
            Pattern algPattern = Pattern.compile("\"alg\"\\s*:\\s*\"([^\"]+)\"");
            Matcher m = algPattern.matcher(headerJson);
            if (m.find()) {
                alg = m.group(1);
            }
            headerDecoded = true;
        } catch (Exception e) {
            headerArea.setText("Error decoding Header: " + e.getMessage() + "\nRaw base64: " + parts[0]);
        }

        // 2. Decode Payload
        try {
            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            payloadJson = new String(payloadBytes, StandardCharsets.UTF_8);
            payloadArea.setText(JsonFormatter.format(payloadJson));
            payloadDecoded = true;
        } catch (Exception e) {
            payloadArea.setText("Error decoding Payload: " + e.getMessage() + "\nRaw base64: " + parts[1]);
        }

        // Update Token Status Label
        if (headerDecoded && payloadDecoded) {
            tokenStatusLabel.setText("✓ Valid JWT");
            tokenStatusLabel.setForeground(new Color(0, 153, 76)); // Soft green
        } else {
            tokenStatusLabel.setText("✗ Invalid JWT Format");
            tokenStatusLabel.setForeground(Color.RED);
        }

        // Parse iat, nbf and exp
        String iatVal = "N/A";
        String nbfVal = "N/A";
        String expVal = "N/A";
        boolean hasExp = false;
        long expSec = 0;
        
        if (payloadDecoded) {
            Pattern iatPattern = Pattern.compile("\"iat\"\\s*:\\s*(\\d+)");
            Pattern nbfPattern = Pattern.compile("\"nbf\"\\s*:\\s*(\\d+)");
            Pattern expPattern = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)");
            
            Matcher iatMatcher = iatPattern.matcher(payloadJson);
            if (iatMatcher.find()) {
                try {
                    long iatSec = Long.parseLong(iatMatcher.group(1));
                    iatVal = formatTimestamp(iatSec);
                    iatLabel.setIcon(new SvgIcon("iat"));
                } catch (Exception e) {
                    iatVal = "Invalid (" + iatMatcher.group(1) + ")";
                    iatLabel.setIcon(null);
                }
            } else {
                iatLabel.setIcon(null);
            }

            Matcher nbfMatcher = nbfPattern.matcher(payloadJson);
            if (nbfMatcher.find()) {
                try {
                    long nbfSec = Long.parseLong(nbfMatcher.group(1));
                    nbfVal = formatTimestamp(nbfSec);
                    nbfLabel.setIcon(new SvgIcon("iat"));
                } catch (Exception e) {
                    nbfVal = "Invalid (" + nbfMatcher.group(1) + ")";
                    nbfLabel.setIcon(null);
                }
            } else {
                nbfLabel.setIcon(null);
            }

            Matcher expMatcher = expPattern.matcher(payloadJson);
            if (expMatcher.find()) {
                try {
                    expSec = Long.parseLong(expMatcher.group(1));
                    expVal = formatTimestamp(expSec);
                    hasExp = true;
                } catch (Exception e) {
                    expVal = "Invalid (" + expMatcher.group(1) + ")";
                }
            }
        } else {
            iatLabel.setIcon(null);
            nbfLabel.setIcon(null);
            expLabel.setIcon(null);
        }
        
        iatLabel.setText("iat: " + iatVal);
        nbfLabel.setText("nbf: " + nbfVal);
        expLabel.setText("exp: " + expVal);

        if (hasExp) {
            long currentTimeSec = System.currentTimeMillis() / 1000;
            if (expSec >= currentTimeSec) {
                expLabel.setIcon(new SvgIcon("exp-valid"));
                expLabel.setForeground(new Color(0, 153, 76)); // Soft green
            } else {
                expLabel.setIcon(new SvgIcon("exp-invalid"));
                expLabel.setForeground(Color.RED); // Soft red
            }
        } else {
            expLabel.setIcon(null);
            expLabel.setForeground(Color.DARK_GRAY);
        }

        // 3. Verify Signature
        String originalSignature = parts.length == 3 ? parts[2] : "";

        if ("none".equalsIgnoreCase(alg)) {
            signatureStatusLabel.setText("✓ Valid secret");
            signatureStatusLabel.setForeground(new Color(0, 153, 76)); // Soft green
            signatureDetailArea.setText("N/A (Algorithm is 'none')");
            return;
        }

        if (originalSignature.isEmpty()) {
            signatureStatusLabel.setText("✗ Invalid Signature");
            signatureStatusLabel.setForeground(Color.RED);
            signatureDetailArea.setText("N/A (No Signature in Token)");
            return;
        }

        signatureDetailArea.setText(originalSignature);

        String secretText = secretField.getText();
        if (secretText.isEmpty()) {
            signatureStatusLabel.setText("✗ Invalid Signature");
            signatureStatusLabel.setForeground(Color.RED);
            return;
        }

        String encoding = (String) encodingCombo.getSelectedItem();
        byte[] secretBytes = JWTCracker.encodeSecret(secretText, encoding);
        if (secretBytes == null) {
            signatureStatusLabel.setText("✗ Invalid Signature");
            signatureStatusLabel.setForeground(Color.RED);
            return;
        }

        boolean isValid = JWTCracker.verify(alg, parts[0], parts[1], originalSignature, secretBytes);
        if (isValid) {
            signatureStatusLabel.setText("✓ Valid secret");
            signatureStatusLabel.setForeground(new Color(0, 153, 76)); // Soft green
        } else {
            signatureStatusLabel.setText("✗ Invalid Signature");
            signatureStatusLabel.setForeground(Color.RED);
        }
        
        // 强制重绘和重布局，确保 Icon 改变后能够正确刷新排版
        this.revalidate();
        this.repaint();
    }

    private String formatTimestamp(long seconds) {
        try {
            java.time.Instant instant = java.time.Instant.ofEpochSecond(seconds);
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                    .ofPattern("yyyy/MM/dd HH:mm:ss")
                    .withZone(java.time.ZoneId.systemDefault());
            return formatter.format(instant);
        } catch (Exception e) {
            return "Error formatting (" + seconds + ")";
        }
    }

    private void clearFields() {
        headerArea.setText("");
        payloadArea.setText("");
        signatureStatusLabel.setText(" ");
        signatureStatusLabel.setForeground(Color.GRAY);
        signatureDetailArea.setText("");
        tokenStatusLabel.setText("Please enter a JWT Token");
        tokenStatusLabel.setForeground(Color.GRAY);
        iatLabel.setText("iat: N/A");
        iatLabel.setIcon(null);
        nbfLabel.setText("nbf: N/A");
        nbfLabel.setIcon(null);
        expLabel.setText("exp: N/A");
        expLabel.setIcon(null);
        expLabel.setForeground(Color.DARK_GRAY);
    }

    private static class SvgIcon implements Icon {
        private final String type;
        private final int width = 14;
        private final int height = 14;

        public SvgIcon(String type) {
            this.type = type;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.translate(x, y);
            // 缩放到 14/24 视口
            g2d.scale(14.0 / 24.0, 14.0 / 24.0);
            g2d.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if ("iat".equals(type)) {
                g2d.setColor(new Color(128, 128, 128, 180)); // Soft gray
                // 路径: M12 8v4l3 3
                g2d.drawLine(12, 8, 12, 12);
                g2d.drawLine(12, 12, 15, 15);
                // 路径: m6-3a9 9 0 11-18 0 9 9 0 0118 0z (圆心12, 12, 半径9)
                g2d.drawOval(3, 3, 18, 18);
            } else if ("exp-valid".equals(type)) {
                g2d.setColor(new Color(0, 153, 76)); // Soft green
                // M12 6v6l4 2
                g2d.drawLine(12, 6, 12, 12);
                g2d.drawLine(12, 12, 16, 14);
                // M22 12a10 10 0 1 0-11 9.95 (大部分圆弧，避开右下角勾子)
                g2d.drawArc(2, 2, 20, 20, 0, 265);
                // m22 16l-5.5 5.5L14 19
                Path2D.Float check = new Path2D.Float();
                check.moveTo(14, 19);
                check.lineTo(16.5f, 21.5f);
                check.lineTo(22, 16);
                g2d.draw(check);
            } else if ("exp-invalid".equals(type)) {
                g2d.setColor(Color.RED);
                // M12 6v6l4 2
                g2d.drawLine(12, 6, 12, 12);
                g2d.drawLine(12, 12, 16, 14);
                // m20 12v5
                g2d.drawLine(20, 12, 20, 17);
                // m20 21h.01 -> 叹号点使用 fillOval 替代以防零长度线段被忽略
                g2d.fillOval(19, 20, 2, 2);
                // M21.25 8.2A10 10 0 1 0 16 21.16 (避开右侧叹号区域)
                g2d.drawArc(2, 2, 20, 20, 22, 272);
            }

            g2d.dispose();
        }

        @Override
        public int getIconWidth() { return width; }
        @Override
        public int getIconHeight() { return height; }
    }
}
