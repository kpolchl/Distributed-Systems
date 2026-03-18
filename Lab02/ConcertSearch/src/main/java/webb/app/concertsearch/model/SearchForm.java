package webb.app.concertsearch.model;


public class SearchForm {
    private String query;
    private String location;
    private String sort;
    private String eventType;
    private String date;


    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}