package bikefactory.gui;

import bikefactory.model.Bicycle;
import bikefactory.util.BicycleBuilder;
import bikefactory.util.Validator;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;

public class BicycleDialog extends JDialog {
    private static final String[] TYPE_OPTIONS = {
            "Горный", "Шоссейный", "Городской", "Детский", "BMX", "Круизер"
    };

    private final JTextField idField = new JTextField();
    private final JComboBox<String> typeField = new JComboBox<>(TYPE_OPTIONS);
    private final JTextField modelField = new JTextField();
    private final JTextField wheelField = new JTextField();
    private final JTextField gearsField = new JTextField();
    private final JTextField weightField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField priceField = new JTextField();

    private Bicycle result;

    private BicycleDialog(Frame owner, String title, int id, Bicycle existing) {
        super(owner, title, true);
        typeField.setEditable(true);

        idField.setText(String.valueOf(id));
        idField.setEditable(false);

        if (existing != null) {
            typeField.setSelectedItem(existing.getType());
            modelField.setText(existing.getModel());
            wheelField.setText(String.valueOf(existing.getWheelDiameter()));
            gearsField.setText(String.valueOf(existing.getGears()));
            weightField.setText(String.valueOf(existing.getWeight()));
            dateField.setText(Validator.formatIsoDate(existing.getReleaseDate()));
            priceField.setText(String.valueOf(existing.getPrice()));
        } else {
            dateField.setText(Validator.formatIsoDate(new java.util.Date()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Тип:"));
        form.add(typeField);
        form.add(new JLabel("Модель:"));
        form.add(modelField);
        form.add(new JLabel("Диаметр колёс (12-29):"));
        form.add(wheelField);
        form.add(new JLabel("Количество передач (1-36):"));
        form.add(gearsField);
        form.add(new JLabel("Вес, кг (3-40):"));
        form.add(weightField);
        form.add(new JLabel("Дата выпуска (гггг-мм-дд):"));
        form.add(dateField);
        form.add(new JLabel("Цена (1-100000):"));
        form.add(priceField);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Отмена");
        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> {
            result = null;
            dispose();
        });

        JPanel buttons = new JPanel();
        buttons.add(okButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(okButton);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onOk() {
        Map<String, String> fields = new HashMap<>();
        fields.put(BicycleBuilder.ID, idField.getText());
        fields.put(BicycleBuilder.TYPE, String.valueOf(typeField.getEditor().getItem()));
        fields.put(BicycleBuilder.MODEL, modelField.getText());
        fields.put(BicycleBuilder.WHEEL_DIAMETER, wheelField.getText());
        fields.put(BicycleBuilder.GEARS, gearsField.getText());
        fields.put(BicycleBuilder.WEIGHT, weightField.getText());
        fields.put(BicycleBuilder.RELEASE_DATE, dateField.getText());
        fields.put(BicycleBuilder.PRICE, priceField.getText());

        try {
            result = BicycleBuilder.create(fields);
            dispose();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Некорректные данные",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static Bicycle showAddDialog(Frame owner, int newId) {
        BicycleDialog dialog = new BicycleDialog(owner, "Добавить велосипед", newId, null);
        dialog.setVisible(true);
        return dialog.result;
    }

    public static Bicycle showEditDialog(Frame owner, Bicycle existing) {
        BicycleDialog dialog = new BicycleDialog(owner, "Изменить велосипед", existing.getId(), existing);
        dialog.setVisible(true);
        return dialog.result;
    }
}
