import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.util.List;

public class DataStreamFrame extends JFrame {
    JFileChooser fileChooser;
    File selectedFile;
    Path filePath;
    JPanel mainPnl;

    JPanel buttonPnl;
    JButton loadFileBtn;
    JButton searchFileBtn;
    boolean fileIsLoaded = false;
    JButton quitBtn;

    JPanel middlePnl;
    JLabel middlePanelLbl;
    JTextField searchTF;
    String searchTerm;


    JPanel displayPnl;

    JPanel originalFileDisplayPnl;
    JLabel originalFileDisplayLbl;
    JTextArea originalFileDisplayTA;
    JScrollPane originalFileDisplayScrollbar;

    JPanel filteredFileDisplayPnl;
    JLabel filteredFileDisplayLbl;
    JTextArea filteredFileDisplayTA;
    JScrollPane filteredFileDisplayScrollbar;


    public DataStreamFrame() {
        mainPnl = new JPanel();
        mainPnl.setLayout(new BorderLayout());

        createButtonPnl();
        mainPnl.add(buttonPnl, BorderLayout.NORTH);

        initiateMiddlePnl();
        mainPnl.add(middlePnl, BorderLayout.CENTER);

        setLoadFileNotice();

        createDisplayPnl();
        mainPnl.add(displayPnl, BorderLayout.SOUTH);

        add(mainPnl);
        {
            // CENTER FRAME IN SCREEN...CODE ADAPTED FROM CAY HORSTMANN
            Toolkit kit = Toolkit.getDefaultToolkit();
            Dimension screenSize = kit.getScreenSize();
            int screenHeight = screenSize.height;
            int screenWidth = screenSize.width;

            setSize(screenWidth, screenHeight); // fullscreen
            setLocation(screenWidth / 1000, screenHeight / 1000);


            setTitle("File Search");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setVisible(true);
        }
    }

    public void initiateMiddlePnl() {
        middlePnl = new JPanel();
        int horizontalGap = 4;
        int verticalGap = 0;
        middlePnl.setLayout(new FlowLayout(FlowLayout.CENTER, horizontalGap, verticalGap));
        middlePnl.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        middlePanelLbl = new JLabel();
        middlePanelLbl.setHorizontalAlignment(SwingConstants.CENTER);
        middlePanelLbl.setFont(new Font("Verdana", Font.PLAIN, 30));
        middlePanelLbl.setText("Load a file to continue.");

        middlePnl.add(middlePanelLbl);
    }

    public void createButtonPnl() {
        buttonPnl = new JPanel();
        buttonPnl.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        loadFileBtn = new JButton("LOAD FILE");
        loadFileBtn.setFont(new Font("Verdana", Font.BOLD, 23));
        loadFileBtn.addActionListener((ActionEvent ae) -> {
            File workingDirectory = new File(System.getProperty("user.dir"));

            fileChooser = new JFileChooser();
            fileChooser.setCurrentDirectory(workingDirectory);
            if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                selectedFile = fileChooser.getSelectedFile();
                filePath = selectedFile.toPath();

                // RESET FILE DISPLAYS SINCE NEW FILE IS NOW IN PLAY
                originalFileDisplayTA.setText("");
                filteredFileDisplayTA.setText("");

                readAndDisplayFileContents(); // will determine whether file is loaded or not
            }
            else {
                fileIsLoaded = false;
                searchFileBtn.setEnabled(false);
            }
        });

        searchFileBtn = new JButton("SEARCH FILE");
        searchFileBtn.setFont(new Font("Verdana", Font.BOLD, 23));
        searchFileBtn.setEnabled(fileIsLoaded);
        searchFileBtn.addActionListener((ActionEvent ae) -> {
            setSearchLblAndTA();
            searchFileBtn.setEnabled(false);
            searchTF.requestFocus();
        });

        quitBtn = new JButton("QUIT");
        quitBtn.setFont(new Font("Verdana", Font.BOLD, 23));
        quitBtn.addActionListener((ActionEvent ae) -> {
            System.exit(0);
        });

        buttonPnl.add(loadFileBtn);
        buttonPnl.add(searchFileBtn);
        buttonPnl.add(quitBtn);
    }

    public void createDisplayPnl() {
        displayPnl = new JPanel();
        displayPnl.setLayout(new GridLayout(1, 2));
        displayPnl.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        createOriginalFileDisplayPnl();
        createFilteredFileDisplayPnl();
        displayPnl.add(originalFileDisplayPnl);
        displayPnl.add(filteredFileDisplayPnl);
    }

    public void createFilteredFileDisplayPnl() {
        filteredFileDisplayPnl = new JPanel();
        filteredFileDisplayPnl.setLayout(new BorderLayout());

        filteredFileDisplayLbl = new JLabel("Lines With Search Term");
        filteredFileDisplayLbl.setFont(new Font("Verdana", Font.BOLD, 20));

        filteredFileDisplayTA = new JTextArea(40, 10);
        filteredFileDisplayTA.setEditable(false);
        filteredFileDisplayTA.setFont(new Font("Monospaced", Font.PLAIN, 16));

        filteredFileDisplayScrollbar = new JScrollPane(filteredFileDisplayTA);

        filteredFileDisplayPnl.add(filteredFileDisplayLbl, BorderLayout.NORTH);
        filteredFileDisplayPnl.add(filteredFileDisplayScrollbar, BorderLayout.SOUTH);
    }

    public void createOriginalFileDisplayPnl() {
        originalFileDisplayPnl = new JPanel();
        originalFileDisplayPnl.setLayout(new BorderLayout());
        originalFileDisplayPnl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

        originalFileDisplayLbl = new JLabel("Original File");
        originalFileDisplayLbl.setFont(new Font("Verdana", Font.BOLD, 20));

        originalFileDisplayTA = new JTextArea(40, 10);
        originalFileDisplayTA.setEditable(false);
        originalFileDisplayTA.setFont(new Font("Monospaced", Font.PLAIN, 16));

        originalFileDisplayScrollbar = new JScrollPane(originalFileDisplayTA);

        originalFileDisplayPnl.add(originalFileDisplayLbl, BorderLayout.NORTH);
        originalFileDisplayPnl.add(originalFileDisplayScrollbar, BorderLayout.SOUTH);
    }

    public void findSearchTermInFile() {
        new Thread(() -> {
            try (Stream<String> lines = Files.lines(filePath)) {
                List<String> stringLines = lines
                        .map(String::toLowerCase)
                        .filter(line -> line.contains(searchTerm))
                        .toList();

                SwingUtilities.invokeLater(() -> {
                    for (String stringLine : stringLines) {
                        filteredFileDisplayTA.append(stringLine + "\n");
                    }
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public static void main(String[] args) {
        JFrame frame = new DataStreamFrame();
    }

    public void setSearchLblAndTA() {
        middlePnl.remove(middlePanelLbl);
        middlePanelLbl.setText("Enter search term: ");

        searchTF = new JTextField(25);
        searchTF.setEditable(true);
        searchTF.setFont(new Font("Verdana", Font.PLAIN, 23));
        searchTF.addActionListener((ActionEvent ae) -> {
            filteredFileDisplayTA.setText("");
            searchTerm = searchTF.getText().toLowerCase();  // ensure that the user's search term
                                                            // is converted to all lower case characters
                                                            // before storing it in searchTerm
            if (searchTerm.isEmpty()) {
                JOptionPane.showMessageDialog(null, "You can't search for nothing!\n Please try again.");
                searchTF.requestFocus();
            }
            else {
                findSearchTermInFile();
            }
        });

        middlePnl.add(middlePanelLbl, BorderLayout.WEST);
        middlePnl.add(searchTF, BorderLayout.EAST);

        middlePnl.revalidate();
        middlePnl.repaint();
    }

    public void readAndDisplayFileContents() {
        new Thread(() -> {
            try (Stream<String> lines = Files.lines(filePath)) {
                List<String> stringLines = lines.toList();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        for (int i = 0; i < stringLines.size(); i++) {
                            originalFileDisplayTA.append(stringLines.get(i) + "\n");
                        }
                        fileIsLoaded = true;
                        searchFileBtn.setEnabled(true);
                        setLoadedFileNowSearchNotice();
                    }
                });
            }
            catch (Exception e) { // I couldn't look for IOException specifically  because it gave me all kinds of errors when I used that and selected a file that wasn't encoded with the default encoding
                fileIsLoaded = false;
                System.out.println("DEBUG: Caught Exeption: " + e.getClass().getName());
                Throwable cause = e.getCause();
                if(cause instanceof java.nio.charset.MalformedInputException) {
                    System.out.println("Couldn't read file: " + e);
                    String defaultEncoding = System.getProperty("file.encoding");
                    JOptionPane.showMessageDialog(null, "Couldn't read that file\nbecause it's not encoded\nin " + defaultEncoding + ".\nTry another one, please!");
                }
                else {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    public void setLoadFileNotice() {
        middlePnl.removeAll();
        middlePanelLbl.setText("Load a file to continue.");
        middlePnl.add(middlePanelLbl);
        middlePnl.revalidate();
        middlePnl.repaint();
    }

    public void setLoadedFileNowSearchNotice() {
        middlePnl.removeAll();
        middlePanelLbl.setText("Loaded file " + selectedFile.getName() + ". Click SEARCH FILE button to continue.");
        middlePnl.add(middlePanelLbl);
        middlePnl.revalidate();
        middlePnl.repaint();
    }
}
