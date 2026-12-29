import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            for (String key : new String[]{"Button.font","Label.font","Table.font","TextField.font","RadioButton.font","ComboBox.font","TableHeader.font"})
                UIManager.put(key,new Font("Segoe UI",Font.PLAIN,15));
            UIManager.put("Button.background",new Color(220,241,236));
            UIManager.put("Button.foreground",new Color(14,69,72));
            UIManager.put("Table.selectionBackground",new Color(18,103,102));
            UIManager.put("Table.selectionForeground",Color.WHITE);
            if (args.length > 0 && args[0].equals("gui")) open();
            else Tour.start();
        });
    }

    static boolean open() {
        try {
            Store store = new Store(Path.of("data"));
            JFrame frame = new JFrame("Gift Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JMenuBar bar = new JMenuBar();
            JMenu menu = new JMenu("Forms");
            bar.add(menu);
            frame.setJMenuBar(bar);
            JPanel header = new JPanel(new GridLayout(2,1));
            header.setBackground(new Color(21,52,69));
            header.setBorder(BorderFactory.createEmptyBorder(10,22,10,22));
            JLabel title = new JLabel();
            title.setForeground(Color.WHITE);
            title.setFont(new Font("SansSerif",Font.BOLD,23));
            JLabel credit = new JLabel("Gift Management System    /    Maliha Asad Chowdhury    /    252-134-002");
            credit.setForeground(new Color(176,229,216));
            header.add(title);
            header.add(credit);
            frame.add(header,BorderLayout.NORTH);
            JPanel body = new JPanel(new BorderLayout());
            frame.add(body);
            JPanel navigation = new JPanel();
            for (int i=0;i<3;i++) {
                int tab = i;
                // Rebuild the form so dropdowns always show current names.
                java.awt.event.ActionListener show = e -> {
                    title.setText(Forms.titles[tab]);
                    body.removeAll();
                    body.add(new Forms(store,tab));
                    body.revalidate();
                    body.repaint();
                };
                JMenuItem item = menu.add(Forms.titles[i]);
                item.addActionListener(show);
                JButton button = new JButton(Forms.titles[i]);
                button.addActionListener(show);
                navigation.add(button);
            }
            frame.add(navigation,BorderLayout.SOUTH);
            menu.getItem(0).doClick();
            frame.setSize(960,650);
            frame.setLocationRelativeTo(null);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,"Cannot open local data. "+ex);
            return false;
        }
    }
}
