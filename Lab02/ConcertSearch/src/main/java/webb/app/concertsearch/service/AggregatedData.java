package webb.app.concertsearch.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;
import webb.app.concertsearch.model.EventInfo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class AggregatedData {

    private final List<ApiService> services;
    private final ObjectMapper mapper = new ObjectMapper();

    public AggregatedData(List<ApiService> apiServices) {
        this.services = apiServices;
    }

    public Mono<List<EventInfo>> getEventsInfo(String query, String location, String sort, String eventType, String date) {

        Comparator<EventInfo> comparator = Comparator.comparing(EventInfo::name).thenComparing(EventInfo::date, Comparator.nullsLast(Comparator.naturalOrder()));

        if ("desc".equalsIgnoreCase(sort)) {
            comparator = comparator.reversed();
        }

        final Comparator<EventInfo> finalComparator = comparator;

        List<Mono<List<EventInfo>>> monos = services.stream().map(s -> s.getEventsInfo(query, location, sort, eventType, date)).toList();

        return Mono.zip(monos, arrays -> Arrays.stream(arrays).flatMap(o -> ((List<EventInfo>) o).stream()).sorted(finalComparator).collect(Collectors.toList())).map(events -> removeDuplicates(events, sort));
    }

    public List<EventInfo> removeDuplicates(List<EventInfo> events, String sort) {
        if (events.isEmpty()) return events;

        List<EventInfo> result = new ArrayList<>();
        EventInfo prev = null;

        for (EventInfo current : events) {
            String currentPrefix = getPrefix(current.name());
            String prevPrefix = (prev == null) ? null : getPrefix(prev.name());

            if (current.date() != null && !current.date().isBefore(LocalDate.now()) && (prev == null || !current.date().equals(prev.date()) || !currentPrefix.equals(prevPrefix))) {
                result.add(current);
                prev = current;
            }
        }

        Comparator<EventInfo> comparator = Comparator.comparing(EventInfo::date, Comparator.nullsLast(Comparator.naturalOrder()));

        if ("desc".equalsIgnoreCase(sort)) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);

        return result;
    }

    private String getPrefix(String name) {
        return name.length() <= 10 ? name : name.substring(0, 10);
    }
}
