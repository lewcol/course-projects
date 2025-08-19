package domain;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * A class representing a Product.
 * @author Leon Collins Lewsley
 */

public class Product implements Serializable {

    private final Integer id;
    private String name;
    private String originCountry;
    private String type;
    private BigDecimal price;
    private Integer stock;
    private Integer soldPastMonth;

    public Product(Integer id, String name, String originCountry, String type, BigDecimal price, Integer stock) {
        this.id = id;
        this.name = name;
        this.originCountry = originCountry;
        this.type = type;
        this.price = price;
        this.stock = stock;
    }

    public Product(Integer id, String name, String originCountry, String type, BigDecimal price, Integer stock, Integer soldPastMonth) {
        this.id = id;
        this.name = name;
        this.originCountry = originCountry;
        this.type = type;
        this.price = price;
        this.stock = stock;
        this.soldPastMonth = soldPastMonth;
    }

    public Product(String[] attributes) {
        this.id = Integer.parseInt(attributes[0]);
        this.name = attributes[1];
        this.originCountry = attributes[2];
        this.type = attributes[3];
        this.price = new BigDecimal(attributes[4]);
        this.stock = Integer.parseInt(attributes[5]);
    }

    /**
     * Getter method for id
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Getter method for name
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Setter method for name
     * @param name The new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Getter method for originCountry
     * @return originCountry
     */
    public String getOriginCountry() {
        return originCountry;
    }

    /**
     * Setter method for originCountry
     * @param originCountry The new originCountry
     */
    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    /**
     * Getter method for type
     * @return type
     */
    public String getType() {
        return type;
    }

    /**
     * Setter method for type
     * @param type The new type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Getter method for price
     * @return price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Setter method for price
     * @param price The new price
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Getter method for stock
     * @return stock
     */
    public Integer getStock() {
        return stock;
    }

    /**
     * Setter method for stock
     * @param stock The new stock
     */
    public void setStock(Integer stock) {
        this.stock = stock;
    }

    /**
     * Decrements stock by 1
     */
    public void decrementStock() {
        stock--;
    }

    /**
     * Increments stock by 1
     */
    public void incrementStock() {
        stock++;
    }

    /**
     * Adds an amount to the stock
     * @param extraStock The amount to add to stock
     */
    public void addToStock(Integer extraStock) {
        stock += extraStock;
    }

    @Override
    public String toString() {
        return name;
    }

    /**
     * Setter method for soldPastMonth
     * @param soldPastMonth The new soldPastMonth
     */
    public void setSoldPastMonth(Integer soldPastMonth) {
        this.soldPastMonth = soldPastMonth;
    }

    /**
     * Getter method for soldPastMonth
     * @return soldPastMonth
     */
    public Integer getSoldPastMonth() {
        return soldPastMonth;
    }

    /**
     * Increments soldPastMonth by 1
     */
    public void incrementSoldPastMonth() {
        soldPastMonth++;
    }

    /**
     * Decrements soldPastMonth by 1
     */
    public void decrementSoldPastMonth() {
        soldPastMonth--;
    }
}
