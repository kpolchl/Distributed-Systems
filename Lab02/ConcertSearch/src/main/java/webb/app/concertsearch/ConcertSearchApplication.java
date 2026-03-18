package webb.app.concertsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ConcertSearchApplication {

    public static void main(String[] args) {
//        AggregatedData agregatedData = List.of(new HasDataService(), new TicketmasterService(), new OpenWebNinjaService());
        SpringApplication.run(ConcertSearchApplication.class, args);
    }

}
