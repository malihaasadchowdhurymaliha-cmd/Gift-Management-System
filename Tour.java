import javax.swing.*;
import java.awt.*;
import java.nio.file.*;

class Tour {
    static final String[][] steps = {
        {"Main","main(","My project is a Gift Management System. Main starts Swing on its event thread. After this tour, open creates the window and the Forms menu."},
        {"Person","public record","Person stores contact details. A Java record is a compact class. Its fields are private and final. The ID distinguishes people with the same name."},
        {"Gift","public record","Gift stores the name, category, price and stock. Price can have a decimal part. Stock is a whole number that I edit manually."},
        {"Date","LocalDate.of","This is my custom Date class. LocalDate checks the day, month and year. For example, February 30 is rejected."},
        {"Direction","enum","Direction is an enum. Only GIVEN and RECEIVED are valid. This avoids different spellings in saved records."},
        {"GiftRecord","public record","GiftRecord links one person and one gift by ID. A person can have many gifts and a gift can appear in many records. Each exchange has its own date and direction."},
        {"Store","input.readObject","I use three local files. ObjectInputStream reads each saved map. Each key is an ID and each value is an object."},
        {"Store","void save","Before deletion I check the link records. If a person or gift is still in use, I stop the operation."},
        {"Store","output.writeObject","Serialization converts the map of objects into bytes. I write to a temporary file and replace the data file after writing succeeds."},
        {"CalendarPicker","month.lengthOfMonth","I generate one button for each day of the month. Clicking a day updates the custom Date object and closes the calendar."},
        {"Forms","ButtonGroup group","The three forms share one panel class. The tab number decides which controls to show. ButtonGroup allows only one direction at a time."},
        {"Forms","void refresh","The table model displays saved objects. For gift records I look up the names using their IDs. Clicking a row calls fill to load it into the editor."},
        {"Forms","Object read","Here I check input before creating an object. I reject blank names, invalid prices and negative stock."},
        {"Forms","void perform","Each button calls perform. Add uses a new ID. Update keeps the selected ID. Delete asks for confirmation. After saving, refresh rebuilds the table."},
        {"Tour","static void start","This presentation reads the actual Java files from src. Now I will open the application, add a person and a gift, and link them in a birthday record."}
    };

    static void start() {
        JFrame frame = new JFrame("Gift Management System   /   Code walkthrough");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTextArea code = new JTextArea();
        code.setEditable(false);
        code.setFont(new Font("Monospaced",Font.PLAIN,16));
        code.setBackground(new Color(20,39,53));
        code.setForeground(new Color(220,241,239));
        code.setMargin(new Insets(16,16,16,16));
        JTextArea script = new JTextArea(10,21);
        script.setFont(new Font("SansSerif",Font.PLAIN,19));
        script.setEditable(false);
        script.setLineWrap(true);
        script.setWrapStyleWord(true);
        script.setMargin(new Insets(20,20,20,20));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(code),new JScrollPane(script));
        split.setResizeWeight(0.70);
        split.setDividerLocation(710);
        frame.add(split);
        JLabel title = new JLabel();
        title.setFont(new Font("SansSerif",Font.BOLD,21));
        title.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));
        title.setOpaque(true);
        title.setBackground(new Color(12,32,48));
        title.setForeground(Color.WHITE);
        JProgressBar progress = new JProgressBar(0,steps.length);
        progress.setPreferredSize(new Dimension(1,6));
        progress.setForeground(new Color(16,172,144));
        JPanel banner = new JPanel(new BorderLayout());
        banner.add(title);
        banner.add(progress,BorderLayout.SOUTH);
        frame.add(banner,BorderLayout.NORTH);
        script.setBackground(new Color(235,248,245));
        script.setForeground(new Color(17,55,65));
        split.setBorder(null);
        split.setDividerSize(6);
        JPanel controls = new JPanel();
        JButton back = new JButton("Previous"), next = new JButton("Next");
        controls.setBorder(BorderFactory.createEmptyBorder(6,0,6,0));
        JButton notes = new JButton("Hide script");
        notes.addActionListener(e -> {
            boolean visible = split.getRightComponent().isVisible();
            split.getRightComponent().setVisible(!visible);
            split.setDividerLocation(visible ? 1.0 : 0.69);
            notes.setText(visible ? "Show script" : "Hide script");
        });
        controls.add(notes);
        controls.add(back);
        controls.add(next);
        frame.add(controls,BorderLayout.SOUTH);
        class Pages {
            int index;
            void show(int page) {
                index = page;
                String[] step = steps[index];
                progress.setValue(index+1);
                title.setText("Gift Management     /     Code   /   "+(index+1)+" of "+steps.length+"      "+step[0]+".java");
                script.setText("What to say\n\n"+step[2]);
                script.setCaretPosition(0);
                try {
                    String source = Files.readString(Path.of("src",step[0]+".java")).replace("\r","");
                    code.setText(source);
                    int pos = Math.max(0,source.indexOf(step[1]));
                    int end = source.indexOf('\n',pos);
                    code.setCaretPosition(pos);
                    code.getHighlighter().removeAllHighlights();
                    code.getHighlighter().addHighlight(source.lastIndexOf('\n',pos)+1,end<0?source.length():end,
                        new javax.swing.text.DefaultHighlighter.DefaultHighlightPainter(new Color(24,105,100)));
                    SwingUtilities.invokeLater(() -> {
                        try {
                            Rectangle r = code.modelToView2D(pos).getBounds();
                            r.x=0; r.y=Math.max(0,r.y-60); r.height=code.getVisibleRect().height;
                            code.scrollRectToVisible(r);
                        } catch (Exception ignored) {}
                    });
                } catch (Exception e) { code.setText("Open the project folder containing src. "+e); }
                back.setEnabled(index>0);
                next.setText(index==steps.length-1 ? "Open Main GUI" : "Next");
            }
        }
        Pages pages = new Pages();
        back.addActionListener(e -> pages.show(pages.index-1));
        next.addActionListener(e -> {
            if (pages.index<steps.length-1) pages.show(pages.index+1);
            else if (Main.open()) frame.dispose();
        });
        frame.getRootPane().setDefaultButton(next);
        frame.setSize(1080,640);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        pages.show(0);
        SwingUtilities.invokeLater(() -> split.setDividerLocation(0.69));
    }
}
