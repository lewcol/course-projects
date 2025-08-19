package domain;

import java.io.Serializable;

/**
 * A class representing a Product in an Order.
 * @author Leon Collins Lewsley
 */

 public class OrderProduct implements Serializable {

    // id being the Order id
    private final Integer orderId;  // Renamed from id
    private Integer productId;
    private Integer quantity;
    
    public OrderProduct(OrderProduct op) {
        this.orderId = op.getId();
        this.productId = op.getProductId();
        this.quantity = op.getQuantity();
    }

    public OrderProduct(Integer id, Integer productId) {
        this.orderId = id;
        this.productId = productId;
        this.quantity = 1;
    }

    public OrderProduct(Integer id, Integer productId, Integer quantity) {
        this.orderId = id;
        this.productId = productId;
        this.quantity = quantity;
    }

    public OrderProduct(String[] attributes) {
        this.orderId = Integer.parseInt(attributes[0]);
        this.productId = Integer.parseInt(attributes[1]);
        this.quantity = Integer.parseInt(attributes[2]);
    }

    /**
     * Getter method for id
     * @return orderId
     */
    public Integer getId() {
        return orderId;
    }

    /**
     * Getter method for productId
     * @return productId
     */
    public Integer getProductId() {
        return productId;
    }

    /**
     * Setter method for productId
     * @param productId The new productId
     */
    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    /**
     * Getter method for quantity
     * @return quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Setter method for quantity
     * @param quantity The new quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Increments the quantity by 1.
     */
    public void incrementQuantity() {
        this.quantity = Integer.valueOf(quantity.intValue() + 1);
    }
 }