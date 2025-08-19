package util;

import domain.Customer;

/**
 * Implementation of the CustomerBuilder interface.
 */
public class CustomerBuilderImpl implements CustomerBuilder {
    private Customer customer;
    private static CustomerBuilderImpl builder = new CustomerBuilderImpl();

    private CustomerBuilderImpl() {
        reset();
    }

    /**
     * Returns the instance of CustomerBuilderImpl
     * @return CustomerBuilderImpl
     */
    /*
     * The singleton pattern is used here as we only need one instance of a builder. Other instances of 
     * builders would do the same job and are unnecessary.
     */
    public static CustomerBuilderImpl getInstance() {
        return builder;
    }

    @Override
    public void reset() {
        customer = new Customer();
    }

    @Override
    public void setId(int id) {
        customer.setId(id);
    }

    @Override
    public void setFName(String fName) {
        customer.setFName(fName);
    }

    @Override
    public void setLName(String lName) {
        customer.setLName(lName);
    }

    @Override
    public void setEmail(String email) {
        customer.setEmail(email);
    }

    @Override
    public void setTel(String tel) {
        customer.setTel(tel);
    }

    @Override
    public void setAddress(String address) {
        customer.setAddress(address);
    }

    public Customer getCustomer() {
        Customer c = this.customer;
        reset();
        return c;
    }
}
