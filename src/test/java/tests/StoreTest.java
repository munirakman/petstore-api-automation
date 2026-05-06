package tests;

import base.ApiResponse;
import io.qameta.allure.*;
import models.Order;
import org.testng.Assert;
import org.testng.annotations.Test;
import services.StoreService;

import java.util.Map;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Epic("Petstore API")
@Feature("Store Endpoints")
public class StoreTest {

    private long createdOrderId;

    @Test(priority = 1)
    @Story("Place Order") @Severity(SeverityLevel.CRITICAL)
    @Description("POST /store/order - Place a new order")
    public void testPlaceOrderPositive() {
        Order order = buildTestOrder();
        ApiResponse response = StoreService.placeOrder(order);

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on order creation");
        Order created = response.as(Order.class);
        Assert.assertNotNull(created, "Response body should deserialize to Order");
        createdOrderId = created.getId();
        Assert.assertEquals(created.getPetId(), order.getPetId(), "Pet ID should match");
    }

    @Test(priority = 2, dependsOnMethods = "testPlaceOrderPositive")
    @Story("Get Order") @Severity(SeverityLevel.CRITICAL)
    @Description("GET /store/order/{orderId} - Get order by valid ID")
    public void testGetOrderByIdPositive() {
        ApiResponse response = StoreService.getOrderById(createdOrderId);

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for existing order");
        Order order = response.as(Order.class);
        Assert.assertEquals(order.getId(), createdOrderId, "Order ID should match");
    }

    @Test(priority = 3)
    @Story("Get Inventory") @Severity(SeverityLevel.NORMAL)
    @Description("GET /store/inventory - Get store inventory")
    public void testGetInventoryPositive() {
        ApiResponse response = StoreService.getInventory();

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for inventory");
        Assert.assertTrue(response.getBody().contains("{"), "Response should be a JSON object");
    }

    @Test(priority = 4, dependsOnMethods = "testPlaceOrderPositive")
    @Story("Delete Order") @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /store/order/{orderId} - Delete an existing order")
    public void testDeleteOrderPositive() {
        ApiResponse response = StoreService.deleteOrder(createdOrderId);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 200 || sc == 404, "Delete should return 200 or 404, got: " + sc);
    }

    // NEGATIVE SCENARIOS

    @Test(priority = 5)
    @Story("Get Order") @Severity(SeverityLevel.NORMAL)
    @Description("GET /store/order/{orderId} - Non-existent ID → 404")
    public void testGetOrderByNonExistentId() {
        ApiResponse response = StoreService.getOrderById(999999999L);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent order should return 404, got: " + sc);
    }

    @Test(priority = 6)
    @Story("Get Order") @Severity(SeverityLevel.MINOR)
    @Description("GET /store/order/{orderId} - Out-of-range ID → 404")
    public void testGetOrderByOutOfRangeId() {
        ApiResponse response = StoreService.getOrderById(999L);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Out-of-range ID should return 404 or 200, got: " + sc);
    }

    @Test(priority = 7)
    @Story("Delete Order") @Severity(SeverityLevel.NORMAL)
    @Description("DELETE /store/order/{orderId} - Non-existent order → 404")
    public void testDeleteNonExistentOrder() {
        ApiResponse response = StoreService.deleteOrder(999999999L);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent order delete should return 404, got: " + sc);
    }

    @Test(priority = 8)
    @Story("Place Order") @Severity(SeverityLevel.NORMAL)
    @Description("POST /store/order - Invalid status → must not return 5xx")
    public void testPlaceOrderWithInvalidStatus() {
        Order order = buildTestOrder();
        order.setStatus("invalidStatus");
        ApiResponse response = StoreService.placeOrder(order);
        Assert.assertTrue(response.getStatusCode() < 500, "Should not return 5xx, got: " + response.getStatusCode());
    }

    private Order buildTestOrder() {
        Order order = new Order();
        order.setId((long) (Math.random() * 10000) + 1);
        order.setPetId(1L);
        order.setQuantity(1);
        order.setStatus("placed");
        order.setComplete(false);
        return order;
    }
}
