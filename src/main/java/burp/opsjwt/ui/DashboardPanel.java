package burp.opsjwt.ui;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;
import burp.opsjwt.model.JWTRecord;
import burp.opsjwt.model.JWTTableModel;

import javax.swing.*;
import javax.swing.RowSorter.SortKey;
import javax.swing.SortOrder;
import javax.swing.border.Border;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.Collections;
import java.util.List;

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

        // 启用 Burp 样式的列排序：点击表头切换升降序，列名右侧显示 chevron 箭头
        table.setAutoCreateRowSorter(true);
        table.getRowSorter().setSortKeys(Collections.singletonList(new SortKey(0, SortOrder.ASCENDING)));
        table.getTableHeader().setDefaultRenderer(new SortableHeaderRenderer());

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

    /**
     * 自绘表头渲染器：从 UIManager 取 Burp L&F 的表头颜色/边框/字体，
     * 保证无论 delegate 是否返回 JLabel 都能正确显示 chevron 排序箭头。
     */
    private static class SortableHeaderRenderer extends JLabel implements TableCellRenderer {
        SortableHeaderRenderer() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setHorizontalTextPosition(SwingConstants.LEFT);
            setIconTextGap(4);
            Border border = UIManager.getBorder("TableHeader.cellBorder");
            if (border != null) setBorder(border);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Color bg = UIManager.getColor("TableHeader.background");
            Color fg = UIManager.getColor("TableHeader.foreground");
            if (bg == null) bg = table.getTableHeader().getBackground();
            if (fg == null) fg = table.getTableHeader().getForeground();
            setBackground(bg);
            setForeground(fg);
            setFont(table.getTableHeader().getFont());

            setText(value == null ? "" : value.toString());

            Icon icon = null;
            RowSorter<? extends TableModel> sorter = table.getRowSorter();
            if (sorter != null) {
                List<? extends SortKey> keys = sorter.getSortKeys();
                if (keys != null && !keys.isEmpty()) {
                    SortKey primary = keys.get(0);
                    if (primary.getColumn() == column && primary.getSortOrder() != SortOrder.UNSORTED) {
                        icon = new ChevronIcon(primary.getSortOrder() == SortOrder.ASCENDING, getForeground());
                    }
                }
            }
            setIcon(icon);
            return this;
        }
    }

    /**
     * 按 Burp 使用的 Lucide chevron SVG 路径绘制排序箭头：
     * 升序 <path d="m17 14l-5-5m0 0l-5 5"/> (chevron-up)
     * 降序 <path d="m7 10l5 5m0 0l5-5"/>  (chevron-down)
     */
    private static class ChevronIcon implements Icon {
        private final boolean ascending;
        private final Color color;
        private final int size = 14;

        ChevronIcon(boolean ascending, Color color) {
            this.ascending = ascending;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.translate(x, y);
            g2d.scale(size / 24.0, size / 24.0);
            g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.setColor(color);

            Path2D.Float path = new Path2D.Float();
            if (ascending) {
                // m17 14l-5-5m0 0l-5 5 -> (17,14) -> (12,9) -> (7,14)
                path.moveTo(17, 14);
                path.lineTo(12, 9);
                path.moveTo(12, 9);
                path.lineTo(7, 14);
            } else {
                // m7 10l5 5m0 0l5-5 -> (7,10) -> (12,15) -> (17,10)
                path.moveTo(7, 10);
                path.lineTo(12, 15);
                path.moveTo(12, 15);
                path.lineTo(17, 10);
            }
            g2d.draw(path);
            g2d.dispose();
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }
    }
}
