package com.example.flightbooking.service;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.amadeus.resources.FlightOfferSearch;
import com.example.flightbooking.Flight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Profile("prod")
public class AmadeusFlightService implements FlightService {

    @Autowired
    private Amadeus amadeus;

    @Override
    public List<Flight> searchFlights(String origin, String destination) {
        List<Flight> flights = new ArrayList<>();
        try {
            // Defaulting to a future date for search if not provided,
            // but for this simple interface we'll use a hardcoded date or logic to handle
            // it.
            // In a real app, date should be passed. For now, we'll search for flights 3
            // days from now.
            String searchDate = LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            FlightOfferSearch[] flightOffers = amadeus.shopping.flightOffersSearch.get(
                    Params.with("originLocationCode", origin.toUpperCase())
                            .and("destinationLocationCode", destination.toUpperCase())
                            .and("departureDate", searchDate)
                            .and("adults", 1)
                            .and("max", 5));

            for (FlightOfferSearch offer : flightOffers) {
                Flight flight = mapToFlight(offer);
                flights.add(flight);
            }

        } catch (ResponseException e) {
            e.printStackTrace();
            // In case of error, return empty list or throw custom exception
        }
        return flights;
    }

    @Override
    public void seedData() {
        // No need to seed data for real API
    }

    private Flight mapToFlight(FlightOfferSearch offer) {
        Flight flight = new Flight();
        // Mapping logic - simplifying for the demo
        // Amadeus response is complex (itineraries, segments). We take the first
        // segment of the first itinerary.
        FlightOfferSearch.Itinerary itinerary = offer.getItineraries()[0];
        FlightOfferSearch.SearchSegment segment = itinerary.getSegments()[0];

        flight.setOrigin(segment.getDeparture().getIataCode());
        flight.setDestination(segment.getArrival().getIataCode());

        // Parse dates
        flight.setDepartureTime(
                LocalDateTime.parse(segment.getDeparture().getAt(), DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        flight.setArrivalTime(LocalDateTime.parse(segment.getArrival().getAt(), DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Price
        flight.setPrice(Double.valueOf(offer.getPrice().getTotal()));

        return flight;
    }
}
