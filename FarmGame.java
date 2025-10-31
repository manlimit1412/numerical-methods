import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class FarmGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame gf = new GameFrame();
            gf.setVisible(true);
        });
    }
}

/* -----------------------
   Main Frame + CardLayout
   ----------------------- */
class GameFrame extends JFrame {
    CardLayout cards = new CardLayout();
    JPanel mainPanel = new JPanel(cards);

    MenuPanel menu;
    HowToPlayPanel how;
    CharacterSelectPanel charSelect;
    Game gamePanel;

    public GameFrame() {
        setTitle("เกมปลูกผัก");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        menu = new MenuPanel(this);
        how = new HowToPlayPanel(this);
        charSelect = new CharacterSelectPanel(this);
        gamePanel = new Game(this);

        mainPanel.add(menu, "MENU");
        mainPanel.add(how, "HOW");
        mainPanel.add(charSelect, "CHAR");
        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);
        showMenu();
    }

    public void showMenu(){ cards.show(mainPanel, "MENU"); }
    public void showHow(){ cards.show(mainPanel, "HOW"); }
    public void showCharSelect(){ cards.show(mainPanel, "CHAR"); }
    public void startGame(boolean male){
        gamePanel.startNewGame(male);
        cards.show(mainPanel, "GAME");
        gamePanel.requestFocusInWindow();
    }
}

/* -----------------------
   Menu Panel
   ----------------------- */
class MenuPanel extends JPanel {
    GameFrame parent;
    public MenuPanel(GameFrame p){
        parent = p;
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        JLabel title = new JLabel("เกมปลูกผัก");
        title.setFont(new Font("Serif", Font.BOLD, 36));
        c.gridx=0; c.gridy=0; c.insets = new Insets(20,20,20,20);
        add(title, c);

        JButton play = new JButton("เล่นเกม");
        play.setPreferredSize(new Dimension(200,50));
        play.addActionListener(e -> parent.showCharSelect());
        c.gridy=1; add(play,c);

        JButton howto = new JButton("วิธีการเล่น");
        howto.setPreferredSize(new Dimension(200,50));
        howto.addActionListener(e -> parent.showHow());
        c.gridy=2; add(howto,c);

        JButton quit = new JButton("ออก");
        quit.setPreferredSize(new Dimension(200,50));
        quit.addActionListener(e -> System.exit(0));
        c.gridy=3; add(quit,c);
    }
}

/* -----------------------
   HowToPlay Panel
   ----------------------- */
class HowToPlayPanel extends JPanel {
    GameFrame parent;
    public HowToPlayPanel(GameFrame p){
        parent=p;
        setLayout(new BorderLayout());
        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setText(
            "วิธีการเล่น:\n" +
            "1. เดินด้วยลูกศรหรือ WASD\n" +
            "2. อยู่ใกล้แปลง คลิกเพื่อปลูกหรือเก็บเกี่ยว\n" +
            "3. ฤดูเปลี่ยนทุก 1 นาที: หนาว → เบอร์รี่เร็วขึ้น 5s, ข้าวช้าลง 3s\n" +
            "4. เงินครบ 100 จะเปลี่ยนแมพ, ครบ 150 จะจบเกม"
        );
        add(new JScrollPane(info), BorderLayout.CENTER);

        JPanel btm = new JPanel();
        JButton back = new JButton("กลับ");
        back.addActionListener(e -> parent.showMenu());
        btm.add(back);
        add(btm, BorderLayout.SOUTH);
    }
}

/* -----------------------
   Character Select Panel
   ----------------------- */
class CharacterSelectPanel extends JPanel {
    GameFrame parent;
    public CharacterSelectPanel(GameFrame p){
        parent = p;
        setLayout(new BorderLayout());
        JLabel title = new JLabel("เลือกตัวละคร", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new FlowLayout());

        // male preview
        JPanel malePanel = new JPanel(new BorderLayout());
        JLabel mLabel = new JLabel("ชาย", SwingConstants.CENTER);
        ImageIcon m1 = new ImageIcon(getClass().getResource("/res/P21.jpg"));
        JLabel mImg = new JLabel(m1);
        JButton mBtn = new JButton("เลือกชาย");
        mBtn.addActionListener(e -> parent.startGame(true));
        malePanel.add(mLabel, BorderLayout.NORTH);
        malePanel.add(mImg, BorderLayout.CENTER);
        malePanel.add(mBtn, BorderLayout.SOUTH);

        // female
        JPanel femalePanel = new JPanel(new BorderLayout());
        JLabel fLabel = new JLabel("หญิง", SwingConstants.CENTER);
        ImageIcon f1 = new ImageIcon(getClass().getResource("/res/P11.jpg"));
        JLabel fImg = new JLabel(f1);
        JButton fBtn = new JButton("เลือกหญิง");
        fBtn.addActionListener(e -> parent.startGame(false));
        femalePanel.add(fLabel, BorderLayout.NORTH);
        femalePanel.add(fImg, BorderLayout.CENTER);
        femalePanel.add(fBtn, BorderLayout.SOUTH);

        center.add(malePanel);
        center.add(femalePanel);

        add(center, BorderLayout.CENTER);

        JPanel btm = new JPanel();
        JButton back = new JButton("ย้อนกลับ");
        back.addActionListener(e -> parent.showMenu());
        btm.add(back);
        add(btm, BorderLayout.SOUTH);
    }
}

/* -----------------------
   Game Panel (หลัก)
   ----------------------- */
class Game extends JPanel implements ActionListener {
    GameFrame parent;
    javax.swing.Timer mainTimer; // tick 1s
    javax.swing.Timer seasonTimer; // tick 60s for season change
    MapData map;
    Player player;
    boolean maleSelected = true;
    int money = 0;
    int seeds = 3;
    Season season = Season.SUMMER;
    int mapIndex = 1;
    boolean gameOver = false;
    ImageIcon endingImage;

    JLabel infoLabel;

    public Game(GameFrame p){
        parent = p;
        setLayout(new BorderLayout());
        setFocusable(true);

        infoLabel = new JLabel("INFO");
        add(infoLabel, BorderLayout.NORTH);

        // center drawing area
        GameCanvas canvas = new GameCanvas(this);
        add(canvas, BorderLayout.CENTER);

        // bottom controls
        JPanel bottom = new JPanel();
        bottom.setLayout(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("กลับเมนู");
        back.addActionListener(e -> {
            stopAll();
            parent.showMenu();
        });
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);

        // timers
        mainTimer = new javax.swing.Timer(1000, e -> {
            tickSecond();
            canvas.repaint();
        });
        seasonTimer = new javax.swing.Timer(60000, e -> { // 60s
            toggleSeason();
            canvas.repaint();
        });

        // keyboard movement
        addKeyListener(new KeyAdapter(){
            public void keyPressed(KeyEvent e){
                if(gameOver) return;
                int key = e.getKeyCode();
                if(key==KeyEvent.VK_LEFT || key==KeyEvent.VK_A) player.move(-1,0,map);
                if(key==KeyEvent.VK_RIGHT|| key==KeyEvent.VK_D) player.move(1,0,map);
                if(key==KeyEvent.VK_UP   || key==KeyEvent.VK_W) player.move(0,-1,map);
                if(key==KeyEvent.VK_DOWN || key==KeyEvent.VK_S) player.move(0,1,map);
            }
        });

        // load ending image if any
        endingImage = new ImageIcon(getClass().getResource("/res/ending.jpg"));
    }

    public void startNewGame(boolean male){
        maleSelected = male;
        money = 0;
        seeds = 3;
        season = Season.SUMMER;
        mapIndex = 1;
        gameOver = false;
        player = new Player(maleSelected ? "male" : "female", 5,5);
        map = MapData.createMap(mapIndex);
        mainTimer.start();
        seasonTimer.start();
        requestFocusInWindow();
    }

    public void stopAll(){
        mainTimer.stop();
        seasonTimer.stop();
    }

    private void tickSecond(){
        if(gameOver) return;
        player.tickAnimation();
        map.updatePlants(1, season);

        // map switch condition
        if(mapIndex==1 && money>=100 && map.isPlayerNearMapSwitch(player)){
            mapIndex = 2;
            map = MapData.createMap(mapIndex);
            player.clampToMap(map);
        }

        // ending
        if(mapIndex==2 && money>=150){
            gameOver = true;
            mainTimer.stop();
            seasonTimer.stop();
            JOptionPane.showMessageDialog(this, "จบเกม! ขณะนี้จะแสดงหน้า Ending");
        }

        updateInfoLabel();
    }

    private void toggleSeason(){
        season = (season==Season.SUMMER) ? Season.WINTER : Season.SUMMER;
    }

    private void updateInfoLabel(){
        infoLabel.setText(String.format("Map:%d | Season:%s | เงิน: %d | เมล็ด: %d",
                mapIndex, season, money, seeds));
    }

    @Override
    public void actionPerformed(ActionEvent e) { }

    /* ----- inner class for rendering + mouse handling ----- */
    class GameCanvas extends JPanel {
        Game gp;
        public GameCanvas(Game g){
            gp = g;
            setPreferredSize(new Dimension(800,560));
            addMouseListener(new MouseAdapter(){
                public void mouseClicked(MouseEvent e){
                    if(gameOver) return;
                    Point p = e.getPoint();
                    Tile t = map.getTileAtPoint(p, getWidth(), getHeight());
                    if(t!=null){
                        if(player.isAdjacentTo(t)){
                            if(t.hasPlant()){
                                if(t.isReady()){
                                    Plant pl = t.harvest();
                                    money += pl.type.sellPrice;
                                    int gotSeeds = ThreadLocalRandom.current().nextInt(1,4);
                                    seeds += gotSeeds;
                                    JOptionPane.showMessageDialog(GameCanvas.this,
                                            "เก็บเกี่ยวได้: "+pl.type.name()+" ได้เงิน "+pl.type.sellPrice+" และได้เมล็ด "+gotSeeds);
                                } else {
                                    JOptionPane.showMessageDialog(GameCanvas.this, "พืชยังไม่โต");
                                }
                            } else {
                                if(seeds <= 0){
                                    JOptionPane.showMessageDialog(GameCanvas.this, "ไม่มีเมล็ดพอ");
                                    return;
                                }
                                String[] options = {"กะหล่ำปี","ข้าว","เบอร์รี่","ยกเลิก"};
                                int sel = JOptionPane.showOptionDialog(GameCanvas.this, "ปลูกอะไร?", "ปลูก",
                                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
                                if(sel==3 || sel==-1) return;
                                PlantType type = (sel==0) ? PlantType.CABBAGE : (sel==1) ? PlantType.RICE : PlantType.BERRY;
                                t.plant(new Plant(type, currentGrowthTime(type)));
                                seeds--;
                            }
                        } else {
                            JOptionPane.showMessageDialog(GameCanvas.this,
                                    "ต้องอยู่ใกล้แปลงก่อน (เดินเข้าไปใกล้ๆ แล้วคลิก)");
                        }
                    }
                    gp.requestFocusInWindow();
                    repaint();
                }
            });

            // repaint timer
            javax.swing.Timer rep = new javax.swing.Timer(1000/30, ev -> repaint());
            rep.start();
        }

        private int currentGrowthTime(PlantType t){
            int base = t.baseTime;
            if(season==Season.WINTER){
                if(t==PlantType.BERRY) base = Math.max(1, base - 5);
                if(t==PlantType.RICE) base = base + 3;
            }
            return base;
        }

        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            ImageIcon bg = map.getSeasonImage(season);
            if(bg!=null){
                g2.drawImage(bg.getImage(), 0, 0, getWidth(), getHeight(), null);
            } else {
                g2.setColor(season==Season.SUMMER ? new Color(180,220,180) : new Color(220,230,255));
                g2.fillRect(0,0,getWidth(),getHeight());
            }

            map.draw(g2, getWidth(), getHeight());
            ImageIcon pimg = player.getCurrentIcon();
            if(pimg!=null){
                Rectangle r = map.getTileRect(player.x, player.y, getWidth(), getHeight());
                int px = r.x + (r.width - 48)/2;
                int py = r.y + (r.height - 48);
                g2.drawImage(pimg.getImage(), px, py, 48,48,null);
            } else {
                Rectangle r = map.getTileRect(player.x, player.y, getWidth(), getHeight());
                g2.setColor(Color.MAGENTA);
                g2.fillOval(r.x + r.width/4, r.y + r.height/4, r.width/2, r.height/2);
            }

            if(gameOver){
                g2.setColor(new Color(0,0,0,180));
                g2.fillRect(0,0,getWidth(),getHeight());
                if(endingImage!=null){
                    int w = Math.min(600, getWidth()-100);
                    int h = Math.min(400, getHeight()-100);
                    g2.drawImage(endingImage.getImage(), (getWidth()-w)/2, (getHeight()-h)/2, w,h, null);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Serif", Font.BOLD, 36));
                    g2.drawString("THE END", getWidth()/2 - 80, getHeight()/2);
                }
            }
        }
    }
}

/* -----------------------
   Map / Tile / Plant / Player classes
   ----------------------- */

enum Season { SUMMER, WINTER }

class MapData {
    int cols = 10;
    int rows = 6;
    Tile[][] tiles;
    int mapIndex;
    ImageIcon imgSummer, imgWinter;

    int mapSwitchX = 0, mapSwitchY = 0;

    public MapData(int idx){
        mapIndex = idx;
        tiles = new Tile[cols][rows];
        for(int x=0;x<cols;x++)
            for(int y=0;y<rows;y++)
                tiles[x][y] = new Tile(x,y);
    }

    public static MapData createMap(int idx){
        MapData m = new MapData(idx);
        m.imgSummer = new ImageIcon(m.getClass().getResource(idx==1?"/res/M11.jpg":"/res/M21.jpg"));
        m.imgWinter = new ImageIcon(m.getClass().getResource(idx==1?"/res/M12.jpg":"/res/M22.jpg"));

        if(idx==1){
            int midY = m.rows/2;
            int startX = 2;
            for(int x=startX;x<startX+6 && x<m.cols;x++){
                m.tiles[x][midY].setIsFarm(true);
                m.tiles[x][midY].soilColor = new Color(120,85,60);
            }
            m.mapSwitchX = 1; m.mapSwitchY = 1;
        } else {
            int colStart = m.cols-6;
            for(int x=colStart;x<m.cols-1;x++){
                for(int y=1;y<m.rows-1;y++){
                    m.tiles[x][y].setIsFarm(true);
                    m.tiles[x][y].soilColor = new Color(210,140,70);
                }
            }
            m.mapSwitchX = 0; m.mapSwitchY = 0;
        }
        return m;
    }

    public ImageIcon getSeasonImage(Season s){
        return (s==Season.SUMMER)? imgSummer : imgWinter;
    }

    public void draw(Graphics2D g2, int w, int h){
        int tileW = w / cols;
        int tileH = h / rows;
        for(int x=0;x<cols;x++){
            for(int y=0;y<rows;y++){
                Tile t = tiles[x][y];
                int px = x*tileW;
                int py = y*tileH;
                if(t.isFarm){
                    g2.setColor(t.soilColor!=null? t.soilColor : new Color(140,100,70));
                    g2.fillRect(px+4, py+4, tileW-8, tileH-8);
                } else {
                    g2.setColor(new Color(100,180,100));
                    g2.fillRect(px+4, py+4, tileW-8, tileH-8);
                }
                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(px+4, py+4, tileW-8, tileH-8);

                if(t.plant!=null){
                    int stage = t.plant.stage;
                    String key = "/res/A"+t.plant.type.name().toLowerCase()+"_"+(stage+1)+".jpg";
                    ImageIcon pi = new ImageIcon(MapData.class.getResource(key));
                    if(pi!=null) g2.drawImage(pi.getImage(), px+8, py+8, tileW-16, tileH-16, null);
                }
            }
        }

        if(mapIndex==1){
            Tile ms = tiles[mapSwitchX][mapSwitchY];
            int px = ms.x * tileW, py = ms.y * tileH;
            g2.setColor(new Color(0,0,0,80));
            g2.fillRect(px+4, py+4, tileW-8, tileH-8);
            g2.setColor(Color.WHITE);
            g2.drawString("MapSwitch", px+8, py+20);
        }
    }

    public void updatePlants(int seconds, Season s){
        for(int x=0;x<cols;x++)
            for(int y=0;y<rows;y++)
                if(tiles[x][y].plant!=null)
                    tiles[x][y].plant.grow(seconds, s);
    }

    public Tile getTileAtPoint(Point p, int w, int h){
        int tileW = w / cols;
        int tileH = h / rows;
        int x = p.x / tileW;
        int y = p.y / tileH;
        if(x<0||x>=cols||y<0||y>=rows) return null;
        return tiles[x][y];
    }

    public Rectangle getTileRect(int tx, int ty, int w, int h){
        int tileW = w / cols, tileH = h / rows;
        return new Rectangle(tx*tileW, ty*tileH, tileW, tileH);
    }

    public boolean isPlayerNearMapSwitch(Player p){
        int dx = Math.abs(p.x - mapSwitchX);
        int dy = Math.abs(p.y - mapSwitchY);
        return (dx + dy) <= 1;
    }

    public void clampPlayer(Player p){
        p.x = Math.max(0, Math.min(cols-1, p.x));
        p.y = Math.max(0, Math.min(rows-1, p.y));
    }
}

/* Tile */
class Tile {
    int x,y;
    boolean isFarm = false;
    Color soilColor = null;
    Plant plant = null;

    public Tile(int x,int y){ this.x=x; this.y=y; }

    public void setIsFarm(boolean f){ isFarm = f; }
    public boolean hasPlant(){ return plant!=null; }
    public boolean isReady(){ return plant!=null && plant.isMature(); }

    public void plant(Plant p){ this.plant = p; }
    public Plant harvest(){ Plant tmp=plant; plant=null; return tmp; }
}

/* PlantType */
enum PlantType {
    CABBAGE(20,4), RICE(15,3), BERRY(30,6);
    int baseTime;
    int sellPrice;
    PlantType(int baseTime, int sellPrice){ this.baseTime = baseTime; this.sellPrice = sellPrice; }
}

/* Plant */
class Plant {
    PlantType type;
    int ageSeconds = 0;
    int growthTime;
    int stage = 0;

    public Plant(PlantType t, int growthTime){
        this.type = t;
        this.growthTime = Math.max(1, growthTime);
        this.ageSeconds = 0;
        this.stage = 0;
    }

    public void grow(int sec, Season s){
        ageSeconds += sec;
        int t = growthTime;
        if(ageSeconds >= t) stage = 2;
        else if(ageSeconds >= t*2/3) stage = 1;
        else stage = 0;
    }

    public boolean isMature(){ return ageSeconds >= growthTime; }
}

/* Player */
class Player {
    String gender;
    int x,y;
    int animFrame = 0;
    int animTick = 0;

    ImageIcon male1 = new ImageIcon(Player.class.getResource("/res/P21.jpg"));
    ImageIcon male2 = new ImageIcon(Player.class.getResource("/res/P22.jpg"));
    ImageIcon female1 = new ImageIcon(Player.class.getResource("/res/P11.jpg"));
    ImageIcon female2 = new ImageIcon(Player.class.getResource("/res/P12.jpg"));

    public Player(String g, int sx, int sy){
        gender = g;
        x = sx; y = sy;
    }

    public void move(int dx, int dy, MapData map){
        x += dx; y += dy; map.clampPlayer(this);
    }

    public void clampToMap(MapData map){ map.clampPlayer(this); }

    public void tickAnimation(){ animFrame = 1 - animFrame; }

    public ImageIcon getCurrentIcon(){
        if(gender.equals("male")) return (animFrame==0)? male1 : male2;
        else return (animFrame==0)? female1 : female2;
    }

    public boolean isAdjacentTo(Tile t){
        int dx = Math.abs(t.x - x);
        int dy = Math.abs(t.y - y);
        return (dx + dy) <= 1;
    }
}

/* -----------------------
   Simple Image Loader
   ----------------------- */
class ImageLoader {
    public static ImageIcon load(String path){
        try{
            return new ImageIcon(ImageLoader.class.getResource(path));
        }catch(Exception e){ return null; }
    }
}

/* -----------------------
   BufferedImage Placeholder
   ----------------------- */
class BufferedImagePlaceholder {
    private Image img;
    public BufferedImagePlaceholder(int w, int h, String txt){
        java.awt.image.BufferedImage bi = new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setColor(new Color(180,180,180));
        g2.fillRect(0,0,w,h);
        g2.setColor(Color.BLACK);
        g2.drawRect(0,0,w-1,h-1);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        FontMetrics fm = g2.getFontMetrics();
        int sw = fm.stringWidth(txt);
        g2.drawString(txt, (w-sw)/2, h/2);
        g2.dispose();
        img = bi;
    }
    public Image getImage(){ return img; }
}
