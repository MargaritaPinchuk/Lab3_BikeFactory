package bikefactory.gui;

import bikefactory.model.Bicycle;
import bikefactory.util.Validator;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class BicycleTableModelTest {

    private Bicycle sampleBike() {
        return new Bicycle(1, "Горный", "Stels Navigator", 26, 21, 13.5,
                Validator.parseIsoDate("2022-03-01", "дата выпуска"), 15990);
    }

    @Test
    public void emptyModel_hasZeroRows() {
        BicycleTableModel model = new BicycleTableModel();
        assertEquals(0, model.getRowCount());
        assertEquals(8, model.getColumnCount());
    }

    @Test
    public void setBikes_updatesRowCountAndValues() {
        BicycleTableModel model = new BicycleTableModel();
        model.setBikes(Collections.singletonList(sampleBike()));

        assertEquals(1, model.getRowCount());
        assertEquals(1, model.getValueAt(0, 0));
        assertEquals("Горный", model.getValueAt(0, 1));
        assertEquals("Stels Navigator", model.getValueAt(0, 2));
        assertEquals(26, model.getValueAt(0, 3));
        assertEquals(21, model.getValueAt(0, 4));
        assertEquals(13.5, model.getValueAt(0, 5));
        assertEquals("2022-03-01", model.getValueAt(0, 6));
        assertEquals(15990.0, model.getValueAt(0, 7));
    }

    @Test
    public void getBikeAt_returnsCorrectBikeAndNullOutOfRange() {
        BicycleTableModel model = new BicycleTableModel();
        Bicycle bike = sampleBike();
        model.setBikes(Arrays.asList(bike));

        assertEquals(bike, model.getBikeAt(0));
        assertEquals(null, model.getBikeAt(5));
        assertEquals(null, model.getBikeAt(-1));
    }

    @Test
    public void setBikes_replacesPreviousData() {
        BicycleTableModel model = new BicycleTableModel();
        model.setBikes(Collections.singletonList(sampleBike()));
        model.setBikes(Collections.emptyList());

        assertEquals(0, model.getRowCount());
    }
}
