package com.seatsync.payment.controller;

import com.seatsync.payment.dto.PaymentRequest;
import com.seatsync.payment.dto.PaymentResponse;
import com.seatsync.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(
            @RequestBody PaymentRequest request,
            Authentication authentication) {

        PaymentResponse response = paymentService.initiatePayment(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}