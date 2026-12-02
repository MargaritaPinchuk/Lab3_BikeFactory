package bikefactory.builder;

import bikefactory.model.Bicycle;

import java.util.Date;

/**
 * Конкретный билдер: реализует все шаги, объявленные в BicycleBuilderSteps,
 * накапливая значения полей, и собирает итоговый объект Bicycle в build().
 */
public class ConcreteBicycleBuilder implements BicycleBuilderSteps {
    private int id;
    private String type;
    private String model;
    private int wheelDiameter;
    private int gears;
    private double weight;
    private Date releaseDate;
    private double price;

    @Override
    public BicycleBuilderSteps setId(int id) {
        this.id = id;
        return this;
    }

    @Override
    public BicycleBuilderSteps setType(String type) {
        this.type = type;
        return this;
    }

    @Override
    public BicycleBuilderSteps setModel(String model) {
        this.model = model;
        return this;
    }

    @Override
    public BicycleBuilderSteps setWheelDiameter(int wheelDiameter) {
        this.wheelDiameter = wheelDiameter;
        return this;
    }

    @Override
    public BicycleBuilderSteps setGears(int gears) {
        this.gears = gears;
        return this;
    }

    @Override
    public BicycleBuilderSteps setWeight(double weight) {
        this.weight = weight;
        return this;
    }

    @Override
    public BicycleBuilderSteps setReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
        return this;
    }

    @Override
    public BicycleBuilderSteps setPrice(double price) {
        this.price = price;
        return this;
    }

    @Override
    public Bicycle build() {
        return new Bicycle(id, type, model, wheelDiameter, gears, weight, releaseDate, price);
    }
}
