package burp.opsjwt.model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class JWTTableModel extends AbstractTableModel {
    private final List<JWTRecord> records = new ArrayList<>();
    private final String[] columns = {"#", "URL", "Algorithm", "Secret", "Secret Encoded", "Issue"};

    @Override
    public int getRowCount() {
        return records.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: return Integer.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        JWTRecord record = records.get(rowIndex);
        switch (columnIndex) {
            case 0: return record.getId();
            case 1: return record.getUrl();
            case 2: return record.getAlg();
            case 3: return record.getSecret();
            case 4: return record.getSecretEncoded();
            case 5: return record.getIssue();
            default: return null;
        }
    }

    public synchronized int addRecord(JWTRecord record) {
        records.add(record);
        int index = records.size() - 1;
        fireTableRowsInserted(index, index);
        return index;
    }

    public synchronized JWTRecord getRecord(int rowIndex) {
        return records.get(rowIndex);
    }
}
