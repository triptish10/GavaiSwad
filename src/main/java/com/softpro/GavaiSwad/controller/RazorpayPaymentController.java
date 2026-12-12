package com.softpro.GavaiSwad.controller;

import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.softpro.GavaiSwad.model.entity.Order;
import com.softpro.GavaiSwad.service.OrderService;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class RazorpayPaymentController {
    private final OrderService orderService;

    @Value("${razorpay.key.id:}")
    private String keyId;

    @Value("${razorpay.key.secret:}")
    private String keySecret;

    public RazorpayPaymentController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestParam String deliveryAddress, HttpSession session) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return error(HttpStatus.UNAUTHORIZED, "Please log in before checkout.");
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank())
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Razorpay keys are not configured. Add the Test Mode environment variables and restart the app.");

        try {
            Order localOrder = orderService.createPendingOnlineOrder(customerId, deliveryAddress);
            long amountPaise = Math.round(localOrder.getTotalAmount() * 100.0);
            if (amountPaise <= 0) return error(HttpStatus.BAD_REQUEST, "Order amount must be greater than zero.");

            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            JSONObject request = new JSONObject();
            request.put("amount", amountPaise);
            request.put("currency", "INR");
            request.put("receipt", "gs-" + localOrder.getOrderId());
            com.razorpay.Order gatewayOrder = client.orders.create(request);
            String gatewayOrderId = gatewayOrder.get("id");
            orderService.attachRazorpayOrderId(localOrder.getOrderId(), gatewayOrderId);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("keyId", keyId); // Key ID is public; the Key Secret is never sent to the browser.
            response.put("razorpayOrderId", gatewayOrderId);
            response.put("amount", amountPaise);
            response.put("currency", "INR");
            response.put("orderId", localOrder.getOrderId());
            response.put("customerName", session.getAttribute("customerName"));
            response.put("customerEmail", session.getAttribute("customerEmail"));
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return error(HttpStatus.BAD_REQUEST, ex.getMessage());
        } catch (RazorpayException ex) {
            return error(HttpStatus.BAD_GATEWAY, "Razorpay could not create the payment order. Check your Test Mode keys and try again.");
        } catch (Exception ex) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Could not start payment. Please try again.");
        }
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<Map<String, Object>> verifyPayment(
            @RequestParam(name = "razorpay_payment_id") String paymentId,
            @RequestParam(name = "razorpay_order_id") String gatewayOrderId,
            @RequestParam(name = "razorpay_signature") String signature,
            HttpSession session) {
        Integer customerId = (Integer) session.getAttribute("customerId");
        if (customerId == null) return error(HttpStatus.UNAUTHORIZED, "Your session expired. Please log in again.");
        if (keySecret == null || keySecret.isBlank())
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Razorpay Secret is not configured on the server.");

        try {
            Order localOrder = orderService.getOnlineOrder(customerId, gatewayOrderId);
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", gatewayOrderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);
            if (!Utils.verifyPaymentSignature(options, keySecret))
                return error(HttpStatus.BAD_REQUEST, "Payment signature verification failed. Order was not confirmed.");

            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            Payment gatewayPayment = client.payments.fetch(paymentId);
            String providerOrderId = gatewayPayment.get("order_id");
            String paymentStatus = gatewayPayment.get("status");
            long expectedPaise = Math.round(localOrder.getTotalAmount() * 100.0);
            Object providerAmountObject = gatewayPayment.get("amount");
            long providerAmount = providerAmountObject instanceof Number
                    ? ((Number) providerAmountObject).longValue() : -1L;

            if (!gatewayOrderId.equals(providerOrderId) || providerAmount != expectedPaise)
                return error(HttpStatus.BAD_REQUEST, "Payment details do not match this order.");

            // Capture an authorised payment, then confirm the order only after Razorpay reports captured.
            if ("authorized".equalsIgnoreCase(paymentStatus)) {
                JSONObject captureRequest = new JSONObject();
                captureRequest.put("amount", expectedPaise);
                captureRequest.put("currency", "INR");
                gatewayPayment = client.payments.capture(paymentId, captureRequest);
                paymentStatus = gatewayPayment.get("status");
            }
            if (!"captured".equalsIgnoreCase(paymentStatus))
                return error(HttpStatus.CONFLICT, "Payment is not captured yet. Order remains pending; check Razorpay Transactions before retrying.");

            Order paidOrder = orderService.completeOnlinePayment(customerId, gatewayOrderId, paymentId);
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("orderId", paidOrder.getOrderId());
            response.put("message", "Payment verified and order confirmed.");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return error(HttpStatus.BAD_REQUEST, ex.getMessage());
        } catch (RazorpayException ex) {
            return error(HttpStatus.BAD_GATEWAY, "Could not verify the payment with Razorpay. Check the Razorpay dashboard before retrying.");
        } catch (Exception ex) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Payment verification could not be completed. Do not retry payment until you check the Razorpay transaction status.");
        }
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("message", message == null ? "Payment request failed." : message);
        return ResponseEntity.status(status).body(body);
    }
}
