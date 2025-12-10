package com.example.flightbooking.service;

import com.amadeus.Amadeus;
import com.amadeus.Params;
import com.amadeus.exceptions.ResponseException;
import com.amadeus.resources.FlightOfferSearch;
import com.example.flightbooking.Flight;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Profile("prod")
public class AmadeusService implements FlightService {

    @Value("${amadeus.api.key}")
    private String apiKey;

    @Value("${amadeus.api.secret}")
    private String apiSecret;

    private Amadeus amadeus;

    @PostConstruct
    public void init() {
        this.amadeus = Amadeus.builder(apiKey, apiSecret).build();
    }

    @Override
    public List<Flight> searchFlights(String origin, String destination) {
        List<Flight> flights = new ArrayList<>();
        try {
            FlightOfferSearch[] flightOffers = amadeus.shopping.flightOffersSearch.get(
                  Params.with("originLocationCode", origin)
                        .and("destinationLocationCode", destination)
                        .and("departureDate", java.time.LocalDate.now().plusDays(1).toString())
                        .and("adults", 1)
                        .and("max", 5));

            for (FlightOfferSearch offer : flightOffers) {
                Flight flight = new Flight();
                flight.setOrigin(origin);
                flight.setDestination(destination);
                flight.setPrice(Double.parseDouble(offer.getPrice().getTotal()));
                // Simplified time mapping
                flight.setDepartureTime(LocalDateTime.parse(offer.getItineraries()[0].getSegments()[0].getDeparture().getAt().substring(0, 19)));
                flight.setArrivalTime(LocalDateTime.parse(offer.getItineraries()[0].getSegments()[0].getArrival().getAt().substring(0, 19)));
                flights.add(flight);
            }
        } catch (ResponseException e) {
            e.printStackTrace();
        }
        return flights;
    }

    @Override
    public void seedData() {
        // Real data doesn't need seeding
    }
}
