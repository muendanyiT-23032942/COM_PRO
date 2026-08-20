import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class HedgeYourBetUsingFile extends JFrame {
    private JLabel questionLabel;
    private JButton infoButton;
    private JCheckBox option1, option2, option3;
    private JButton submitButton;
    private JLabel scoreLabel;
    private JLabel messageLabel;
    private JLabel previousScoreLabel;
    
    private String[][] questions = {
        {"Which state is known for its Hollywood film industry?", "California", "Florida", "New York"},
        {"Which state is known as the 'Sunshine State'?", "Florida", "California", "New York"},
        {"Which state has the highest population?", "California", "Texas", "Florida"},
        {"Which state is home to the Statue of Liberty?", "New York", "New Jersey", "California"},
        {"Which state is largest by area?", "Alaska", "Texas", "California"},
        {"Which state is famous for its peaches?", "Georgia", "Alabama", "Florida"},
        {"Which state contains the Grand Canyon?", "Arizona", "Nevada", "Utah"},
        {"Which state is known as the 'Lone Star State'?", "Texas", "Oklahoma", "New Mexico"}
    };
    
    private int[] correctAnswers = {0, 0, 0, 0, 0, 0, 0, 0};
    private int currentQuestion = 0;
    private int score = 0;
    private int totalScore = 0;
    private int maxScore = 0;
    private int pointsSingle = 5;
    private int pointsDouble = 2;
    private int pointsTriple = 1;
    private static final String QUESTIONS_FILE = "questions.txt";
    private int previousScore = 0;
    private static final String SCORE_FILE = "quiz_score.txt";
    
    public HedgeYourBetUsingFile() {
        setTitle("Hedge Your Bet - Quiz Game (With File Storage)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 350);
        setLocationRelativeTo(null);
        
        // dynamic max score based on number of questions
        maxScore = questions.length * pointsSingle;

        // Menu bar with options
        JMenuBar menuBar = new JMenuBar();
        JMenu optionsMenu = new JMenu("Options");
        JMenuItem editQuestions = new JMenuItem("Edit Questions");
        editQuestions.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showEditQuestionsDialog();
            }
        });
        JMenuItem adjustScoring = new JMenuItem("Adjust Scoring");
        adjustScoring.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAdjustScoringDialog();
            }
        });
        JMenuItem createJarItem = new JMenuItem("Create Runnable JAR");
        createJarItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createJar();
            }
        });
        optionsMenu.add(editQuestions);
        optionsMenu.add(adjustScoring);
        optionsMenu.addSeparator();
        optionsMenu.add(createJarItem);
        menuBar.add(optionsMenu);
        setJMenuBar(menuBar);

        // Load previous score
        previousScore = loadPreviousScore();
        
        // Create main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Previous score label
        previousScoreLabel = new JLabel("Previous Score: " + previousScore + "/" + maxScore);
        previousScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        previousScoreLabel.setForeground(Color.BLUE);
        previousScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(previousScoreLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Info icon button that shows the instruction modal
        infoButton = new JButton(UIManager.getIcon("OptionPane.informationIcon"));
        if (infoButton.getIcon() == null) infoButton.setText("i");
        infoButton.setToolTipText("Instructions");
        infoButton.setBorderPainted(false);
        infoButton.setContentAreaFilled(false);
        infoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showInfoDialog();
            }
        });
        mainPanel.add(infoButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Question label
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(questionLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Option checkboxes
        option1 = new JCheckBox();
        option2 = new JCheckBox();
        option3 = new JCheckBox();
        option1.setAlignmentX(Component.CENTER_ALIGNMENT);
        option2.setAlignmentX(Component.CENTER_ALIGNMENT);
        option3.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(option1);
        mainPanel.add(option2);
        mainPanel.add(option3);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Submit button
        submitButton = new JButton("Submit Answer");
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.addActionListener(new SubmitListener());
        mainPanel.add(submitButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Score label
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(scoreLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Message label
        messageLabel = new JLabel();
        messageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(messageLabel);
        
        add(mainPanel);
        
        // Display first question
        displayQuestion();
    }

    private void showEditQuestionsDialog() {
        JDialog dialog = new JDialog(this, "Edit Questions", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(8,8));
        JTextArea area = new JTextArea();
        StringBuilder sb = new StringBuilder();
        // Each line: question|opt1|opt2|opt3|correctIndex
        for (int i = 0; i < questions.length; i++) {
            sb.append(questions[i][0]).append("|")
              .append(questions[i][1]).append("|")
              .append(questions[i][2]).append("|")
              .append(questions[i][3]).append("|")
              .append(correctAnswers.length>i?correctAnswers[i]:0).append("\n");
        }
        // If saved file exists, load it
        Path qPath = Paths.get(QUESTIONS_FILE);
        if (Files.exists(qPath)) {
            try {
                List<String> lines = Files.readAllLines(qPath);
                area.setText(String.join("\n", lines));
            } catch (IOException ex) {
                area.setText(sb.toString());
            }
        } else {
            area.setText(sb.toString());
        }

        p.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel btns = new JPanel();
        JButton save = new JButton("Save");
        save.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Files.write(qPath, Arrays.asList(area.getText().split("\r?\n")));
                    dialog.dispose();
                    reloadQuestionsFromFile();
                    JOptionPane.showMessageDialog(HedgeYourBetUsingFile.this, "Questions saved and reloaded.", "Saved", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(HedgeYourBetUsingFile.this, "Error saving questions: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(ev -> dialog.dispose());
        btns.add(save);
        btns.add(cancel);
        p.add(btns, BorderLayout.SOUTH);
        dialog.getContentPane().add(p);
        dialog.setVisible(true);
    }

    private void reloadQuestionsFromFile() {
        Path qPath = Paths.get(QUESTIONS_FILE);
        if (!Files.exists(qPath)) return;
        try {
            List<String> lines = Files.readAllLines(qPath);
            List<String[]> qList = new ArrayList<>();
            List<Integer> ans = new ArrayList<>();
            for (String ln: lines) {
                if (ln.trim().isEmpty()) continue;
                String[] parts = ln.split("\\|", -1);
                if (parts.length < 5) continue;
                String[] q = new String[]{parts[0], parts[1], parts[2], parts[3]};
                qList.add(q);
                try { ans.add(Integer.parseInt(parts[4])); } catch (NumberFormatException ex) { ans.add(0); }
            }
            questions = qList.toArray(new String[0][0]);
            correctAnswers = ans.stream().mapToInt(Integer::intValue).toArray();
            currentQuestion = 0;
            totalScore = 0;
            maxScore = questions.length * pointsSingle;
            previousScoreLabel.setText("Previous Score: " + previousScore + "/" + maxScore);
            displayQuestion();
        } catch (IOException e) {
            // ignore
        }
    }

    private void showAdjustScoringDialog() {
        JDialog dialog = new JDialog(this, "Adjust Scoring", true);
        dialog.setSize(320, 200);
        dialog.setLocationRelativeTo(this);
        JPanel p = new JPanel();
        p.setLayout(new GridLayout(4,2,6,6));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        p.add(new JLabel("Points for single selection:"));
        JTextField single = new JTextField(String.valueOf(pointsSingle));
        p.add(single);
        p.add(new JLabel("Points for two selections:"));
        JTextField dbl = new JTextField(String.valueOf(pointsDouble));
        p.add(dbl);
        p.add(new JLabel("Points for three selections:"));
        JTextField trp = new JTextField(String.valueOf(pointsTriple));
        p.add(trp);
        JButton save = new JButton("Save");
        save.addActionListener(ev -> {
            try {
                pointsSingle = Integer.parseInt(single.getText().trim());
                pointsDouble = Integer.parseInt(dbl.getText().trim());
                pointsTriple = Integer.parseInt(trp.getText().trim());
                maxScore = questions.length * pointsSingle;
                previousScoreLabel.setText("Previous Score: " + previousScore + "/" + maxScore);
                scoreLabel.setText("Score: " + totalScore + "/" + maxScore);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid integer values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(ev -> dialog.dispose());
        p.add(save);
        p.add(cancel);
        dialog.getContentPane().add(p);
        dialog.setVisible(true);
    }

    private void createJar() {
        SwingUtilities.invokeLater(() -> {
            try {
                String cmd = "jar cfe HedgeYourBetUsingFile.jar HedgeYourBetUsingFile *.class";
                String javaHome = System.getenv("JAVA_HOME");
                ProcessBuilder pb;
                if (javaHome != null && !javaHome.isEmpty()) {
                    String jarPath = Paths.get(javaHome, "bin", "jar.exe").toString();
                    if (Files.exists(Paths.get(jarPath))) {
                        pb = new ProcessBuilder("cmd", "/c", "\"" + jarPath + "\" cfe HedgeYourBetUsingFile.jar HedgeYourBetUsingFile *.class");
                    } else {
                        pb = new ProcessBuilder("cmd", "/c", cmd);
                    }
                } else {
                    pb = new ProcessBuilder("cmd", "/c", cmd);
                }
                pb.directory(new File("."));
                pb.redirectErrorStream(true);
                Process p = pb.start();
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                StringBuilder out = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) out.append(line).append('\n');
                p.waitFor();
                JOptionPane.showMessageDialog(this, "JAR creation finished.\n" + out.toString(), "Create JAR", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error creating JAR: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void showInfoDialog() {
        final JDialog dialog = new JDialog(this, "Instructions", true);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lbl = new JLabel("<html><div style='text-align:center;'>If you are sure, select one answer (5 pts).<br>"
                + "If unsure, select two answers (2 pts) or all three (1 pt).<br>"
                + "Click Submit when ready.</div></html>");
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton close = new JButton("Close");
        close.setAlignmentX(Component.CENTER_ALIGNMENT);
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        panel.add(close);

        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void displayQuestion() {
        if (currentQuestion < questions.length) {
            questionLabel.setText("Question " + (currentQuestion + 1) + ": " + questions[currentQuestion][0]);
            option1.setText(questions[currentQuestion][1]);
            option2.setText(questions[currentQuestion][2]);
            option3.setText(questions[currentQuestion][3]);
            option1.setSelected(false);
            option2.setSelected(false);
            option3.setSelected(false);
            submitButton.setEnabled(true);
            messageLabel.setText("");
            scoreLabel.setText("Score: " + totalScore + "/" + maxScore);
        } else {
            // Quiz is over
            questionLabel.setText("Quiz Complete!");
            option1.setVisible(false);
            option2.setVisible(false);
            option3.setVisible(false);
            submitButton.setEnabled(false);
            
            // Save the current score for next game
            saveCurrentScore(totalScore);
            
            String finalMessage;
            if (totalScore > 21) {
                finalMessage = "Fantastic!";
            } else if (totalScore > 15) {
                finalMessage = "Very good";
            } else {
                finalMessage = "OK";
            }
            messageLabel.setText("Final Score: " + totalScore + "/" + maxScore + " - " + finalMessage);
            scoreLabel.setText("Final Score: " + totalScore + "/" + maxScore);
            previousScoreLabel.setText("Previous Score: " + previousScore + "/" + maxScore);
            
            // Show message about saved score
            JOptionPane.showMessageDialog(this, 
                "Game Over!\nYour score of " + totalScore + "/" + maxScore + " has been saved.\n" +
                "Previous score was: " + previousScore + "/" + maxScore + "\n\n" + finalMessage,
                "Quiz Complete",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private int loadPreviousScore() {
        try {
            File file = new File(SCORE_FILE);
            if (!file.exists()) {
                return 0;
            }
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            reader.close();
            return Integer.parseInt(line.trim());
        } catch (IOException | NumberFormatException e) {
            return 0;
        }
    }
    
    private void saveCurrentScore(int score) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE));
            writer.write(String.valueOf(score));
            writer.close();
        } catch (IOException e) {
            System.err.println("Error saving score: " + e.getMessage());
        }
    }
    
    private class SubmitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedCount = 0;
            if (option1.isSelected()) selectedCount++;
            if (option2.isSelected()) selectedCount++;
            if (option3.isSelected()) selectedCount++;
            
            if (selectedCount == 0) {
                JOptionPane.showMessageDialog(HedgeYourBetUsingFile.this, 
                    "Please select at least one answer!", 
                    "Warning", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Check if the answer is correct
            boolean isCorrect = false;
            int correctIndex = correctAnswers[currentQuestion];
            
            if (selectedCount == 1) {
                if (option1.isSelected() && correctIndex == 0) isCorrect = true;
                else if (option2.isSelected() && correctIndex == 1) isCorrect = true;
                else if (option3.isSelected() && correctIndex == 2) isCorrect = true;
            } else if (selectedCount == 2) {
                boolean correctSelected = false;
                if (correctIndex == 0 && option1.isSelected()) correctSelected = true;
                else if (correctIndex == 1 && option2.isSelected()) correctSelected = true;
                else if (correctIndex == 2 && option3.isSelected()) correctSelected = true;
                isCorrect = correctSelected;
            } else if (selectedCount == 3) {
                isCorrect = true;
            }
            
            int pointsEarned = 0;
            if (isCorrect) {
                if (selectedCount == 1) pointsEarned = 5;
                else if (selectedCount == 2) pointsEarned = 2;
                else if (selectedCount == 3) pointsEarned = 1;
            } else {
                pointsEarned = 0;
            }
            
            totalScore += pointsEarned;
            score = totalScore;
            
            String resultMessage;
            if (pointsEarned > 0) {
                resultMessage = "Correct! You earned " + pointsEarned + " points!";
            } else {
                resultMessage = "Incorrect! You earned 0 points.";
            }
            
            JOptionPane.showMessageDialog(HedgeYourBetUsingFile.this, 
                resultMessage + "\nCurrent score: " + totalScore + "/25", 
                "Result", 
                JOptionPane.INFORMATION_MESSAGE);
            
            currentQuestion++;
            displayQuestion();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new HedgeYourBetUsingFile().setVisible(true);
            }
        });
    }
}
