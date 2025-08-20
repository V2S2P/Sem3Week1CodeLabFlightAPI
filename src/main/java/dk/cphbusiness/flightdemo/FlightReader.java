package dk.cphbusiness.flightdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.flightdemo.dtos.AirlineDTO;
import dk.cphbusiness.flightdemo.dtos.FlightDTO;
import dk.cphbusiness.flightdemo.dtos.FlightInfoDTO;
import dk.cphbusiness.utils.Utils;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Purpose:
 *
 * @author: Thomas Hartmann
 */
public class FlightReader {

    public static void main(String[] args) {
        try {
            List<FlightDTO> flightList = getFlightsFromFile("flights.json");
            List<FlightInfoDTO> flightInfoDTOList = getFlightInfoDetails(flightList);
            //flightInfoDTOList.forEach(System.out::println);

            List<FlightDTO> sortedByArrival = sortedByArrivalTime(flightList);
            //System.out.println(sortedByArrival);

            Map<String,Duration> totalFlightTimePerAirline = totalFlightTimePerAirline(flightList);
            //System.out.println("Total Flight Time Per Airline: " + totalFlightTimePerAirline);

            List<FlightInfoDTO> sortedByDuration = sortedByDuration(flightInfoDTOList);
            System.out.println("Sorted By Duration: " + sortedByDuration);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<FlightDTO> getFlightsFromFile(String filename) throws IOException {

        ObjectMapper objectMapper = Utils.getObjectMapper();

        // Deserialize JSON from a file into FlightDTO[]
        FlightDTO[] flightsArray = objectMapper.readValue(Paths.get("flights.json").toFile(), FlightDTO[].class);

        // Convert to a list
        List<FlightDTO> flightsList = List.of(flightsArray);
        return flightsList;
    }

    public static List<FlightInfoDTO> getFlightInfoDetails(List<FlightDTO> flightList) {
        List<FlightInfoDTO> flightInfoList = flightList.stream()
           .map(flight -> {
                LocalDateTime departure = flight.getDeparture().getScheduled();
                LocalDateTime arrival = flight.getArrival().getScheduled();
                Duration duration = Duration.between(departure, arrival);
                FlightInfoDTO flightInfo =
                        FlightInfoDTO.builder()
                            .name(flight.getFlight().getNumber())
                            .iata(flight.getFlight().getIata())
                            .airline(flight.getAirline().getName())
                            .duration(duration)
                            .departure(departure)
                            .arrival(arrival)
                            .origin(flight.getDeparture().getAirport())
                            .destination(flight.getArrival().getAirport())
                            .build();

                return flightInfo;
            })
        .toList();
        return flightInfoList;
    }
    public static List<FlightDTO> sortedByArrivalTime(List<FlightDTO> flightList) {
       return flightList.stream()
                .filter(flight -> flight.getDeparture() != null && flight.getArrival() != null)
                .sorted(Comparator.comparing(flight -> flight.getArrival().getScheduled()))
                .toList();
    }
    public static Map<String,Duration> totalFlightTimePerAirline(List<FlightDTO> flightList) {
       return flightList.stream()
                .filter(flight -> flight.getDeparture() != null && flight.getArrival() != null)
                .filter(flight -> flight.getAirline().getName() != null)
                .collect(Collectors.groupingBy(
                        flight -> flight.getAirline().getName(),
                        Collectors.reducing(
                                Duration.ZERO,
                                flight -> {
                                    LocalDateTime departure = flight.getDeparture().getScheduled();
                                    LocalDateTime arrival = flight.getArrival().getScheduled();
                                    return Duration.between(departure, arrival);
                                },
                                (d,a) -> d.plus(a)
                        )
                ));
    }
    public static List<FlightInfoDTO> sortedByDuration(List<FlightInfoDTO> flightList) {
        return flightList.stream()
                .filter(flight -> flight.getDuration() != null)
                .sorted(Comparator.comparing(FlightInfoDTO::getDuration).reversed())
                .toList();
    }
}
