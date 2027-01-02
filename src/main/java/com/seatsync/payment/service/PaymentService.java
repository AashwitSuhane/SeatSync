package com.seatsync.payment.service;

import com.seatsync.booking.entity.Booking;
import com.seatsync.booking.entity.BookingStatus;
import com.seatsync.booking.exception.BookingExpiredException;
import com.seatsync.booking.repository.BookingRepository;
import com.seatsync.payment.dto.PaymentRequest;
import com.seatsync.payment.dto.PaymentResponse;
import com.seatsync.payment.entity.Payment;
import com.seatsync.payment.entity.PaymentStatus;
import com.seatsync.payment.repository.PaymentRepository;
import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import com.seatsync.seat.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private static final int PAYMENT_WINDOW_MINUTES = 10;

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            SeatRepository seatRepository) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional(noRollbackFor = BookingExpiredException.class)
    public PaymentResponse initiatePayment(
            PaymentRequest request,
            String userEmail) {

        Booking booking = bookingRepository.findByIdForUpdate(
                        request.getBookingId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException(
                    "You cannot pay for another user's booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Booking is not pending payment");
        }

        LocalDateTime expiryTime =
                booking.getBookingTime().plusMinutes(
                        PAYMENT_WINDOW_MINUTES);

        if (LocalDateTime.now().isAfter(expiryTime)) {

            releaseExpiredBooking(booking);

            throw new BookingExpiredException(
                    "Booking has expired. Please select the seat again.");
        }

        if (paymentRepository.findByBookingId(
                booking.getId()).isPresent()) {

            throw new RuntimeException(
                    "Payment already exists for this booking");
        }

        if (request.getPaymentMethod() == null ||
                request.getPaymentMethod().isBlank()) {

            throw new RuntimeException(
                    "Payment method is required");
        }

        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(booking.getFare());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);

        boolean paymentSuccessful =
                !request.getPaymentMethod().equalsIgnoreCase("FAIL");

        if (paymentSuccessful) {

            payment.setStatus(PaymentStatus.SUCCESS);
            booking.setStatus(BookingStatus.CONFIRMED);

        } else {

            payment.setStatus(PaymentStatus.FAILED);
            booking.setStatus(BookingStatus.CANCELLED);

            Seat seat = seatRepository.findByIdForUpdate(
                            booking.getSeat().getId())
                    .orElseThrow(() ->
                            new RuntimeException("Seat not found"));

            bookingRepository.saveAndFlush(booking);

            boolean anotherActiveBooking =
                    bookingRepository.existsActiveBookingForSeat(
                            seat.getId(),
                            ACTIVE_STATUSES
                    );

            if (!anotherActiveBooking) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seatRepository.save(seat);
            }
        }

        bookingRepository.save(booking);

        Payment savedPayment = paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }

    private void releaseExpiredBooking(Booking booking) {

        Seat seat = seatRepository.findByIdForUpdate(
                        booking.getSeat().getId())
                .orElseThrow(() ->
                        new RuntimeException("Seat not found"));

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.saveAndFlush(booking);

        boolean anotherActiveBooking =
                bookingRepository.existsActiveBookingForSeat(
                        seat.getId(),
                        ACTIVE_STATUSES
                );

        if (!anotherActiveBooking) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }

    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setId(payment.getId());
        response.setBookingId(payment.getBooking().getId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setCreatedAt(payment.getCreatedAt());

        return response;
    }
}