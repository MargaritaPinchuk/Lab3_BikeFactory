package bikefactory.gui;

import bikefactory.io.xml.XmlParserType;
import bikefactory.model.Bicycle;
import bikefactory.service.BikeManager;
import bikefactory.storage.DataFileConnection;
import bikefactory.util.ErrorLogger;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class MainFrame extends JFrame {
    private final BikeManager manager;

    private final BicycleTableModel tableModel = new BicycleTableModel();
    private final JTable table = new JTable(tableModel);
    private final DefaultListModel<String> typeListModel = new DefaultListModel<>();
    private final JList<String> typeList = new JList<>(typeListModel);
    private final JLabel statusLabel = new JLabel("Готово");
    private final JTextField searchField = new JTextField(8);
    private final JComboBox<XmlParserType> xmlParserBox = new JComboBox<>(XmlParserType.values());
    private final JComboBox<String> sortFieldBox = new JComboBox<>(
            new String[]{"Тип", "Модель", "Вес", "Дата выпуска", "Цена"});

    private final List<Component> busyLockedComponents = new ArrayList<>();

    public MainFrame(BikeManager manager) {
        super("Фабрика велосипедов");
        try {
            java.net.URL iconUrl = getClass().getClassLoader().getResource("icon.jpg");
            if (iconUrl != null) {
                setIconImage(new javax.swing.ImageIcon(iconUrl).getImage());
            }
        } catch (Exception e) {
            System.out.println("Не удалось загрузить иконку: " +  e.getMessage());
        }
        this.manager = manager;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(buildTypeListPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonsPanel(), BorderLayout.SOUTH);
        add(buildTopPanel(), BorderLayout.NORTH);

        setSize(1000, 600);
        setLocationRelativeTo(null);

        refreshTable();
    }

    private JPanel buildTypeListPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Фильтр по типу"));
        typeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        typeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                applyFilter();
            }
        });
        panel.add(new JScrollPane(typeList), BorderLayout.CENTER);
        panel.setPreferredSize(new java.awt.Dimension(160, 0));
        return panel;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        return new JScrollPane(table);
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Поиск по ID:"));
        panel.add(searchField);
        JButton searchButton = new JButton("Найти");
        searchButton.addActionListener(e -> onSearch());
        panel.add(searchButton);

        panel.add(new JLabel("   Сортировать по:"));
        panel.add(sortFieldBox);
        JButton sortAscButton = new JButton("По возрастанию");
        JButton sortDescButton = new JButton("По убыванию");
        sortAscButton.addActionListener(e -> onSort(true));
        sortDescButton.addActionListener(e -> onSort(false));
        panel.add(sortAscButton);
        panel.add(sortDescButton);

        panel.add(statusLabel);
        busyLockedComponents.add(searchButton);
        busyLockedComponents.add(sortAscButton);
        busyLockedComponents.add(sortDescButton);
        return panel;
    }

    private JPanel buildButtonsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());
        row1.add(addButton);
        row1.add(editButton);
        row1.add(deleteButton);

        row1.add(new JLabel("   XML-парсер:"));
        row1.add(xmlParserBox);
        JButton loadXmlButton = new JButton("Загрузить XML");
        JButton saveXmlButton = new JButton("Сохранить XML");
        loadXmlButton.addActionListener(e -> onLoadXml());
        saveXmlButton.addActionListener(e -> onSaveXml());
        row1.add(loadXmlButton);
        row1.add(saveXmlButton);

        JButton loadJsonButton = new JButton("Загрузить JSON");
        JButton saveJsonButton = new JButton("Сохранить JSON");
        loadJsonButton.addActionListener(e -> onLoadJson());
        saveJsonButton.addActionListener(e -> onSaveJson());
        row1.add(loadJsonButton);
        row1.add(saveJsonButton);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encryptButton = new JButton("Зашифровать");
        JButton decryptButton = new JButton("Расшифровать");
        JButton backupButton = new JButton("Архивировать (zip)");
        encryptButton.addActionListener(e -> onEncrypt());
        decryptButton.addActionListener(e -> onDecrypt());
        backupButton.addActionListener(e -> onBackup());
        row2.add(encryptButton);
        row2.add(decryptButton);
        row2.add(backupButton);

        panel.add(row1);
        panel.add(row2);

        busyLockedComponents.add(addButton);
        busyLockedComponents.add(editButton);
        busyLockedComponents.add(deleteButton);
        busyLockedComponents.add(loadXmlButton);
        busyLockedComponents.add(saveXmlButton);
        busyLockedComponents.add(loadJsonButton);
        busyLockedComponents.add(saveJsonButton);
        busyLockedComponents.add(encryptButton);
        busyLockedComponents.add(decryptButton);
        busyLockedComponents.add(backupButton);
        return panel;
    }

    private void onAdd() {
        Bicycle bike = BicycleDialog.showAddDialog(this, manager.nextId());
        if (bike == null) {
            return;
        }
        manager.addBike(bike);
        refreshTable();
    }

    private void onEdit() {
        Bicycle selected = getSelectedBike();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите велосипед в таблице.");
            return;
        }
        Bicycle edited = BicycleDialog.showEditDialog(this, selected);
        if (edited == null) {
            return;
        }
        manager.updateBike(edited);
        refreshTable();
    }

    private void onDelete() {
        Bicycle selected = getSelectedBike();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите велосипед в таблице.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить велосипед с id " + selected.getId() + "?", "Подтверждение",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.removeBike(selected.getId());
            refreshTable();
        }
    }

    private void onSearch() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID должен быть целым числом.");
            return;
        }
        Bicycle bike = manager.findBike(id);
        if (bike == null) {
            JOptionPane.showMessageDialog(this, "Велосипед с id " + id + " не найден.");
        } else {
            JOptionPane.showMessageDialog(this, bike.toString(), "Найдено",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void onSort(boolean ascending) {
        int field = sortFieldBox.getSelectedIndex() + 1;
        manager.sortList(field, ascending);
        refreshTable();
    }

    private void onLoadXml() {
        XmlParserType type = (XmlParserType) xmlParserBox.getSelectedItem();
        BackgroundTask.run(this, statusLabel, "Чтение XML (" + type.getTitle() + ")...",
                lockedComponents(),
                () -> manager.loadFromXml(type),
                this::refreshTable);
    }

    private void onSaveXml() {
        BackgroundTask.run(this, statusLabel, "Запись XML...", lockedComponents(),
                manager::saveToXml, null);
    }

    private void onLoadJson() {
        BackgroundTask.run(this, statusLabel, "Чтение JSON...", lockedComponents(),
                manager::loadFromJson, this::refreshTable);
    }

    private void onSaveJson() {
        BackgroundTask.run(this, statusLabel, "Запись JSON...", lockedComponents(),
                manager::saveToJson, null);
    }

    private void onEncrypt() {
        BackgroundTask.run(this, statusLabel, "Шифрование файла данных...", lockedComponents(),
                manager::encryptDataFile, null);
    }

    private void onDecrypt() {
        BackgroundTask.run(this, statusLabel, "Расшифрование файла данных...", lockedComponents(),
                manager::decryptDataFile, null);
    }

    private void onBackup() {
        BackgroundTask.run(this, statusLabel, "Архивация данных...", lockedComponents(),
                () -> manager.backupToZip("backup.zip"), null);
    }

    private Component[] lockedComponents() {
        return busyLockedComponents.toArray(new Component[0]);
    }

    private Bicycle getSelectedBike() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getBikeAt(table.convertRowIndexToModel(row));
    }

    private void refreshTable() {
        List<Bicycle> all = manager.getAllBikes();
        rebuildTypeList(all);
        applyFilter();
    }

    private void rebuildTypeList(List<Bicycle> all) {
        String previouslySelected = typeList.getSelectedValue();
        TreeSet<String> types = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Bicycle bike : all) {
            types.add(bike.getType());
        }
        typeListModel.clear();
        typeListModel.addElement("Все");
        for (String type : types) {
            typeListModel.addElement(type);
        }
        if (previouslySelected != null && typeListModel.contains(previouslySelected)) {
            typeList.setSelectedValue(previouslySelected, true);
        } else {
            typeList.setSelectedIndex(0);
        }
    }

    private void applyFilter() {
        String selectedType = typeList.getSelectedValue();
        List<Bicycle> all = manager.getAllBikes();
        if (selectedType == null || "Все".equals(selectedType)) {
            tableModel.setBikes(all);
            return;
        }
        List<Bicycle> filtered = new ArrayList<>();
        for (Bicycle bike : all) {
            if (bike.getType().equalsIgnoreCase(selectedType)) {
                filtered.add(bike);
            }
        }
        tableModel.setBikes(filtered);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ErrorLogger logger = new ErrorLogger("errors.log");
            DataFileConnection connection = DataFileConnection.getInstance("bikes.txt");
            BikeManager manager = new BikeManager(connection, logger);
            manager.loadFromFile();

            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}
