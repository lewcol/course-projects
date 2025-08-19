package util;

import domain.Customer;

/**
 * Interface for a Class which builds a Customer object.
 */
public interface CustomerBuilder {
    /**
     * Create a new Customer with empty fields.
     */
    public void reset();
    /**
     * Set the Customer's fName
     * @param id
     */
    public void setId(int id);
    /**
     * Set the Customer's fName
     * @param fName
     */
    public void setFName(String fName);
    /**
     * Set the Customer's lName
     * @param lName
     */
    public void setLName(String lName);
    /**
     * Set the Customer's email
     * @param email
     */
    public void setEmail(String email);
    /**
     * Set the Customer's tel
     * @param tel
     */
    public void setTel(String tel);
    /**
     * Set the Customer's address
     * @param address
     */
    public void setAddress(String address);
    /**
     * Get the built Customer
     * @return Customer
     */
    public Customer getCustomer();
}
