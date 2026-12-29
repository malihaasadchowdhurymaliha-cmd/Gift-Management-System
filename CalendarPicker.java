import java.awt.*;
import java.time.*;
import javax.swing.*;

class CalendarPicker extends JButton {
    Date value;

    CalendarPicker() {
        choose(LocalDate.now());
        addActionListener(event -> showMonth(YearMonth.from(value.toLocalDate())));
    }

    void choose(LocalDate d) {
        value = new Date(d.getDayOfMonth(),d.getMonthValue(),d.getYear());
        setText(value + "   |   Calendar");
    }

    private void showMonth(YearMonth month) {
        JPopupMenu popup = new JPopupMenu();
        popup.setLayout(new BorderLayout());
        JPanel header = new JPanel();
        JButton back = new JButton("<"), forward = new JButton(">");
        header.add(back);
        header.add(new JLabel(month.toString()));
        header.add(forward);
        back.addActionListener(e -> { popup.setVisible(false); showMonth(month.minusMonths(1)); });
        forward.addActionListener(e -> { popup.setVisible(false); showMonth(month.plusMonths(1)); });
        JPanel days = new JPanel(new GridLayout(0,7));
        for (String s : "Mo Tu We Th Fr Sa Su".split(" "))
            days.add(new JLabel(s,CENTER));
        for (int i=1; i<month.atDay(1).getDayOfWeek().getValue(); i++)
            days.add(new JLabel());
        for (int i=1; i<=month.lengthOfMonth(); i++) {
            LocalDate d = month.atDay(i);
            JButton button = new JButton(""+i);
            button.setMargin(new Insets(5,7,5,7));
            if (d.equals(value.toLocalDate())) button.setForeground(Color.BLUE);
            button.addActionListener(e -> { choose(d); popup.setVisible(false); });
            days.add(button);
        }
        popup.add(header,BorderLayout.NORTH);
        popup.add(days);
        popup.show(this,0,getHeight());
    }
}
