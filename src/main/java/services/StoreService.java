package services;

import base.ApiResponse;
import base.BaseService;
import models.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StoreService extends BaseService {

    private static final Logger log = LoggerFactory.getLogger(StoreService.class);
    private static final String STORE_ENDPOINT = "/store";

    public static ApiResponse placeOrder(Order order) {
        log.info("Placing order: {}", order);
        return execute(() -> getRequestSpec().body(order).post(STORE_ENDPOINT + "/order"));
    }

    public static ApiResponse getOrderById(long orderId) {
        log.info("Getting order by ID: {}", orderId);
        return execute(() -> getRequestSpec().pathParam("orderId", orderId).get(STORE_ENDPOINT + "/order/{orderId}"));
    }

    public static ApiResponse getInventory() {
        log.info("Getting store inventory");
        return execute(() -> getRequestSpec().get(STORE_ENDPOINT + "/inventory"));
    }

    public static ApiResponse deleteOrder(long orderId) {
        log.info("Deleting order with ID: {}", orderId);
        return execute(() -> getRequestSpec().pathParam("orderId", orderId).delete(STORE_ENDPOINT + "/order/{orderId}"));
    }
}
