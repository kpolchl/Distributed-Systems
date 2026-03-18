package webb.app.concertsearch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import webb.app.concertsearch.model.EventInfo;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class TicketmasterService implements ApiService {

    private final WebClient webClient;
    private final String apiKey;
    private final ObjectMapper mapper = new ObjectMapper();

    public TicketmasterService(@Value("${ticketmaster.api.key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://app.ticketmaster.com/discovery/v2")
                .build();
    }

    @Override
    public Mono<List<EventInfo>> getEventsInfo(String keyword, String city, String sort, String eventType, String date) {

        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder
                            .path("/events")
                            .queryParam("keyword", keyword)
                            .queryParam("locale", "*")
                            .queryParam("sort", "date,asc")
                            .queryParam("apikey", apiKey);
                    if (city != null && !city.isBlank()) {
                        uriBuilder.queryParam("city", city);
                    }
                    if (!Objects.equals(date, "any")) {
                        uriBuilder.queryParam("startEndDateTime", calculateRange(date));
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(String.class)
                .map(this::convertTicketMaster)
                .onErrorReturn(List.of());
    }

    private List<EventInfo> convertTicketMaster(String json) {
        try {
            List<EventInfo> result = new ArrayList<>();
            JsonNode events = mapper.readTree(json)
                    .path("_embedded").path("events");

            for (JsonNode event : events) {
                String name = event.path("name").asText("");
                LocalDate date = LocalDate.parse(
                        event.path("dates").path("start").path("localDate").asText(""));
                JsonNode venue = event.path("_embedded").path("venues").get(0);
                String city = venue.path("city").path("name").asText("");
                String address = venue.path("address").path("line1").asText("");
                String imageUrl = event.path("images").get(0).path("url").asText("");
                String link = event.path("url").asText("");

                result.add(new EventInfo(name, date, city, address, imageUrl, link));
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }

    public String calculateRange(String dateOption) {

        DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime start;
        ZonedDateTime end;

        switch (dateOption) {
            case "week":
                start = now;
                end = now.plusWeeks(1);
                break;
            case "next_week":
                start = now.plusWeeks(1);
                end = now.plusWeeks(2);
                break;
            case "month":
                start = now;
                end = now.plusMonths(1);
                break;
            case "next_month":
                start = now.plusMonths(1);
                end = now.plusMonths(2);
                break;
            case "any":
            default:
                return null;
        }

        return formatter.format(start.toInstant()) + "," +
                formatter.format(end.toInstant());
    }

}
