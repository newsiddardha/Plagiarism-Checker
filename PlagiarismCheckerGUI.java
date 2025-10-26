import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class PlagiarismCheckerGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CheckerFrame().setVisible(true));
    }

    static class CheckerFrame extends JFrame {
        private JTextArea textArea1 = new JTextArea(15,40);
        private JTextArea textArea2 = new JTextArea(15,40);
        private JTextPane resultArea = new JTextPane();

        public CheckerFrame(){
            super("Plagiarism Checker");
            setSize(900,700);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Panels
            JPanel topPanel = new JPanel(new GridLayout(1,2,10,10));
            textArea1.setLineWrap(true); textArea1.setWrapStyleWord(true);
            textArea2.setLineWrap(true); textArea2.setWrapStyleWord(true);
            topPanel.add(new JScrollPane(textArea1));
            topPanel.add(new JScrollPane(textArea2));

            JButton browse1 = new JButton("Load File 1");
            JButton browse2 = new JButton("Load File 2");
            JButton checkBtn = new JButton("Check Plagiarism");

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(browse1); buttonPanel.add(browse2); buttonPanel.add(checkBtn);

            resultArea.setEditable(false);
            JScrollPane resultScroll = new JScrollPane(resultArea);
            resultScroll.setBorder(BorderFactory.createTitledBorder("Similarity Result"));

            add(topPanel, BorderLayout.NORTH);
            add(buttonPanel, BorderLayout.CENTER);
            add(resultScroll, BorderLayout.SOUTH);

            // Action listeners
            browse1.addActionListener(e -> loadFile(textArea1));
            browse2.addActionListener(e -> loadFile(textArea2));
            checkBtn.addActionListener(e -> checkPlagiarism());
        }

        void loadFile(JTextArea area){
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION){
                File f = fc.getSelectedFile();
                try(BufferedReader br = new BufferedReader(new FileReader(f))){
                    area.setText("");
                    String line;
                    while((line=br.readLine())!=null){ area.append(line+"\n"); }
                }catch(IOException ex){ JOptionPane.showMessageDialog(this,"Error reading file: "+ex.getMessage()); }
            }
        }

        void checkPlagiarism(){
            String t1 = textArea1.getText();
            String t2 = textArea2.getText();
            resultArea.setText("");

            Set<String> words1 = new HashSet<>(Arrays.asList(t1.split("\\W+")));
            Set<String> words2 = new HashSet<>(Arrays.asList(t2.split("\\W+")));

            Set<String> common = new HashSet<>(words1);
            common.retainAll(words2);

            StyledDocument doc = resultArea.getStyledDocument();
            SimpleAttributeSet normal = new SimpleAttributeSet();
            StyleConstants.setForeground(normal, Color.WHITE);
            SimpleAttributeSet highlight = new SimpleAttributeSet();
            StyleConstants.setBackground(highlight, Color.YELLOW);
            StyleConstants.setForeground(highlight, Color.BLACK);

            String[] t1Words = t1.split(" ");
            for(String w : t1Words){
                try{
                    if(common.contains(w.replaceAll("\\W", ""))) doc.insertString(doc.getLength(), w+" ", highlight);
                    else doc.insertString(doc.getLength(), w+" ", normal);
                }catch(BadLocationException e){ e.printStackTrace(); }
            }

            double similarity = (common.size() * 2.0) / (words1.size() + words2.size()) * 100;
            JOptionPane.showMessageDialog(this, String.format("Similarity: %.2f%%", similarity));
        }
    }
}
