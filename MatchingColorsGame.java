import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class MatchingColorsGame extends JFrame {
    private JButton[] buttons;
    private Color[] colors;
    private int[] pairs;
    private int firstIndex = -1;
    private int secondIndex = -1;
    private int score = 0;
    private int attempts = 0;
    private int highestScore = 0;
    private JLabel scoreLabel;
    private JLabel attemptsLabel;
    private JLabel highestScoreLabel;
    private JLabel timeLabel;
    private JLabel instructionLabel;
    private Timer timer;
    private int timeLeft = 60; // ตั้งเวลาเริ่มต้นในเกมเป็น 60 วินาที

    public MatchingColorsGame() {
        setTitle("Matching Colors Game");
        setSize(400, 600); // ขยายพื้นที่ของ JFrame เพื่อรองรับข้อมูลสถิติเพิ่มเติม
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout()); // ใช้ BorderLayout เพื่อจัดวางคอมโพเนนต์

        // Panel สำหรับคะแนนและสถิติ
        JPanel scorePanel = new JPanel(new GridLayout(3, 1)); // ใช้ GridLayout เพื่อจัดวางคอมโพเนนต์ในแนวตั้ง
        scoreLabel = new JLabel("Score: " + score);
        scorePanel.add(scoreLabel);
        attemptsLabel = new JLabel("Attempts: " + attempts);
        scorePanel.add(attemptsLabel);
        highestScoreLabel = new JLabel("Highest Score: " + highestScore);
        scorePanel.add(highestScoreLabel);
        add(scorePanel, BorderLayout.NORTH);

        // Panel สำหรับเกม
        JPanel gamePanel = new JPanel(new GridLayout(4, 4, 5, 5));
        buttons = new JButton[16];
        colors = new Color[8];
        pairs = new int[16];

        for (int i = 0; i < colors.length; i++) {
            colors[i] = new Color((int) (Math.random() * 256), (int) (Math.random() * 256), (int) (Math.random() * 256));
        }

        for (int i = 0; i < pairs.length; i++) {
            pairs[i] = i % 8;
        }
        shuffleArray(pairs);

        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new JButton();
            buttons[i].setBackground(Color.GRAY);
            buttons[i].addActionListener(new ButtonListener());
            gamePanel.add(buttons[i]);
        }

        add(gamePanel, BorderLayout.CENTER);

        // Panel สำหรับเวลาและคำแนะนำ
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel timePanel = new JPanel(new FlowLayout());
        timeLabel = new JLabel("Time left: " + timeLeft + " seconds");
        timePanel.add(timeLabel);
        bottomPanel.add(timePanel, BorderLayout.NORTH);

        instructionLabel = new JLabel("Click on two tiles to reveal their colors and find matching pairs!");
        bottomPanel.add(instructionLabel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // เริ่มต้นนับเวลา
        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                timeLeft--;
                timeLabel.setText("Time left: " + timeLeft + " seconds");
                if (timeLeft == 0) {
                    timer.stop();
                    JOptionPane.showMessageDialog(null, "Time's up! Your final score is: " + score);
                    updateStatistics();
                    resetGame();
                }
            }
        });
        timer.start(); // เริ่มนับเวลาเมื่อเกมเริ่ม

        setVisible(true);
    }

    private void shuffleArray(int[] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            int temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }

    private class ButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            JButton button = (JButton) event.getSource();
            int index = -1;
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i] == button) {
                    index = i;
                    break;
                }
            }

            if (index != -1 && firstIndex != index && secondIndex != index) {
                button.setBackground(colors[pairs[index]]);
                if (firstIndex == -1) {
                    firstIndex = index;
                } else {
                    secondIndex = index;
                    if (pairs[firstIndex] == pairs[secondIndex]) {
                        JOptionPane.showMessageDialog(null, "Matched!");
                        score += 10;
                        updateScore();
                        if (score == 80) {
                            JOptionPane.showMessageDialog(null, "Congratulations! You have matched all pairs!\nYour final score is: " + score);
                            updateStatistics();
                            resetGame();
                        }
                        Timer timer = new Timer(1000, new ActionListener() {
                            public void actionPerformed(ActionEvent evt) {
                                buttons[firstIndex].setEnabled(false);
                                buttons[secondIndex].setEnabled(false);
                                firstIndex = -1;
                                secondIndex = -1;
                            }
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        JOptionPane.showMessageDialog(null, "Not matched!");
                        Timer timer = new Timer(1000, new ActionListener() {
                            public void actionPerformed(ActionEvent evt) {
                                buttons[firstIndex].setBackground(Color.GRAY);
                                buttons[secondIndex].setBackground(Color.GRAY);
                                firstIndex = -1;
                                secondIndex = -1;
                            }
                        });
                        timer.setRepeats(false);
                        timer.start();
                    }
                    attempts++; // เพิ่มจำนวนครั้งที่เล่นเกม
                    updateAttempts(); // อัพเดทจำนวนครั้งที่เล่นเกมที่แสดงบนหน้าจอ
                    showInstructions(); // แสดงคำแนะนำ
                }
            }
        }
    }

    private void updateScore() {
        scoreLabel.setText("Score: " + score);
    }

    private void updateAttempts() {
        attemptsLabel.setText("Attempts: " + attempts);
    }

    private void updateStatistics() {
        if (score > highestScore) {
            highestScore = score;
            highestScoreLabel.setText("Highest Score: " + highestScore);
        }
    }

    private void resetGame() {
        shuffleArray(pairs);
        score = 0;
        updateScore();
        for (JButton button : buttons) {
            button.setBackground(Color.GRAY);
            button.setEnabled(true);
        }
        firstIndex = -1;
        secondIndex = -1;
        timeLeft = 60; // รีเซ็ตเวลากลับไปที่ 60 วินาที
        timeLabel.setText("Time left: " + timeLeft + " seconds");
        timer.restart(); // เริ่มนับเวลาใหม่
    }

    private void showInstructions() {
        if (score == 0 && attempts == 0) {
            instructionLabel.setText("Click on two tiles to reveal their colors and find matching pairs!");
        } else {
            instructionLabel.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MatchingColorsGame();
            }
        });
    }
}
