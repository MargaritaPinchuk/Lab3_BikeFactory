package bikefactory.builder;

import bikefactory.model.Bicycle;
import bikefactory.util.Validator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class ConcreteBicycleBuilderTest {

    @Test
    public void chainedSteps_buildCorrectBicycle() {
        Date date = Validator.parseIsoDate("2022-03-01", "дата выпуска");

        Bicycle bike = new ConcreteBicycleBuilder()
                .setId(1)
                .setType("горный")
                .setModel("Stels Navigator")
                .setWheelDiameter(26)
                .setGears(21)
                .setWeight(13.5)
                .setReleaseDate(date)
                .setPrice(15990)
                .build();

        assertEquals(1, bike.getId());
        assertEquals("горный", bike.getType());
        assertEquals("Stels Navigator", bike.getModel());
        assertEquals(26, bike.getWheelDiameter());
        assertEquals(21, bike.getGears());
        assertEquals(13.5, bike.getWeight(), 0.0001);
        assertEquals(date, bike.getReleaseDate());
        assertEquals(15990.0, bike.getPrice(), 0.0001);
    }

    @Test
    public void eachStep_returnsSameBuilderInstance() {
        ConcreteBicycleBuilder builder = new ConcreteBicycleBuilder();
        BicycleBuilderSteps result = builder.setId(1);
        assertEquals(builder, result);
    }
}
