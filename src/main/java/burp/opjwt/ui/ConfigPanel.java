package burp.opjwt.ui;

import burp.opjwt.model.Config;
import burp.opjwt.utils.ConfigManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ConfigPanel extends JPanel {
    private final JComboBox<String> bruteModeBox;
    private final JTextField dictPathField;
    private final JTextField logPathField;
    private final Config config;

    public ConfigPanel(Config config) {
        this.config = config;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. BRUTE_MODE 下拉列表
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("BRUTE_MODE:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        bruteModeBox = new JComboBox<>(new String[]{"ALL", "None", "Base64 (Enc)", "Base64 (Dec)", "MD5"});
        bruteModeBox.setSelectedItem(config.getBruteMode());
        add(bruteModeBox, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        add(new JPanel(), gbc); // 占位

        // 2. 字典文件路径 + 浏览按钮
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Dictionary File Path:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        dictPathField = new JTextField(config.getDictionaryPath());
        add(dictPathField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseDictBtn = new JButton("Browse...");
        browseDictBtn.addActionListener(e -> browseFile(dictPathField, JFileChooser.FILES_ONLY, null));
        add(browseDictBtn, gbc);

        // 3. 结果保存路径 + 浏览目录按钮
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Result Log Path (YAML):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        logPathField = new JTextField(config.getLogPath());
        add(logPathField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseLogBtn = new JButton("Browse Dir...");
        browseLogBtn.addActionListener(e -> browseFile(logPathField, JFileChooser.DIRECTORIES_ONLY, "jwt_crack_report.yaml"));
        add(browseLogBtn, gbc);

        // 4. 配置保存按钮
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3; gbc.weightx = 0;
        JButton saveButton = new JButton("Save Configuration");
        saveButton.addActionListener(e -> saveAction());
        add(saveButton, gbc);

        // 5. 底部填充
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JPanel(), gbc);
    }

    private void browseFile(JTextField targetField, int mode, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(mode);
        
        String currentPath = targetField.getText().trim();
        if (!currentPath.isEmpty()) {
            File currentFile = new File(currentPath);
            if (currentFile.exists()) {
                chooser.setCurrentDirectory(currentFile.isDirectory() ? currentFile : currentFile.getParentFile());
            }
        }

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            if (defaultFileName != null && mode == JFileChooser.DIRECTORIES_ONLY) {
                targetField.setText(new File(selectedFile, defaultFileName).getAbsolutePath());
            } else {
                targetField.setText(selectedFile.getAbsolutePath());
            }
        }
    }

    private void saveAction() {
        String dictPath = dictPathField.getText().trim();
        String logPath = logPathField.getText().trim();

        if (dictPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dictionary path cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        File dictFile = new File(dictPath);
        if (!dictFile.exists() || !dictFile.isFile()) {
            JOptionPane.showMessageDialog(this, "Dictionary file missing or invalid!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!logPath.isEmpty()) {
            File logFile = new File(logPath);
            File parent = logFile.getParentFile();
            if (parent != null && !parent.exists()) {
                JOptionPane.showMessageDialog(this, "Log directory does not exist!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        config.setBruteMode((String) bruteModeBox.getSelectedItem());
        config.setDictionaryPath(dictPath);
        config.setLogPath(logPath);
        
        if (ConfigManager.saveConfig(config)) {
            JOptionPane.showMessageDialog(this, "Configuration saved successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save configuration! Check logs for details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
