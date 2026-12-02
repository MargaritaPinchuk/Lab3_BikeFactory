package bikefactory.util;

import bikefactory.builder.BicycleFactory;
import bikefactory.model.Bicycle;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BicycleBuilder {
    public static final String ID = BicycleFactory.ID;
    public static final String TYPE = BicycleFactory.TYPE;
    public static final String MODEL = BicycleFactory.MODEL;
    public static final String WHEEL_DIAMETER = BicycleFactory.WHEEL_DIAMETER;
    public static final String GEARS = BicycleFactory.GEARS;
    public static final String WEIGHT = BicycleFactory.WEIGHT;
    public static final String RELEASE_DATE = BicycleFactory.RELEASE_DATE;
    public static final String PRICE = BicycleFactory.PRICE;

    public static final String[] FIELDS = {
            ID, TYPE, MODEL, WHEEL_DIAMETER, GEARS, WEIGHT, RELEASE_DATE, PRICE
    };

    private static final BicycleFactory FACTORY = new BicycleFactory();

    private BicycleBuilder() {
    }

    public static Bicycle create(Map<String, String> fields) {
        return FACTORY.buildFromFields(fields);
    }

    public static Map<String, String> toMap(Bicycle bike) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put(ID, String.valueOf(bike.getId()));
        fields.put(TYPE, bike.getType());
        fields.put(MODEL, bike.getModel());
        fields.put(WHEEL_DIAMETER, String.valueOf(bike.getWheelDiameter()));
        fields.put(GEARS, String.valueOf(bike.getGears()));
        fields.put(WEIGHT, String.valueOf(bike.getWeight()));
        fields.put(RELEASE_DATE, Validator.formatIsoDate(bike.getReleaseDate()));
        fields.put(PRICE, String.valueOf(bike.getPrice()));
        return fields;
    }
}