package burp.opjwt.ui;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;
import burp.opjwt.model.JWTRecord;
import burp.opjwt.model.JWTTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DashboardPanel extends JPanel {
    private final JTable table;
    private final HttpRequestEditor requestEditor;
    private final HttpResponseEditor responseEditor;
    private final DecodePanel decodePanel;
    private final JTabbedPane mainTab;

    public DashboardPanel(MontoyaApi api, JWTTableModel tableModel, DecodePanel decodePanel, JTabbedPane mainTab) {
        this.decodePanel = decodePanel;
        this.mainTab = mainTab;
        setLayout(new BorderLayout());

        table = new JTable(tableModel);
        
        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(400); // URL
        table.getColumnModel().getColumn(2).setPreferredWidth(80);  // Algorithm
        table.getColumnModel().getColumn(2).setMaxWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(600); // Secret
        table.getColumnModel().getColumn(4).setPreferredWidth(100); // Secret Encoded
        table.getColumnModel().getColumn(4).setMaxWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(100); // Issue
        table.getColumnModel().getColumn(5).setMaxWidth(120);
        
        // 添加右键复制功能
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem copyItem = new JMenuItem("Copy Secret");
        copyItem.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String secret = (String) table.getValueAt(selectedRow, 3);
                if (secret != null && !secret.isEmpty()) {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(secret), null);
                }
            }
        });
        popupMenu.add(copyItem);

        JMenuItem sendToDecodeItem = new JMenuItem("Send to Decode");
        sendToDecodeItem.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                JWTRecord record = tableModel.getRecord(table.convertRowIndexToModel(selectedRow));
                if (record != null) {
                    String secret = record.getSecret();
                    String encoding = record.getSecretEncoded();
                    boolean cracked = secret != null && !secret.isEmpty() && encoding != null && !encoding.isEmpty();
                    decodePanel.setTokenAndSecret(
                        record.getToken(),
                        cracked ? secret : "",
                        cracked ? encoding : ""
                    );
                    mainTab.setSelectedComponent(decodePanel);
                }
            }
        });
        popupMenu.add(sendToDecodeItem);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }

            private void showPopup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < table.getRowCount()) {
                    table.setRowSelectionInterval(row, row);
                }
                popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);

        requestEditor = api.userInterface().createHttpRequestEditor();
        responseEditor = api.userInterface().createHttpResponseEditor();

        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, requestEditor.uiComponent(), responseEditor.uiComponent());
        horizontalSplit.setResizeWeight(0.5);

        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, horizontalSplit);
        verticalSplit.setResizeWeight(0.5);

        add(verticalSplit, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                JWTRecord record = tableModel.getRecord(table.convertRowIndexToModel(selectedRow));
                requestEditor.setRequest(record.getRequest());
                responseEditor.setResponse(record.getResponse());
            }
        });
    }
}
