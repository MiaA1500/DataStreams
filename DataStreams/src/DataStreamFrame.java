import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static java.nio.file.StandardOpenOption.CREATE;

public class DataStreamFrame extends JFrame {

    JPanel mainPnl;

    JPanel topPnl;
    JLabel title;

    JPanel middlePnl;
    JTextArea textArea1;
    JScrollPane scrollPane1;
    JTextArea textArea2;
    JScrollPane scrollPane2;

    JTextField textField;

    JPanel bottomPnl;
    JButton quit;

    JButton loadFile;
    JButton searchFile;

    JFileChooser chooser = new JFileChooser();
    File selectedFile;
    String rec = "";


    public DataStreamFrame(){
        mainPnl = new JPanel();
        mainPnl.setLayout(new BorderLayout());

        createTopPanel();
        mainPnl.add(topPnl,BorderLayout.NORTH);

        createMiddlePanel();
        mainPnl.add(middlePnl,BorderLayout.CENTER);

        createBottomPanel();
        mainPnl.add(bottomPnl,BorderLayout.SOUTH);

        add(mainPnl);
        setSize(500,500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void createTopPanel(){
        topPnl = new JPanel();
        title = new JLabel("Data Streams");
        topPnl.add(title);
    }

    private void createMiddlePanel(){
        middlePnl = new JPanel();

        textArea1 = new JTextArea(7,20);
        scrollPane1 = new JScrollPane(textArea1);
        textArea2 = new JTextArea(7,20);
        scrollPane2 = new JScrollPane(textArea2);
        textField = new JTextField("Enter search here");

        middlePnl.add(scrollPane1,BorderLayout.EAST);
        middlePnl.add(scrollPane2,BorderLayout.WEST);
        middlePnl.add(textField,BorderLayout.SOUTH);

    }

    private void createBottomPanel(){
        bottomPnl = new JPanel();
        quit = new JButton("Quit");
        quit.addActionListener((ActionEvent ae) -> System.exit(0));

        loadFile = new JButton("Load File");
        loadFile.addActionListener((ActionEvent ae) -> {
            textArea1.setText("");
            try {

                File workingDirectory = new File(System.getProperty("user.dir"));

                chooser.setCurrentDirectory(workingDirectory);

                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = chooser.getSelectedFile();
                    Path file = selectedFile.toPath();

                    InputStream in =
                            new BufferedInputStream(Files.newInputStream(file, CREATE));
                    BufferedReader reader =
                            new BufferedReader(new InputStreamReader(in));

                    int line = 0;

                    while (reader.ready()) {
                        rec = reader.readLine();
                        line++;
                        textArea1.append(rec + "\n");
                    }

                    reader.close();
                    System.out.println("\n\nData file read!");
                }
            } catch (FileNotFoundException e) {
                System.out.println("File not found!");
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        searchFile = new JButton("Search File");
        searchFile.addActionListener((ActionEvent ae) -> {
            textArea2.setText("");
            String searchText = textField.getText();
            String[] initText = textArea1.getText().split("\n");
            try (Stream<String> lines = Files.lines(selectedFile.toPath())){
                lines.filter(line -> line.contains(searchText)).forEach(line -> textArea2.append(line + "\n"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        bottomPnl.add(loadFile);
        bottomPnl.add(searchFile);
        bottomPnl.add(quit);
    }

}
