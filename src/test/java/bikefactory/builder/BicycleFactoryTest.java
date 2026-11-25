package bikefactory.builder;

import bikefactory.model.Bicycle;
import bikefactory.util.Validator;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class BicycleFactoryTest {

    private Map<String, String> validFields() {
        Map<String, String> fields = new HashMap<>();
        fields.put(BicycleFactory.ID, "1");
        fields.put(BicycleFactory.TYPE, "горный");
        fields.put(BicycleFactory.MODEL, "Stels Navigator");
        fields.put(BicycleFactory.WHEEL_DIAMETER, "26");
        fields.put(BicycleFactory.GEARS, "21");
        fields.put(BicycleFactory.WEIGHT, "13.5");
        fields.put(BicycleFactory.RELEASE_DATE, "2022-03-01");
        fields.put(BicycleFactory.PRICE, "15990");
        return fields;
    }

    @Test
    public void buildFromFields_validFields_producesCorrectBicycle() {
        Bicycle bike = new BicycleFactory().buildFromFields(validFields());
        assertEquals(1, bike.getId());
        assertEquals("Stels Navigator", bike.getModel());
        assertEquals("2022-03-01", Validator.formatIsoDate(bike.getReleaseDate()));
        assertEquals(15990.0, bike.getPrice(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildFromFields_missingField_throws() {
        Map<String, String> fields = validFields();
        fields.remove(BicycleFactory.MODEL);
        new BicycleFactory().buildFromFields(fields);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildFromFields_outOfRangeValue_throws() {
        Map<String, String> fields = validFields();
        fields.put(BicycleFactory.WHEEL_DIAMETER, "999");
        new BicycleFactory().buildFromFields(fields);
    }
}
