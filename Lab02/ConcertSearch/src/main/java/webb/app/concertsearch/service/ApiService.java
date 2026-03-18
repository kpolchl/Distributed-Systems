package webb.app.concertsearch.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import webb.app.concertsearch.model.EventInfo;

import java.io.IOException;
import java.util.List;


public interface ApiService  {

    public Mono<List<EventInfo>> getEventsInfo(String keyword, String city, String type, String eventType, String date);
}
