package scers.ui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Base class for the tables in the user interface. Each subclass only
 * says which value goes in each column.
 *
 * @param <T> the type of object shown in each row
 */
public abstract class ListTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private final List<T> rows = new ArrayList<>();

    protected ListTableModel(String... columns) {
        this.columns = columns;
    }

    public void setRows(List<T> newRows) {
        rows.clear();
        rows.addAll(newRows);
        fireTableDataChanged();
    }

    public T getRow(int index) {
        return rows.get(index);
    }

    public List<T> getRows() {
        return new ArrayList<>(rows);
    }

    public int indexOf(T row) {
        return rows.indexOf(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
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
    public Object getValueAt(int row, int column) {
        return valueAt(rows.get(row), column);
    }

    protected abstract Object valueAt(T row, int column);
}
