package snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

public class SnakeGame extends JFrame {
    
    public SnakeGame() {
        initUI();
    }
    
    private void initUI() {
        add(new GamePanel());
        
        
        setTitle("Snake Game - Điện toán di động");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack(); 
        setLocationRelativeTo(null); 
    }
    
    public static void main(String[] args) {
        
        EventQueue.invokeLater(() -> {
            JFrame frame = new SnakeGame();
            frame.setVisible(true);
        });
    }
}


class GamePanel extends JPanel implements ActionListener {
    
    // Kích thước game
    private static final int BOARD_WIDTH = 600;
    private static final int BOARD_HEIGHT = 600;
    private static final int UNIT_SIZE = 25; // kích thước 1 ô
    private static final int GAME_UNITS = (BOARD_WIDTH * BOARD_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private static final int DELAY = 140; // tốc độ game (ms)
    
    // Mảng lưu tọa độ rắn
    private final int[] x = new int[GAME_UNITS];
    private final int[] y = new int[GAME_UNITS];
    
    // Số đoạn thân rắn
    private int bodyParts = 3;
    
    // Số táo đã ăn
    private int applesEaten = 0;
    
    // Tọa độ táo
    private int appleX;
    private int appleY;
    
    // Hướng di chuyển
    private char direction = 'R'; // R: phải, L: trái, U: lên, D: xuống
    private boolean running = false;
    
    // Timer cho game loop
    private Timer timer;
    private Random random;
    
    // Màu sắc
    private Color snakeColor = new Color(45, 180, 0); // xanh lá
    private Color snakeHeadColor = new Color(0, 150, 0); // xanh đậm
    private Color appleColor = Color.RED;
    private Color backgroundColor = new Color(30, 30, 30); // xám đen
    
    public GamePanel() {
        random = new Random();
        initPanel();
        initKeyBindings();
        startGame();
    }
    
    private void initPanel() {
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setBackground(backgroundColor);
        setFocusable(true);
    }
    
    private void initKeyBindings() {
        // nói với điều khiển của máy tính ( mũi tên )
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch(e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        if (direction != 'R') {
                            direction = 'L';
                        }
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (direction != 'L') {
                            direction = 'R';
}
                        break;
                    case KeyEvent.VK_UP:
                        if (direction != 'D') {
                            direction = 'U';
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if (direction != 'U') {
                            direction = 'D';
                        }
                        break;
                    case KeyEvent.VK_SPACE:
                        if (!running) {
                            resetGame();
                        }
                        break;
                    case KeyEvent.VK_ENTER:
                        if (!running) {
                            resetGame();
                        }
                        break;
                }
            }
        });
    }
    
    private void startGame() {
        // Tạo táo đầu tiên
        newApple();
        
        // Bắt đầu game
        running = true;
        
        // Khởi tạo timer
        timer = new Timer(DELAY, this);
        timer.start();
    }
    
    private void resetGame() {
        // Reset các giá trị
        bodyParts = 3;
        applesEaten = 0;
        direction = 'R';
        
        // Reset mảng tọa độ
        for (int i = 0; i < bodyParts; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        
        // Tạo táo mới
        newApple();
        
        // Chạy lại game
        running = true;
        timer.start();
        
        // Vẽ lại
        repaint();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }
    
    private void move() {
        // Di chuyển thân
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        
        // Di chuyển đầu theo hướng
        switch(direction) {
            case 'U': // lên
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D': // xuống
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L': // trái
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R': // phải
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
        
        // Kiểm tra biên (cho phép đi xuyên tường)
        if (x[0] < 0) {
            x[0] = BOARD_WIDTH - UNIT_SIZE;
        }
        if (x[0] >= BOARD_WIDTH) {
            x[0] = 0;
        }
        if (y[0] < 0) {
            y[0] = BOARD_HEIGHT - UNIT_SIZE;
        }
        if (y[0] >= BOARD_HEIGHT) {
            y[0] = 0;
        }
    }
    
    private void newApple() {
        // Tạo tọa độ ngẫu nhiên cho táo
        appleX = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
appleY = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
        
        // Đảm bảo táo không nằm trên thân rắn
        for (int i = 0; i < bodyParts; i++) {
            if (x[i] == appleX && y[i] == appleY) {
                // Nếu trùng, tạo lại
                appleX = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
                appleY = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
                i = -1; // reset vòng lặp
            }
        }
    }
    
    private void checkApple() {
        // Kiểm tra nếu đầu rắn chạm táo
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }
    
    private void checkCollisions() {
        // Kiểm tra đầu chạm thân
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false; // game over
                timer.stop();
                break;
            }
        }
        
        // Kiểm tra nếu rắn quá dài (không cần thiết vì đã xử lý xuyên tường)
        // if (x[0] < 0 || x[0] >= BOARD_WIDTH || y[0] < 0 || y[0] >= BOARD_HEIGHT) {
        //     running = false;
        //     timer.stop();
        // }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    private void draw(Graphics g) {
        // Vẽ lưới ô (tùy chọn, để dễ nhìn)
        g.setColor(new Color(50, 50, 50));
        for (int i = 0; i < BOARD_WIDTH / UNIT_SIZE; i++) {
            g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, BOARD_HEIGHT);
            g.drawLine(0, i * UNIT_SIZE, BOARD_WIDTH, i * UNIT_SIZE);
        }
        
        // Vẽ táo
        g.setColor(appleColor);
        g.fillOval(appleX + 2, appleY + 2, UNIT_SIZE - 4, UNIT_SIZE - 4);
        
        // Vẽ rắn
        for (int i = 0; i < bodyParts; i++) {
            if (i == 0) {
                // Vẽ đầu rắn
                g.setColor(snakeHeadColor);
                g.fillRect(x[0], y[0], UNIT_SIZE, UNIT_SIZE);
                
                // Vẽ mắt
                g.setColor(Color.WHITE);
                switch(direction) {
                    case 'R':
                        g.fillOval(x[0] + 15, y[0] + 5, 5, 5);
                        g.fillOval(x[0] + 15, y[0] + 15, 5, 5);
                        break;
                    case 'L':
                        g.fillOval(x[0] + 5, y[0] + 5, 5, 5);
                        g.fillOval(x[0] + 5, y[0] + 15, 5, 5);
                        break;
                    case 'U':
                        g.fillOval(x[0] + 5, y[0] + 5, 5, 5);
                        g.fillOval(x[0] + 15, y[0] + 5, 5, 5);
                        break;
                    case 'D':
                        g.fillOval(x[0] + 5, y[0] + 15, 5, 5);
g.fillOval(x[0] + 15, y[0] + 15, 5, 5);
                        break;
                }
            } else {
                // Vẽ thân rắn
                g.setColor(snakeColor);
                g.fillRect(x[i] + 2, y[i] + 2, UNIT_SIZE - 4, UNIT_SIZE - 4);
            }
        }
        
        // Vẽ thông tin game
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        
        // Điểm số
        g.drawString("Điểm: " + applesEaten, 10, 30);
        
        // Độ dài
        g.drawString("Dài: " + bodyParts, 10, 60);
        
        // Hướng dẫn
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Dùng phím mũi tên để di chuyển", BOARD_WIDTH - 250, 30);
        g.drawString("Space/Enter: Chơi lại", BOARD_WIDTH - 250, 50);
        
        // Vẽ màn hình Game Over
        if (!running && bodyParts > 0) {
            drawGameOver(g);
        }
    }
    
    private void drawGameOver(Graphics g) {
        // Vẽ màn hình game over
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics = getFontMetrics(g.getFont());
        String gameOver = "GAME OVER";
        g.drawString(gameOver, (BOARD_WIDTH - metrics.stringWidth(gameOver)) / 2, BOARD_HEIGHT / 2 - 50);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        String score = "Điểm: " + applesEaten;
        metrics = getFontMetrics(g.getFont());
        g.drawString(score, (BOARD_WIDTH - metrics.stringWidth(score)) / 2, BOARD_HEIGHT / 2);
        
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        String restart = "Nhấn SPACE hoặc ENTER để chơi lại";
        metrics = getFontMetrics(g.getFont());
        g.drawString(restart, (BOARD_WIDTH - metrics.stringWidth(restart)) / 2, BOARD_HEIGHT / 2 + 50);
    }
}
