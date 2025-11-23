import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    private final int WIDTH = 800;
    private final int HEIGHT = 600;
    private final int UNIT_SIZE = 25;
    private final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private final int DELAY = 100;

    private final ArrayList<Point> snake = new ArrayList<>();
    private Point food;
    private char direction = 'R';
    private boolean running = false;
    private boolean paused = false;
    private Timer timer;
    private int score = 0;

    public SnakeGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        startGame();
    }

    public void startGame() {
        snake.clear();
        snake.add(new Point(UNIT_SIZE * 3, UNIT_SIZE));
        snake.add(new Point(UNIT_SIZE * 2, UNIT_SIZE));
        snake.add(new Point(UNIT_SIZE, UNIT_SIZE));
        direction = 'R';
        score = 0;
        spawnFood();
        running = true;
        paused = false;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void spawnFood() {
        Random random = new Random();
        int x = random.nextInt(WIDTH / UNIT_SIZE) * UNIT_SIZE;
        int y = random.nextInt(HEIGHT / UNIT_SIZE) * UNIT_SIZE;
        food = new Point(x, y);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            //here it create the food for snake
            g.setColor(Color.RED);
            g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

            // here it create the snake
            for (int i = 0; i < snake.size(); i++) {
                if (i == 0)
                    g.setColor(Color.PINK);
                else
                    g.setColor(Color.YELLOW);
                Point p = snake.get(i);
                g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
            }

            // here it create the score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + score, 10, 20);

            // here it create the pause message if paused
            if (paused) {
                g.setColor(Color.YELLOW);
                g.setFont(new Font("Arial", Font.BOLD, 30));
                g.drawString("PAUSED", WIDTH / 2 - 60, HEIGHT / 2);
            }
        } else {
            gameOver(g);
        }
    }

    public void move() {
        Point head = snake.get(0);
        Point newHead = new Point(head);

        switch (direction) {
            case 'U': newHead.y -= UNIT_SIZE; break;
            case 'D': newHead.y += UNIT_SIZE; break;
            case 'L': newHead.x -= UNIT_SIZE; break;
            case 'R': newHead.x += UNIT_SIZE; break;
        }

        snake.add(0, newHead);
        if (newHead.equals(food)) {
            score++;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    public void checkCollision() {
        Point head = snake.get(0);

        // here it check the wall collisions
        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT)
            running = false;

       
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                running = false;
                break;
            }
        }

        if (!running)
            timer.stop();
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("Game Over", WIDTH / 2 - 150, HEIGHT / 2 - 50);

        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Score: " + score, WIDTH / 2 - 60, HEIGHT / 2);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            move();
            checkCollision();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                if (direction != 'R') direction = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') direction = 'R';
                break;
            case KeyEvent.VK_UP:
                if (direction != 'D') direction = 'U';
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') direction = 'D';
                break;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    // here it create the play game button
    public void playGame() {
        if (!running) {
            startGame();
        }
    }

    // here it create the pause game button
    public void pauseGame() {
        if (running) {
            if (paused) {
                timer.start();
                paused = false;
            } else {
                timer.stop();
                paused = true;
            }
        }
    }

    // here it create the restart game button
    public void restartGame() {
        if (timer != null) {
            timer.stop();
        }
        paused = false;
        startGame();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Snake and Point Game");
        SnakeGame gamePanel = new SnakeGame();
        
        // here it create the footer panel for buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        footerPanel.setBackground(Color.DARK_GRAY);
        footerPanel.setPreferredSize(new Dimension(800, 50));
        
        // here it create the buttons
        JButton playButton = new JButton("Play");
        JButton pauseButton = new JButton("Pause");
        JButton restartButton = new JButton("Restart");
        
        // here it style the buttons
        playButton.setPreferredSize(new Dimension(80, 30));
        pauseButton.setPreferredSize(new Dimension(80, 30));
        restartButton.setPreferredSize(new Dimension(80, 30));
        
            // here it make the buttons not focusable so they don't steal focus from game panel
        playButton.setFocusable(false);
        pauseButton.setFocusable(false);
        restartButton.setFocusable(false);
        
        // here it add the button actions
        playButton.addActionListener(e -> {
            // gamePanel.playGame();
            gamePanel.requestFocusInWindow(); // Return focus to game panel
        });
        pauseButton.addActionListener(e -> {
            gamePanel.pauseGame();
            gamePanel.requestFocusInWindow(); // Return focus to game panel
        });
        restartButton.addActionListener(e -> {
            gamePanel.restartGame();
            gamePanel.requestFocusInWindow(); // Return focus to game panel
        });
        
        // here it add the buttons to footer
        // footerPanel.add(playButton);
        footerPanel.add(pauseButton);
        footerPanel.add(restartButton);
        
        // here it setup the frame layout
        frame.setLayout(new BorderLayout());
        frame.add(gamePanel, BorderLayout.CENTER);
        frame.add(footerPanel, BorderLayout.SOUTH);
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        // here it ensure the game panel has focus for keyboard controls
        gamePanel.requestFocusInWindow();
    }
}