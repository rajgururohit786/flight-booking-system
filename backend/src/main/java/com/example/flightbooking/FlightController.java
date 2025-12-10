package com.example.flightbooking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.flightbooking.service.FlightService;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class FlightController {

    @Autowired
    private FlightService flightService;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping("/flights")
    public List<Flight> searchFlights(@RequestParam String origin, @RequestParam String destination) {
        return flightService.searchFlights(origin, destination);
    }

    @PostMapping("/bookings")
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        booking.setBookingTime(LocalDateTime.now());
        Booking saved = bookingRepository.save(booking);
        return ResponseEntity.ok(saved);
    }
    
    // Seed data endpoint for testing
    @PostMapping("/flights/seed")
    public ResponseEntity<String> seedData() {
        flightService.seedData();
        return ResponseEntity.ok("Data seeded");
    }
}
