package coffeetest;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import controller.ProductListController;
import java.util.ArrayList;
import java.util.List;

class ProductControllerFieldsTest {

    @Test
    void test(){
        List<String> testList = new ArrayList<>();
        testList.add("Prod~uct");
        testList.add("Prod~u~ct");
        testList.add("Product");
        testList.add("~Prod~uct~");
        ProductListController.validateFields(testList);
        assertEquals("Product", testList.get(0), testList.get(0));
        assertEquals("0.00", testList.get(3));
    }
}
