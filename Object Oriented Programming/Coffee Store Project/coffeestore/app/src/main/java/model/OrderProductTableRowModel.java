package model;

import java.util.ArrayList;
import java.util.List;

import domain.Order;
import domain.OrderProduct;
import domain.OrderProductTableRow;
import domain.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrderProductTableRowModel {
    private ObservableList<OrderProductTableRow> orderProductTableRowList;

    public OrderProductTableRowModel(ObservableList<OrderProduct> orderProductList, ObservableList<Product> productList) {
        this.orderProductTableRowList = FXCollections.observableArrayList();
        for (OrderProduct op : orderProductList) {
            for (Product p : productList) {
                if (op.getProductId().equals(p.getId())) {
                    OrderProductTableRow optr = new OrderProductTableRow(op, p);
                    optr.incrementQuantity();
                    orderProductTableRowList.add(optr);
                }
            }
        }
    }

    /**
     * Adds a OrderProduct to the Table Row List.
     * @param o The Order of the Row to be added to the list
     * @param p The Product of the Row to be added to the list
     */
    public void addOrderProductToTable(Order o, Product p) {
        for (OrderProductTableRow optr : orderProductTableRowList) {
            // If this OrderProduct is already in the Table increment its quantity
            if (optr.getId().equals(o.getId()) && optr.getProductId().equals(p.getId())) {
                optr.incrementQuantity();
                return;
            }
        }
        // Otherwise add it to the table
        orderProductTableRowList.add(new OrderProductTableRow(new OrderProduct(o.getId(), p.getId()), p));
    }

    /**
     * Adds a OrderProduct to the Table Row List.
     * @param op The OrderProduct of the Row to be added to the list
     * @param p The Product of the Row to be added to the list
     */
    public void addOrderProductToTable(OrderProduct op, Product p) {
        orderProductTableRowList.add(new OrderProductTableRow(op, p));
    }

    /**
     * Removes a Product from the orderProductTableRowList
     * @param index The index of the OrderProductTableRow to be removed in the list
     */
    public void removeOrderProductFromTable(int index) {
        orderProductTableRowList.remove(index);
    }

    /**
     * Removes a Product from the orderProductTableRowList
     * @param optr The OrderProductTableRow to be removed in the list
     */
    public void removeOrderProductFromTable(OrderProductTableRow optr) {
        orderProductTableRowList.remove(optr);
    }

    /**
     * Getter method for the orderProductTableRowList.
     * @return orderProductTableRowList
     */
    public ObservableList<OrderProductTableRow> getOrderProductTableRowList() {
        return this.orderProductTableRowList;
    }

    /**
     * Setter method for the orderProductTableRowList.
     * @param orderProductTableRowList The new orderProductTableRowList.
     */
    public void setOrderProductTableRowList(ObservableList<OrderProductTableRow> orderProductTableRowList) {
        this.orderProductTableRowList = orderProductTableRowList;
    }

    /**
     * Get the OrderProductTableRow with the corresponding index
     * @param index The index of the OrderProductTableRow
     * @return The OrderProductTableRow with the corresponding index
     */
    public OrderProductTableRow getOrderProductFromTable(int index) {
        return orderProductTableRowList.get(index);
    }

    /**
     * Clear the OrderProductTableRowList
     */
    public void clearOrderProductTableRowList() {
        orderProductTableRowList.clear();
    }

    public List<OrderProduct> convertTableRowListToOrderProductList() {
        List<OrderProduct> orderProductList = new ArrayList<OrderProduct>();

        for (OrderProductTableRow optr : orderProductTableRowList) {
            orderProductList.add((OrderProduct) optr);
        }

        return orderProductList;
    }

    /**
     * Returns If the Table is empty
     * @return If the Table is empty
     */
    public boolean isTableEmpty() {
        return orderProductTableRowList.isEmpty();
    }
}
