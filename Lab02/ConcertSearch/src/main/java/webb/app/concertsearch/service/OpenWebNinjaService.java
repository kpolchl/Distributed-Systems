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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class OpenWebNinjaService implements ApiService {

    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenWebNinjaService(@Value("${openwebninja.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openwebninja.com")
                .defaultHeader("x-api-key", apiKey)
                .build();
    }

    @Override
    public Mono<List<EventInfo>> getEventsInfo(String keyword, String city, String sort, String eventType, String date) {

        String query = eventType + " " + keyword;

        if (!city.isBlank()) {
            query += " in " + city;
        }

        String finalQuery = query;

        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/realtime-events-data/search-events")
                            .queryParam("query", finalQuery);
                    if (!Objects.equals(date, "any")) {
                        uriBuilder.queryParam("date", date);
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(String.class)
                .map(this::convertOpenWebNinja)
                .onErrorReturn(List.of());
    }

    private List<EventInfo> convertOpenWebNinja(String json) {
        try {
            List<EventInfo> result = new ArrayList<>();
            JsonNode events = mapper.readTree(json).path("data");

            for (JsonNode event : events) {
                String name = event.path("name").asText();
                LocalDate date = LocalDateTime.parse(
                                event.path("start_time").asText(),
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        .toLocalDate();
                JsonNode venue = event.path("venue");
                String city = venue.path("city").asText();
                String address = venue.path("full_address").asText();
                String imageUrl = event.path("thumbnail").asText();
                String link = event.path("link").asText();

                result.add(new EventInfo(name, date, city, address, imageUrl, link));
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }
}