// HistoryFrame.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistoryFrame extends JFrame {
    BookingManager manager;
    DefaultTableModel model;

    public HistoryFrame(BookingManager manager){
        this.manager = manager;
        setTitle("Booking History");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245,245,245));
        setContentPane(p);

        String[] cols = {"ID","User","Type","Details","When"};
        model = new DefaultTableModel(cols,0);
        JTable table = new JTable(model);
        table.setRowHeight(28);
        JScrollPane sp = new JScrollPane(table);
        p.add(sp, BorderLayout.CENTER);

        loadHistory();

        setVisible(true);
    }

    private void loadHistory(){
        model.setRowCount(0);
        List<Booking> all = manager.loadAll();
        for(Booking b: all){
            model.addRow(new Object[]{b.id, b.user, b.type, b.details, b.dateTime});
        }
    }
}
