import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

class Forms extends JPanel {
    static final String[] titles = {"Persons","Gifts","Gift Records"};
    static final String[][] columns = {
        {"ID","Full name","Phone","Email","Relationship"},
        {"ID","Gift name","Category","Price","Stock qty"},
        {"ID","Person","Gift","Occasion","Date","Direction","Notes"}
    };
    final Store store;
    final int tab;
    final JTable table = new JTable();
    final JTextField[] fields = new JTextField[4];
    final JComboBox<Object> people = new JComboBox<>(), gifts = new JComboBox<>();
    final CalendarPicker calendar = new CalendarPicker();
    final JRadioButton given = new JRadioButton("Given",true);
    final JRadioButton received = new JRadioButton("Received");
    final JLabel status = new JLabel();
    int selected;

    Forms(Store store, int tab) {
        super(new BorderLayout(12,12));
        this.store = store;
        this.tab = tab;
        setBorder(BorderFactory.createEmptyBorder(16,22,16,22));
        JPanel editor = new JPanel(new GridLayout(0,2,20,6));
        for (int i=0;i<4;i++) fields[i] = new JTextField();
        if (tab < 2) {
            for (int i=0;i<4;i++) field(editor,i+1,fields[i]);
        } else {
            store.all(0).forEach(people::addItem);
            store.all(1).forEach(gifts::addItem);
            ButtonGroup group = new ButtonGroup();
            group.add(given);
            group.add(received);
            JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
            options.add(given);
            options.add(received);
            field(editor,1,people);
            field(editor,2,gifts);
            field(editor,3,fields[0]);
            field(editor,4,calendar);
            field(editor,5,options);
            field(editor,6,fields[1]);
        }
        JPanel top = new JPanel(new BorderLayout(0,8));
        top.add(editor);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        for (String action : new String[]{"Add","Update","Delete","Clear"}) {
            JButton button = new JButton(action);
            button.addActionListener(e -> perform(action));
            actions.add(button);
        }
        actions.add(status);
        top.add(actions,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        table.setRowHeight(35);
        table.setGridColor(new Color(224,234,236));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setPreferredSize(new Dimension(0,36));
        table.getTableHeader().setBackground(new Color(222,239,239));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) fill();
        });
        add(new JScrollPane(table));
        refresh();
    }

    void field(JPanel editor, int index, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0,3));
        panel.add(new JLabel(columns[tab][index]),BorderLayout.NORTH);
        input.setPreferredSize(new Dimension(220,30));
        panel.add(input);
        editor.add(panel);
    }

    void refresh() {
        var model = new DefaultTableModel(columns[tab],0) {
            public boolean isCellEditable(int row,int col) { return false; }
        };
        for (Object item : store.all(tab)) {
            if (item instanceof Person p)
                model.addRow(new Object[]{p.getId(),p.fullName(),p.phone(),p.email(),p.relationship()});
            if (item instanceof Gift g)
                model.addRow(new Object[]{g.getId(),g.giftName(),g.category(),g.price(),g.stockQty()});
            if (item instanceof GiftRecord r)
                model.addRow(new Object[]{r.getId(),store.find(0,r.personId()),store.find(1,r.giftId()),
                    r.occasion(),r.dateGiven(),r.direction(),r.notes()});
        }
        table.setModel(model);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        clear();
    }

    void clear() {
        selected = 0;
        table.clearSelection();
        for (var f : fields) f.setText("");
        people.setSelectedIndex(-1);
        gifts.setSelectedIndex(-1);
        given.setSelected(true);
        calendar.choose(LocalDate.now());
        status.setText(table.getRowCount()+" rows   |   Select a row to edit");
    }

    void fill() {
        int row = table.getSelectedRow();
        selected = (int)table.getValueAt(row,0);
        if (tab < 2) {
            for (int i=0;i<4;i++) fields[i].setText(table.getValueAt(row,i+1).toString());
        } else {
            GiftRecord r = (GiftRecord)store.find(2,selected);
            people.setSelectedItem(store.find(0,r.personId()));
            gifts.setSelectedItem(store.find(1,r.giftId()));
            fields[0].setText(r.occasion());
            fields[1].setText(r.notes());
            calendar.choose(r.dateGiven().toLocalDate());
            if (r.direction()==Direction.GIVEN) given.setSelected(true);
            else received.setSelected(true);
        }
        status.setText("Editing #"+selected);
    }

    String text(int n) { return fields[n].getText().trim(); }

    Object read(int id) {
        if (text(0).isEmpty()) throw new IllegalArgumentException("Enter a name or occasion.");
        if (tab == 0) {
            if (!text(2).isEmpty() && !text(2).matches("[^ @]+@[^ @]+[.][^ @]+"))
                throw new IllegalArgumentException("Check the email address.");
            return new Person(id,text(0),text(1),text(2),text(3));
        }
        if (tab == 1) {
            double price = Double.parseDouble(text(2));
            int stock = Integer.parseInt(text(3));
            if (!Double.isFinite(price) || price<0 || stock<0)
                throw new IllegalArgumentException("Use a non-negative price and stock.");
            return new Gift(id,text(0),text(1),price,stock);
        }
        Person person = (Person)people.getSelectedItem();
        Gift gift = (Gift)gifts.getSelectedItem();
        if (person==null || gift==null)
            throw new IllegalArgumentException("Add and select a person and a gift first.");
        return new GiftRecord(id,person.getId(),gift.getId(),text(0),calendar.value,
            given.isSelected() ? Direction.GIVEN : Direction.RECEIVED,text(1));
    }

    void perform(String action) {
        try {
            if (action.equals("Clear")) { clear(); return; }
            boolean adding = action.equals("Add");
            if (!adding && selected==0) throw new IllegalArgumentException("Select a row first.");
            int id = adding ? store.next(tab) : selected;
            boolean deleting = action.equals("Delete");
            if (deleting && JOptionPane.showConfirmDialog(this,"Delete #"+id+"?",
                "Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
            store.save(tab,id,deleting ? null : read(id));
            refresh();
            status.setText((deleting ? "Deleted #" : "Saved #")+id+"   |   "+table.getRowCount()+" rows");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,"Example price 250.50 and whole stock 3");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Check entry",JOptionPane.WARNING_MESSAGE);
        }
    }
}
