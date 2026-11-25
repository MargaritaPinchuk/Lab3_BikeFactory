package bikefactory.builder;

import bikefactory.model.Bicycle;

import java.util.Date;

/**
 * Паттерн Builder: интерфейс объявляет абстрактно ВСЕ этапы, необходимые
 * для производства сложного объекта-продукта (Bicycle). Каждый шаг
 * возвращает this, чтобы шаги можно было вызывать цепочкой (fluent-стиль).
 * Конкретную реализацию шагов даёт ConcreteBicycleBuilder, а правильный
 * порядок их вызова знает "директор" - BicycleFactory.
 */
public interface BicycleBuilderSteps {
    BicycleBuilderSteps setId(int id);

    BicycleBuilderSteps setType(String type);

    BicycleBuilderSteps setModel(String model);

    BicycleBuilderSteps setWheelDiameter(int wheelDiameter);

    BicycleBuilderSteps setGears(int gears);

    BicycleBuilderSteps setWeight(double weight);

    BicycleBuilderSteps setReleaseDate(Date releaseDate);

    BicycleBuilderSteps setPrice(double price);

    Bicycle build();
}
