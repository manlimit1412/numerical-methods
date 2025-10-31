package lab11;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ShootingGameThread extends JFrame {
    public ShootingGameThread() {
        setTitle("Shooting Game (Thread)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        add(new ShootPanel());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShootingGameThread().setVisible(true));
    }
}

class Circle {
    int x, y, r;
    boolean split;

    public Circle(int x, int y, int r, boolean split) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.split = split;
    }

    public boolean contains(int px, int py) {
        return Math.pow(px - x, 2) + Math.pow(py - y, 2) <= Math.pow(r, 2);
    }
}

class ShootPanel extends JPanel implements Runnable {
    private final Thread loop;
    private volatile boolean left, right, shooting, paused;
    private int playerX = 300, playerY;
    private final java.util.List<Point> bullets = new ArrayList<>();
    private final java.util.List<Circle> targets = new ArrayList<>();
    private int score = 0;
    private final Random rand = new Random();

    public ShootPanel() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) left = true;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = true;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) shooting = true;
                if (e.getKeyCode() == KeyEvent.VK_P) paused = !paused;
            }

            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) left = false;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = false;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) shooting = false;
            }
        });

        
        addRandomBigCircle();

        loop = new Thread(this, "ShootLoop");
        loop.setDaemon(true);
        loop.start();
    }

    
    private void addRandomBigCircle() {
        int w = 600, h = 500;
        int x = 100 + rand.nextInt(w - 200);
        int y = 60 + rand.nextInt(120);
        targets.add(new Circle(x, y, 40, false));
    }

    public void run() {
        long lastShot = 0;
        try {
            while (true) {
                if (!paused) {
                    int w = getWidth() == 0 ? 600 : getWidth(), h = getHeight() == 0 ? 500 : getHeight();
                    playerY = h - 40;

                    
                    if (left) playerX = Math.max(20, playerX - 6);
                    if (right) playerX = Math.min(w - 20, playerX + 6);

                    
                    long now = System.nanoTime();
                    if (shooting && now - lastShot > 200_000_000L) {
                        bullets.add(new Point(playerX, playerY - 20));
                        lastShot = now;
                    }

                    
                    for (int i = 0; i < bullets.size(); i++) {
                        Point p = bullets.get(i);
                        p.y -= 10;
                        if (p.y < 0) {
                            bullets.remove(i--);
                            continue;
                        }

                        
                        for (int j = 0; j < targets.size(); j++) {
                            Circle c = targets.get(j);
                            if (c.contains(p.x, p.y)) {
                                bullets.remove(i--);
                                score += 10;


                                if (!c.split) {
                                    targets.remove(j);
                                    for (int k = 0; k < 7; k++) {
                                        int offsetX = rand.nextInt(80) - 40;
                                        int offsetY = rand.nextInt(80) - 40;
                                        targets.add(new Circle(c.x + offsetX, c.y + offsetY, 12, true));
                                    }
                                } else {
                                    targets.remove(j);
                                }
                                break;
                            }
                        }
                    }
                    
                    if (targets.isEmpty()) {
                        addRandomBigCircle();
                    }

                    SwingUtilities.invokeLater(this::repaint);
                }
                Thread.sleep(20);
            }
        } catch (InterruptedException ignored) {}
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth(), h = getHeight();
        g.setColor(new Color(18, 18, 22));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(230, 230, 240));
        g.drawString("Score: " + score + "   [←→ move, SPACE shoot, P pause]", 12, 16);

        g.setColor(new Color(100, 180, 255));
        g.fillRect(playerX - 15, playerY - 10, 30, 10);

        for (Circle c : targets) {
            g.setColor(c.split ? new Color(255, 120, 120) : new Color(255, 210, 80));
            g.fillOval(c.x - c.r, c.y - c.r, c.r * 2, c.r * 2);
        }

        g.setColor(Color.YELLOW);
        for (Point p : bullets)
            g.fillOval(p.x - 3, p.y - 3, 6, 6);
    }
}
