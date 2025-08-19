package domain;

import java.math.BigDecimal;

import javafx.beans.property.SimpleIntegerProperty;

/**
 * Class which is used to represent an OrderProduct in a TableView, including the fields of the Product corresponding to the productId of the OrderProduct.
 * Can be upcasted back into an ordinary OrderProduct for saving into the database.
 * @author Leon Collins Lewsley
 */
public class OrderProductTableRow extends OrderProduct {

    private final String name;
    private final String originCountry;
    private final String type;
    private final BigDecimal price;
    private transient SimpleIntegerProperty quantityProp;

    public OrderProductTableRow(OrderProduct op, Product p) {
        super(op);
        this.name = p.getName();
        this.originCountry = p.getOriginCountry();
        this.type = p.getType();
        this.price = p.getPrice();
        this.quantityProp = new SimpleIntegerProperty();
        this.quantityProp.set(super.getQuantity().intValue());
    }

    public String getName() {
        return name;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public SimpleIntegerProperty quantityProperty() {
        return quantityProp;
    }

    @Override
    public Integer getQuantity() {
        // When loading from file quantityProp will be null, we want the saved value
        return (quantityProp != null) ? quantityProp.get() : super.getQuantity();
    }

    @Override
    public void setQuantity(Integer quantity) {
        super.setQuantity(quantity);
        quantityProp.set(quantity);
    }

    @Override
    public void incrementQuantity() {
        super.incrementQuantity();
        quantityProp.set(quantityProp.get() + 1);
    }
}
