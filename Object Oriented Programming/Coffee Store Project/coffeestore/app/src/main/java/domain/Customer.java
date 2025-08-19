package domain;

import java.io.Serializable;

/**
 * A class representing a Customer.
 * @author Leon Collins Lewsley
 */

public class Customer implements Serializable {

    private Integer id;
    private String fName;
    private String lName;
    private String email;
    private String tel;
    private String address;

    public Customer(Integer id, String fName, String lName, String email, String tel, String address) {
        this.id = id;
        this.fName = fName;
        this.lName = lName;
        this.email = email;
        this.tel = tel;
        this.address = address;
    }

    public Customer(String[] attributes) {
        id = Integer.parseInt(attributes[0]);
        fName = attributes[1];
        lName = attributes[2];
        email = attributes[3];
        tel = attributes[4];
        address = attributes[5];
    }

    public Customer() {
        // No fields are initialised
    }

    /**
     * Setter method for id
     * @param id The new id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Getter method for id
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * Getter method for fName
     * @return fName
     */
    public String getFName() {
        return fName;
    }

    /**
     * Setter method for fName
     * @param fName The new fName
     */
    public void setFName(String fName) {
        this.fName = fName;
    }

    /**
     * Getter method for lName
     * @return lName
     */
    public String getLName() {
        return lName;
    }

    /**
     * Setter method for lName
     * @param lName The new lName
     */
    public void setLName(String lName) {
        this.lName = lName;
    }

    /**
     * Getter method for email
     * @return email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Setter method for email
     * @param email The new email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Getter method for tel
     * @return tel
     */
    public String getTel() {
        return tel;
    }

    /**
     * Setter method for tel
     * @param tel The new tel
     */
    public void setTel(String tel) {
        this.tel = tel;
    }

    /**
     * Getter method for address
     * @return address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Setter method for address
     * @param address The new address
     */
    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return fName + " " + lName;
    }
}
