package webb.app.concertsearch.controller;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import webb.app.concertsearch.model.EventInfo;
import webb.app.concertsearch.service.AggregatedData;
import webb.app.concertsearch.service.HasDataService;
import webb.app.concertsearch.service.OpenWebNinjaService;
import webb.app.concertsearch.service.TicketmasterService;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
public class EventRestController {

    private final AggregatedData aggregatedData;
    private final HasDataService hasDataService;
    private final OpenWebNinjaService openWebNinjaService;
    private final TicketmasterService ticketmasterService;

    public EventRestController(AggregatedData aggregatedData,
                               HasDataService hasDataService,
                               OpenWebNinjaService openWebNinjaService,
                               TicketmasterService ticketmasterService) {
        this.aggregatedData = aggregatedData;
        this.hasDataService = hasDataService;
        this.openWebNinjaService = openWebNinjaService;
        this.ticketmasterService = ticketmasterService;
    }

    @GetMapping
    public Mono<List<EventInfo>> searchEvents(
            @RequestParam String query,
            @RequestParam(defaultValue = "") String location,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(defaultValue = "Event") String eventType,
            @RequestParam(defaultValue = "any") String date) {

        return aggregatedData.getEventsInfo(query, location, sort, eventType, date);
    }

    @GetMapping("/hasdata")
    public Mono<List<EventInfo>> searchHasDataEvents(
            @RequestParam String query,
            @RequestParam String location,
            @RequestParam String sort,
            @RequestParam String eventType,
            @RequestParam String date) {

        return hasDataService.getEventsInfo(query, location, sort, eventType, date);
    }

    @GetMapping("/openwebninja")
    public Mono<List<EventInfo>> searchOpenWebNinjaEvents(
            @RequestParam String query,
            @RequestParam String location,
            @RequestParam String sort,
            @RequestParam String eventType,
            @RequestParam String date) {

        return openWebNinjaService.getEventsInfo(query, location, sort, eventType, date);
    }

    @GetMapping("/ticketmaster")
    public Mono<List<EventInfo>> searchTicketmasterEvents(
            @RequestParam String query,
            @RequestParam String location,
            @RequestParam String sort,
            @RequestParam String eventType,
            @RequestParam String date) {

        return ticketmasterService.getEventsInfo(query, location, sort, eventType, date);
    }
}