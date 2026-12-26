package com.seatsync.payment.repository;

import com.seatsync.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    List<Payment> findByStatus(
            com.seatsync.payment.entity.PaymentStatus status
    );
}