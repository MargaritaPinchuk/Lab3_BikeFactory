package bikefactory.gui;

import bikefactory.model.Bicycle;
import bikefactory.util.Validator;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class BicycleTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID", "Тип", "Модель", "Колёса", "Передачи", "Вес, кг", "Дата выпуска", "Цена"
    };

    private List<Bicycle> bikes = new ArrayList<>();

    public void setBikes(List<Bicycle> newBikes) {
        this.bikes = new ArrayList<>(newBikes);
        fireTableDataChanged();
    }

    public Bicycle getBikeAt(int row) {
        if (row < 0 || row >= bikes.size()) {
            return null;
        }
        return bikes.get(row);
    }

    @Override
    public int getRowCount() {
        return bikes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Bicycle bike = bikes.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return bike.getId();
            case 1:
                return bike.getType();
            case 2:
                return bike.getModel();
            case 3:
                return bike.getWheelDiameter();
            case 4:
                return bike.getGears();
            case 5:
                return bike.getWeight();
            case 6:
                return Validator.formatIsoDate(bike.getReleaseDate());
            case 7:
                return bike.getPrice();
            default:
                return null;
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0:
            case 3:
            case 4:
                return Integer.class;
            case 5:
            case 7:
                return Double.class;
            default:
                return String.class;
        }
    }
}
