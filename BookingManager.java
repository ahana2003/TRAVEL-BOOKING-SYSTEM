// BookingManager.java
import java.io.*;
import java.util.*;

public class BookingManager {
    private final File file;

    public BookingManager(String filename){
        file = new File(filename);
        try{
            if(!file.exists()){
                file.createNewFile();
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public synchronized void saveBooking(Booking b){
        try(FileWriter fw = new FileWriter(file, true);
            BufferedWriter bw = new BufferedWriter(fw);
            PrintWriter out = new PrintWriter(bw)){
            out.println(b.toCSV());
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    public synchronized List<Booking> loadAll(){
        List<Booking> list = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while((line = br.readLine()) != null){
                Booking b = Booking.fromCSV(line);
                if(b != null) list.add(b);
            }
        } catch(IOException e){
            // ignore (file may be empty)
        }
        return list;
    }
}
