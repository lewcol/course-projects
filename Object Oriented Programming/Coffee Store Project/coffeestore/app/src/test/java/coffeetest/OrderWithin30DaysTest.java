package coffeetest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import controller.OrderMenuController;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


class OrderWithin30DaysTest{

    @Test
    void test(){
        String nowDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        assertTrue(OrderMenuController.isWithin30Days("2025-03-10"));
        assertTrue(OrderMenuController.isWithin30Days(nowDate));
        assertFalse(OrderMenuController.isWithin30Days("2024-03-10"));
    }
}
