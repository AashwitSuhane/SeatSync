package com.seatsync.booking.service;

import com.seatsync.booking.dto.BookingRequest;
import com.seatsync.booking.dto.BookingResponse;
import com.seatsync.booking.entity.Booking;
import com.seatsync.booking.entity.BookingStatus;
import com.seatsync.booking.repository.BookingRepository;
import com.seatsync.bus.entity.Bus;
import com.seatsync.bus.repository.BusRepository;
import com.seatsync.seat.entity.Seat;
import com.seatsync.seat.entity.SeatStatus;
import com.seatsync.seat.repository.SeatRepository;
import com.seatsync.user.entity.User;
import com.seatsync.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final BusRepository busRepository;
    private final SeatRepository seatRepository;

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            BusRepository busRepository,
            SeatRepository seatRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.busRepository = busRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public BookingResponse createBooking(
            BookingRequest request,
            String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Bus bus = busRepository.findById(request.getBusId())
                .orElseThrow(() ->
                        new RuntimeException("Bus not found"));

        Seat seat = seatRepository.findByIdForUpdate(request.getSeatId())
                .orElseThrow(() ->
                        new RuntimeException("Seat not found"));

        if (!seat.getBus().getId().equals(bus.getId())) {
            throw new RuntimeException(
                    "Seat does not belong to this bus");
        }

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Seat is not available");
        }

        seat.setStatus(SeatStatus.BOOKED);
        seatRepository.save(seat);

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setBus(bus);
        booking.setSeat(seat);
        booking.setFare(bus.getFare());
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        return convertToResponse(savedBooking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(
            Long bookingId,
            String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Booking not found");
        }

        return convertToResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return bookingRepository.findByUserId(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancelBooking(
            Long bookingId,
            String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You cannot cancel another user's booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException(
                    "Booking is already cancelled");
        }

        Seat seat = seatRepository.findByIdForUpdate(
                        booking.getSeat().getId())
                .orElseThrow(() ->
                        new RuntimeException("Seat not found"));

        booking.setStatus(BookingStatus.CANCELLED);
        Booking cancelledBooking =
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

        return convertToResponse(cancelledBooking);
    }

    private BookingResponse convertToResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setId(booking.getId());
        response.setUserId(booking.getUser().getId());
        response.setBusId(booking.getBus().getId());
        response.setSeatId(booking.getSeat().getId());
        response.setFare(booking.getFare());
        response.setBookingTime(booking.getBookingTime());
        response.setStatus(booking.getStatus());

        return response;
    }
}