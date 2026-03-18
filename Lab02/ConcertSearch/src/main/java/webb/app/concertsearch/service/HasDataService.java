package webb.app.concertsearch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import webb.app.concertsearch.model.EventInfo;

import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class HasDataService implements ApiService {

    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public HasDataService(@Value("${hasdata.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.hasdata.com/scrape/google")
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
                    uriBuilder.path("/events").queryParam("q", finalQuery);
                    if (!Objects.equals(date, "any")) {
                        uriBuilder.queryParam("htichips", "date:" + date);
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(String.class)
                .map(this::convertHasData)
                .onErrorReturn(List.of());
    }

    private List<EventInfo> convertHasData(String json) {
        try {
            List<EventInfo> result = new ArrayList<>();
            JsonNode events = mapper.readTree(json).path("eventsResults");

            for (JsonNode event : events) {
                String name = event.path("title").asText();
                LocalDate date = MonthDay.parse(
                                event.path("date").path("startDate").asText(),
                                DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
                        .atYear(Year.now().getValue());
                String city = event.path("address").get(1).asText();
                String address = event.path("address").get(0).asText();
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