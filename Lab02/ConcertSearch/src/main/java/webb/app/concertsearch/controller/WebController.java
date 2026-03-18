package webb.app.concertsearch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;
import webb.app.concertsearch.model.EventInfo;
import webb.app.concertsearch.model.SearchForm;
import webb.app.concertsearch.service.AggregatedData;

import java.util.List;

@Controller
public class WebController {

    private final AggregatedData aggregatedData;

    public WebController(AggregatedData aggregatedData) {
        this.aggregatedData = aggregatedData;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("searchForm", new SearchForm());
        return "index";
    }

    @PostMapping("/search")
    public String searchSubmit(SearchForm form) {
        String url = UriComponentsBuilder.fromPath("/results")
                .queryParam("query", form.getQuery())
                .queryParam("location", form.getLocation())
                .queryParam("sort", form.getSort())
                .queryParam("eventType", form.getEventType())
                .queryParam("date", form.getDate())
                .build()
                .encode()
                .toUriString();
        return "redirect:" + url;
    }

    @GetMapping("/results")
    public String result(@RequestParam String query,
                         @RequestParam String location,
                         @RequestParam String sort,
                         @RequestParam String eventType,
                         @RequestParam String date,
                         Model model) {

        List<EventInfo> events = aggregatedData
                .getEventsInfo(query, location, sort, eventType, date)
                .block();

        model.addAttribute("events", events);
        model.addAttribute("query", query);
        return "results";
    }
}