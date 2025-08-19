package domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * A class representing an Order.
 * @author Leon Collins Lewsley
 */

 public class Order implements Serializable {

    private final Integer id;
    private Integer customerId;
    private String date;    // Renamed from dateTime


    public Order(Integer id, Integer customerId) {
        this.id = id;
        this.customerId = customerId;
        this.date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public Order(Integer id, Integer customerId, String dateTime) {
        this.id = id;
        this.customerId = customerId;
        this.date = dateTime;
    }

    public Order(String[] attributes) {
        this.id = Integer.parseInt(attributes[0]);
        this.customerId = Integer.parseInt(attributes[1]);
        this.date = attributes[2];
    }

    /**
     * Getter method for id
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Getter method for customerId
     * @return customerId
     */
    public Integer getCustomerId() {
        return customerId;
    }

    /**
     * Setter method for customerId
     * @param customerId The new customerId
     */
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    /**
     * Getter method for date
     * @return date
     */
    public String getDateTime() {
        return date;
    }

    @Override
    public String toString() {
        return "Order Id " + id.toString();
    }
 }