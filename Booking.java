// Booking.java
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {
    public String id;
    public String user;
    public String type; // Flight / Hotel / Transport
    public String details; // description
    public String dateTime; // booking timestamp

    public Booking(String id, String user, String type, String details){
        this.id = id;
        this.user = user;
        this.type = type;
        this.details = details;
        this.dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String toCSV(){
        return id.replace(',', ' ') + "," + user.replace(',', ' ') + "," + type.replace(',', ' ')
                + "," + details.replace(',', ' ') + "," + dateTime.replace(',', ' ');
    }

    public static Booking fromCSV(String line){
        String[] parts = line.split(",",5);
        if(parts.length < 5) return null;
        Booking b = new Booking(parts[0], parts[1], parts[2], parts[3]);
        b.dateTime = parts[4];
        return b;
    }
}
