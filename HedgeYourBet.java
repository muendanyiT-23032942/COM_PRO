import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class HedgeYourBet extends JFrame {
    private JLabel questionLabel;
    private JCheckBox option1, option2, option3;
    private JButton submitButton;
    private JLabel scoreLabel;
    private JLabel messageLabel;
    private JLabel previousScoreLabel;
    
    private String[][] questions = {
        {"What is the largest state in the USA by area?", "California", "Florida", "New York"},
        {"Which state is known as the 'Sunshine State'?", "Florida", "California", "New York"},
        {"Which state has the highest population?", "California", "Florida", "New York"},
        {"Which state is home to the Statue of Liberty?", "New York", "California", "Florida"},
        {"Which state is known for its Hollywood film industry?", "California", "Florida", "New York"}
    };
    
    private int[] correctAnswers = {0, 0, 0, 0, 0};
    private int currentQuestion = 0;
    private int score = 0;
    private int totalScore = 0;
    private int previousScore = 0;
    private static final String SCORE_FILE = "quiz_score.txt";
    
    public HedgeYourBet() {
        setTitle("Hedge Your Bet - Quiz Game (With File Storage)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setSize(500, 350);
        setLocationRelativeTo(null);
        
        // Load previous score
        previousScore = loadPreviousScore();
        
        // Create main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Previous score label
        previousScoreLabel = new JLabel("Previous Score: " + previousScore + "/25");
        previousScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        previousScoreLabel.setForeground(Color.BLUE);
        previousScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(previousScoreLabel);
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
            scoreLabel.setText("Score: " + totalScore);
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
            messageLabel.setText("Final Score: " + totalScore + "/25 - " + finalMessage);
            scoreLabel.setText("Final Score: " + totalScore + "/25");
            previousScoreLabel.setText("Previous Score: " + previousScore + "/25");
            
            // Show message about saved score
            JOptionPane.showMessageDialog(this, 
                "Game Over!\nYour score of " + totalScore + "/25 has been saved.\n" +
                "Previous score was: " + previousScore + "/25\n\n" + finalMessage,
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
                JOptionPane.showMessageDialog(HedgeYourBet.this, 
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
            
            JOptionPane.showMessageDialog(HedgeYourBet.this, 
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
                new HedgeYourBet().setVisible(true);
            }
        });
    }
}