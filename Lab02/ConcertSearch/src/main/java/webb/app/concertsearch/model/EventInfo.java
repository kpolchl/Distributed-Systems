package webb.app.concertsearch.model;

import java.time.LocalDate;

public record EventInfo(String name, LocalDate date, String city, String address, String imageUrl, String link) {

}
