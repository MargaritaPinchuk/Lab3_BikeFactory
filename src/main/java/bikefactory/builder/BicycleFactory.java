package bikefactory.builder;

import bikefactory.model.Bicycle;
import bikefactory.util.Validator;

import java.util.Date;
import java.util.Map;

/**
 * "Директор" паттерна Builder: не хранит состояние продукта сам,
 * а знает ПРАВИЛЬНЫЙ ПОРЯДОК шагов сборки (это и есть "шаги сборки продукта
 * на фабрике" из задания) и проверяет каждое поле через Validator,
 * прежде чем передать его билдеру. Источник данных (Map полей) один и тот
 * же для txt/XML/JSON - так что фабрика переиспользуется всеми тремя.
 */
public class BicycleFactory {
    public static final String ID = "id";
    public static final String TYPE = "type";
    public static final String MODEL = "model";
    public static final String WHEEL_DIAMETER = "wheelDiameter";
    public static final String GEARS = "gears";
    public static final String WEIGHT = "weight";
    public static final String RELEASE_DATE = "releaseDate";
    public static final String PRICE = "price";

    public Bicycle buildFromFields(Map<String, String> fields) {
        BicycleBuilderSteps builder = new ConcreteBicycleBuilder();

        int id = Validator.parseInt(require(fields, ID), "id", 1, 999999);
        String type = Validator.parseText(require(fields, TYPE), "тип");
        String model = Validator.parseText(require(fields, MODEL), "модель");
        int wheel = Validator.parseInt(require(fields, WHEEL_DIAMETER), "диаметр колёс", 12, 29);
        int gears = Validator.parseInt(require(fields, GEARS), "количество передач", 1, 36);
        double weight = Validator.parseDouble(require(fields, WEIGHT), "вес", 3, 40);
        Date releaseDate = Validator.parseIsoDate(require(fields, RELEASE_DATE), "дата выпуска");
        double price = Validator.parseDouble(require(fields, PRICE), "цена", 1, 100000);

        // порядок шагов сборки задаёт именно фабрика, а не вызывающий код
        builder.setId(id);
        builder.setType(type);
        builder.setModel(model);
        builder.setWheelDiameter(wheel);
        builder.setGears(gears);
        builder.setWeight(weight);
        builder.setReleaseDate(releaseDate);
        builder.setPrice(price);

        return builder.build();
    }

    private static String require(Map<String, String> fields, String name) {
        String value = fields.get(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("отсутствует поле '" + name + "'");
        }
        return value;
    }
}
