import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.TreeMap;

import static java.nio.file.StandardOpenOption.CREATE;

public class TagExtractorFrame extends JFrame {
    JPanel MainPnl, ContentPnl, FilePnl, DisplayPnl, BtnPnl, TitlePnl;
    JButton ClearBtn, QuitBtn, FileBtn, StopWordBtn, SaveBtn;
    JTextArea TextArea;
    JScrollPane ScrollPane;
    JLabel FileLbl, StopWordLbl, TitleLbl;
    JTextField FileTF, StopWordTF;

    JFileChooser chooser =  new JFileChooser();
    File selectedFile;
    String rec = "";
    HashSet<String> stopWords = new HashSet<String>();
    HashSet<String> tags = new HashSet<String>();
    TreeMap<String, Integer> allTags = new TreeMap<String, Integer>();

    boolean stopWordFlag = false;

    public TagExtractorFrame() {
        super("Tag Extractor");
        MainPnl = new JPanel();
        MainPnl.setLayout(new BorderLayout(50,50));
        add(MainPnl);

        createBtnPnl();
        createContentPnl();
        createDisplayPnl();
        createTitlePnl();
        createFilePnl();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 750);
        setVisible(true);
    }

    private void createFilePnl() {
        FilePnl = new JPanel();
        FilePnl.setLayout(new FlowLayout());
        FileTF = new JTextField(10);
        FileTF.setEditable(false);
        StopWordTF = new JTextField(10);
        StopWordTF.setEditable(false);
        FileLbl = new JLabel("File:");
        FileLbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        StopWordLbl = new JLabel("Stop word file:");
        StopWordLbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        FileBtn = new JButton("File");
        StopWordBtn = new JButton("Stop word");
        FilePnl.add(FileLbl);
        FilePnl.add(FileTF);
        FilePnl.add(FileBtn);
        FilePnl.add(StopWordLbl);
        FilePnl.add(StopWordTF);
        FilePnl.add(StopWordBtn);
        ContentPnl.add(FilePnl, BorderLayout.NORTH);
        StopWordBtn.addActionListener(_ -> loadStopWordFilter());
        FileBtn.addActionListener(_ -> extractTags());
    }

    public void extractTags() {
        selectedFile = null;
        boolean extract = true;
        if(!stopWordFlag) {
            extract = JOptionPane.showConfirmDialog(this, "Are you sure you want to continue without a stop word filter?", "Are you sure?", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
        }
        if(extract) {
            File workingDirectory = new File(System.getProperty("user.dir"));
            chooser.setCurrentDirectory(workingDirectory);
            try{
                if(chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = chooser.getSelectedFile();
                    Path file = selectedFile.toPath();
                    FileTF.setText(file.toString());

                    InputStream in =
                            new BufferedInputStream(Files.newInputStream(file, CREATE));
                    BufferedReader reader =
                            new BufferedReader(new InputStreamReader(in));

                    while(reader.ready()){
                        rec = reader.readLine();
                        String[] words = rec.split("[\"\\[\\]\\s\\n_()—,. /?!;]");
                        for(String word : words){
                            word = word.trim();
                            word = word.toLowerCase();
                            if(!stopWords.contains(word)){
                                if(tags.contains(word)){
                                    allTags.put(word, allTags.get(word)+1);
                                }else{
                                    tags.add(word);
                                    allTags.put(word, 1);
                                }
                            }
                        }
                    }
                    reader.close();
                    for(String word : allTags.keySet()){
                        TextArea.append(word + " : " + allTags.get(word) + "\n");
                    }
                }
            }
            catch(FileNotFoundException e){
                JOptionPane.showMessageDialog(null, "File not found");
                e.printStackTrace();
            }
            catch(IOException e){
                JOptionPane.showMessageDialog(null, "Error reading file");
                e.printStackTrace();
            }
        }
    }

    public void loadStopWordFilter() {
        selectedFile = null;
        try{
            File workingDirectory = new File(System.getProperty("user.dir"));
            chooser.setCurrentDirectory(workingDirectory);

            if(chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION){
                selectedFile = chooser.getSelectedFile();
                Path file = selectedFile.toPath();
                StopWordTF.setText(file.toString());

                InputStream in =
                        new BufferedInputStream(Files.newInputStream(file, CREATE));
                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(in));

                while(reader.ready()){
                    rec = reader.readLine();
                    stopWords.add(rec);
                }
                reader.close();
                JOptionPane.showMessageDialog(this, "Stop words loaded!", "Stop words", JOptionPane.INFORMATION_MESSAGE);
                stopWordFlag = true;
            }
        }
        catch(FileNotFoundException e){
            JOptionPane.showMessageDialog(null, "File not found");
            e.printStackTrace();
        }
        catch(IOException e){
            JOptionPane.showMessageDialog(null, "Error reading file");
            e.printStackTrace();
        }
    }

    private void createTitlePnl() {
        TitlePnl = new JPanel();
        TitleLbl = new JLabel("Tag Extractor");
        TitleLbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        TitlePnl.add(TitleLbl);
        MainPnl.add(TitlePnl, BorderLayout.NORTH);
    }

    private void createDisplayPnl() {
        DisplayPnl = new JPanel();
        TextArea = new JTextArea(20, 50);
        TextArea.setEditable(false);
        TextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        ScrollPane = new JScrollPane(TextArea);
        DisplayPnl.add(ScrollPane);
        ContentPnl.add(DisplayPnl, BorderLayout.CENTER);
    }

    private void createContentPnl() {
        ContentPnl = new JPanel();
        ContentPnl.setLayout(new BorderLayout());
        MainPnl.add(ContentPnl, BorderLayout.CENTER);
    }

    private void createBtnPnl() {
        BtnPnl = new JPanel();
        BtnPnl.setLayout(new GridLayout(1, 3));
        ClearBtn = new JButton("Clear");
        QuitBtn = new JButton("Quit");
        SaveBtn = new JButton("Save");
        BtnPnl.add(ClearBtn);
        BtnPnl.add(SaveBtn);
        BtnPnl.add(QuitBtn);
        MainPnl.add(BtnPnl, BorderLayout.SOUTH);
        QuitBtn.addActionListener(_ -> System.exit(0));
        ClearBtn.addActionListener(_ -> {
            allTags.clear();
            stopWords.clear();
            stopWordFlag = false;
            tags.clear();
            TextArea.setText("");
            FileTF.setText("");
            StopWordTF.setText("");
        });
        SaveBtn.addActionListener(_ -> saveTags());
    }

    private void saveTags() {
        File workingDirectory = new File(System.getProperty("user.dir"));
        // Used different slashes since I am on Mac
        Path file = Paths.get(workingDirectory.getPath() + "/src/TagExtractionData.txt");
        try
        {
            // Typical java pattern of inherited classes
            // we wrap a BufferedWriter around a lower level BufferedOutputStream
            OutputStream out =
                    new BufferedOutputStream(Files.newOutputStream(file, CREATE));
            BufferedWriter writer =
                    new BufferedWriter(new OutputStreamWriter(out));

            // Finally can write the file LOL!

            for(String rec : allTags.keySet())
            {
                rec = rec + " : " + allTags.get(rec);
                writer.write(rec, 0, rec.length());  // stupid syntax for write rec
                // 0 is where to start (1st char) the write
                // rec. length() is how many chars to write (all)
                writer.newLine();  // adds the new line

            }
            writer.close(); // must close the file to seal it and flush buffer
            JOptionPane.showMessageDialog(this, "Tags saved!", "Tags saved", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}
