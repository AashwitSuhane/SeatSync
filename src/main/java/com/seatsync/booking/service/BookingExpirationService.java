package com.seatsync.booking.service;

import com.seatsync.booking.entity.Booking;
import com.seatsync.booking.entity.BookingStatus;
import com.seatsync.booking.repository.BookingRepository;
import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import com.seatsync.seat.repository.SeatRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingExpirationService {

    private static final int PAYMENT_WINDOW_MINUTES = 10;

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public BookingExpirationService(
            BookingRepository bookingRepository,
            SeatRepository seatRepository) {

        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 1000)
    @Transactional
    public void expirePendingBookings() {

        LocalDateTime cutoff = LocalDateTime.now()
                .minusMinutes(PAYMENT_WINDOW_MINUTES);

        List<Booking> expiredBookings =
                bookingRepository.findByStatusAndBookingTimeBefore(
                        BookingStatus.PENDING,
                        cutoff
                );

        for (Booking candidate : expiredBookings) {

            Booking booking = bookingRepository.findByIdForUpdate(
                            candidate.getId())
                    .orElse(null);

            if (booking == null ||
                    booking.getStatus() != BookingStatus.PENDING ||
                    !booking.getBookingTime().isBefore(cutoff)) {

                continue;
            }

            Seat seat = seatRepository.findByIdForUpdate(
                            booking.getSeat().getId())
                    .orElse(null);

            if (seat == null) {
                continue;
            }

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
    }
}