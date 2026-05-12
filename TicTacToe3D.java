import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TicTacToe3D extends JFrame {
    static final int N = 3;
    enum Mark { EMPTY, X, O, STAR, DIAMOND, HEART, BLOCK }

    static final Color C_X       = new Color(255, 110, 110);
    static final Color C_O       = new Color(120, 170, 255);
    static final Color C_STAR    = new Color(255, 220, 90);
    static final Color C_DIAMOND = new Color(200, 130, 255);
    static final Color C_HEART   = new Color(255, 150, 190);
    static final Color C_BLOCK   = new Color(160, 160, 170);
    static final Color C_GOLD    = new Color(255, 215, 100);
    static final Color C_INFO    = new Color(210, 215, 225);
    static final Color C_DIM     = new Color(150, 160, 175);
    static final Color C_CYAN    = new Color(120, 230, 230);

    Mark[][][] board = new Mark[N][N][N];
    Mark current = Mark.X;
    int scoreX = 0, scoreO = 0;
    boolean gameOver = false;
    boolean extraTurn = false;

    CellButton[][][] btns = new CellButton[N][N][N];
    JLabel status, score;
    JTextPane log;
    IsoPanel iso;

    static final List<int[][]> LINES = generateLines();

    public TicTacToe3D() {
        super("Cubo Magico - Tic Tac Toe 3D");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initBoard();
        initUI();
        pack();
        setLocationRelativeTo(null);
        printWelcome();
    }

    void printWelcome() {
        logLine("═══════════════════════════", C_CYAN, true, 12);
        logLine("   CUBO MAGICO 3D", C_GOLD, true, 14);
        logLine("   Tic Tac Toe 3D", new Color(220, 200, 255), true, 11);
        logLine("═══════════════════════════", C_CYAN, true, 12);
        logLine("", C_INFO, false, 11);
        logLine("Como jogar:", C_INFO, true, 11);
        logLine("  ▸ 3 X ou 3 O em linha = VITORIA", C_INFO, false, 11);
        logLine("  ▸ 2 marcas + especial = pontos", C_INFO, false, 11);
        logLine("", C_INFO, false, 11);
        logLine("Especiais:", C_INFO, true, 11);
        logLine("  ★ Estrela   +2 pts", C_STAR, false, 11);
        logLine("  ◆ Diamante  +5 pts", C_DIAMOND, false, 11);
        logLine("  ♥ Coracao   +3 pts + jogada extra", C_HEART, false, 11);
        logLine("", C_INFO, false, 11);
        logLine("─── COMECA O JOGO ───", C_DIM, true, 11);
        logLine("", C_INFO, false, 11);
    }

    void initBoard() {
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++)
                for (int z = 0; z < N; z++)
                    board[x][y][z] = Mark.EMPTY;

        Random r = new Random();
        List<int[]> pos = new ArrayList<>();
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++)
                for (int z = 0; z < N; z++)
                    pos.add(new int[]{x, y, z});
        Collections.shuffle(pos, r);

        Mark[] sp = { Mark.STAR, Mark.STAR, Mark.STAR,
                      Mark.DIAMOND, Mark.DIAMOND,
                      Mark.HEART, Mark.HEART };
        for (int i = 0; i < sp.length; i++) {
            int[] p = pos.get(i);
            board[p[0]][p[1]][p[2]] = sp[i];
        }
    }

    void initUI() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(30, 30, 40));

        JPanel center = new JPanel(new GridLayout(1, N, 15, 0));
        center.setBackground(new Color(30, 30, 40));
        center.setBorder(new EmptyBorder(12, 12, 12, 12));

        for (int z = 0; z < N; z++) {
            JPanel layer = new JPanel(new BorderLayout());
            layer.setBackground(new Color(30, 30, 40));
            TitledBorder tb = BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(120, 120, 140), 1),
                    "Camada Z = " + (z + 1));
            tb.setTitleColor(Color.WHITE);
            layer.setBorder(tb);

            JPanel grid = new JPanel(new GridLayout(N, N, 4, 4));
            grid.setBackground(new Color(45, 45, 60));
            grid.setBorder(new EmptyBorder(6, 6, 6, 6));
            for (int y = N - 1; y >= 0; y--) {
                for (int x = 0; x < N; x++) {
                    CellButton b = new CellButton(x, y, z);
                    btns[x][y][z] = b;
                    grid.add(b);
                }
            }
            layer.add(grid, BorderLayout.CENTER);
            center.add(layer);
        }
        add(center, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(12, 0, 12, 12));
        side.setBackground(new Color(30, 30, 40));
        side.setPreferredSize(new Dimension(360, 100));

        status = new JLabel("Vez: JOGADOR X");
        status.setFont(new Font("SansSerif", Font.BOLD, 17));
        status.setForeground(Color.WHITE);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(status);
        side.add(Box.createVerticalStrut(6));

        score = new JLabel("X: 0   |   O: 0");
        score.setFont(new Font("SansSerif", Font.PLAIN, 14));
        score.setForeground(new Color(220, 220, 220));
        score.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(score);
        side.add(Box.createVerticalStrut(12));

        iso = new IsoPanel();
        iso.setPreferredSize(new Dimension(330, 330));
        iso.setMaximumSize(new Dimension(330, 330));
        iso.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(iso);
        side.add(Box.createVerticalStrut(10));

        log = new JTextPane();
        log.setEditable(false);
        log.setBackground(new Color(18, 18, 26));
        log.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane sp = new JScrollPane(log);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setPreferredSize(new Dimension(330, 200));
        sp.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 140)));
        side.add(sp);
        side.add(Box.createVerticalStrut(8));

        JButton reset = new JButton("Novo Jogo");
        reset.setAlignmentX(Component.LEFT_ALIGNMENT);
        reset.addActionListener(e -> reset());
        side.add(reset);

        add(side, BorderLayout.EAST);
        refresh();
    }

    void reset() {
        scoreX = scoreO = 0;
        current = Mark.X;
        gameOver = false;
        extraTurn = false;
        log.setText("");
        initBoard();
        logLine("✦ NOVO JOGO ✦", C_GOLD, true, 13);
        logLine("", C_INFO, false, 11);
        refresh();
    }

    void logLine(String text, Color color, boolean bold, int size) {
        StyledDocument doc = log.getStyledDocument();
        SimpleAttributeSet s = new SimpleAttributeSet();
        StyleConstants.setForeground(s, color);
        StyleConstants.setBold(s, bold);
        StyleConstants.setFontSize(s, size);
        StyleConstants.setFontFamily(s, "Monospaced");
        try {
            doc.insertString(doc.getLength(), text + "\n", s);
        } catch (BadLocationException ignored) {}
        log.setCaretPosition(doc.getLength());
    }

    void logMove(Mark p, int x, int y, int z) {
        Color c = (p == Mark.X) ? C_X : C_O;
        String name = (p == Mark.X) ? "X" : "O";
        logLine("▶ " + name + "  em  (" + (x + 1) + ", " + (y + 1) + ", " + (z + 1) + ")", c, true, 12);
    }

    void logCombo(String label, int pts, Color color, String symbol) {
        logLine("   ✦ COMBO " + symbol + " " + label + "   +" + pts + " pts", color, true, 12);
    }

    void logExtra(String name) {
        logLine("   ⚡ Jogada extra para " + name + "!", C_HEART, true, 12);
    }

    void logVictory(String name, Color c) {
        logLine("", C_INFO, false, 11);
        logLine("═══════════════════════════", C_GOLD, true, 12);
        logLine("   ✦ " + name + " VENCEU! ✦", c, true, 16);
        logLine("   3 em linha!", c, true, 12);
        logLine("═══════════════════════════", C_GOLD, true, 12);
    }

    void logPointsEnd(String message, Color c) {
        logLine("", C_INFO, false, 11);
        logLine("─── FIM DE JOGO ───", C_DIM, true, 12);
        logLine("   " + message, c, true, 14);
        logLine("   Final: X = " + scoreX + "   O = " + scoreO, C_INFO, true, 11);
    }

    void play(int x, int y, int z) {
        if (gameOver) return;
        if (board[x][y][z] != Mark.EMPTY) return;

        board[x][y][z] = current;
        String name = (current == Mark.X) ? "X" : "O";
        logMove(current, x, y, z);

        if (checkVictory(current)) {
            Color c = (current == Mark.X) ? C_X : C_O;
            logVictory(name, c);
            gameOver = true;
            refresh();
            JOptionPane.showMessageDialog(this,
                    "JOGADOR " + name + " venceu por linha!\n"
                            + "Pontuacao final - X: " + scoreX + " | O: " + scoreO,
                    "Vitoria!", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        scoreSpecials(x, y, z);

        if (boardFull()) {
            gameOver = true;
            String winner; Color c;
            if (scoreX > scoreO) { winner = "X venceu por pontos!"; c = C_X; }
            else if (scoreO > scoreX) { winner = "O venceu por pontos!"; c = C_O; }
            else { winner = "Empate!"; c = C_GOLD; }
            logPointsEnd(winner, c);
            refresh();
            JOptionPane.showMessageDialog(this,
                    "FIM DE JOGO!\n" + winner + "\nX: " + scoreX + " | O: " + scoreO,
                    "Fim", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (extraTurn) {
            logExtra(name);
            extraTurn = false;
        } else {
            current = (current == Mark.X) ? Mark.O : Mark.X;
        }
        refresh();
    }

    void scoreSpecials(int px, int py, int pz) {
        int gained = 0;
        boolean heart = false;
        Set<String> consumed = new LinkedHashSet<>();

        for (int[][] line : LINES) {
            boolean hit = false;
            for (int[] c : line) if (c[0] == px && c[1] == py && c[2] == pz) { hit = true; break; }
            if (!hit) continue;

            int countMine = 0;
            int special = -1;
            int[] specialPos = null;
            boolean blocked = false;

            for (int[] c : line) {
                Mark m = board[c[0]][c[1]][c[2]];
                if (m == current) {
                    countMine++;
                } else if (m == Mark.STAR || m == Mark.DIAMOND || m == Mark.HEART) {
                    if (special != -1) { blocked = true; break; }
                    special = (m == Mark.STAR) ? 0 : (m == Mark.DIAMOND) ? 1 : 2;
                    specialPos = c;
                } else {
                    blocked = true; break;
                }
            }
            if (blocked) continue;
            if (countMine == 2 && special != -1) {
                int pts = 0;
                String label = "";
                String sym = "";
                Color col = C_GOLD;
                switch (special) {
                    case 0: pts = 2; label = "Estrela";  sym = "★"; col = C_STAR;    break;
                    case 1: pts = 5; label = "Diamante"; sym = "◆"; col = C_DIAMOND; break;
                    case 2: pts = 3; label = "Coracao";  sym = "♥"; col = C_HEART; heart = true; break;
                }
                gained += pts;
                logCombo(label, pts, col, sym);
                consumed.add(specialPos[0] + "," + specialPos[1] + "," + specialPos[2]);
            }
        }

        for (String k : consumed) {
            String[] parts = k.split(",");
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            int c = Integer.parseInt(parts[2]);
            board[a][b][c] = Mark.BLOCK;
        }

        if (gained > 0) {
            if (current == Mark.X) scoreX += gained;
            else scoreO += gained;
            if (heart) extraTurn = true;
        }
    }

    boolean checkVictory(Mark p) {
        for (int[][] line : LINES) {
            boolean all = true;
            for (int[] c : line) if (board[c[0]][c[1]][c[2]] != p) { all = false; break; }
            if (all) return true;
        }
        return false;
    }

    boolean boardFull() {
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++)
                for (int z = 0; z < N; z++)
                    if (board[x][y][z] == Mark.EMPTY) return false;
        return true;
    }

    void refresh() {
        for (int x = 0; x < N; x++)
            for (int y = 0; y < N; y++)
                for (int z = 0; z < N; z++)
                    btns[x][y][z].repaint();
        status.setText("Vez: JOGADOR " + (current == Mark.X ? "X" : "O") + (gameOver ? "  (FIM)" : ""));
        status.setForeground(current == Mark.X ? C_X : C_O);
        score.setText("X: " + scoreX + "   |   O: " + scoreO);
        iso.repaint();
    }

    static List<int[][]> generateLines() {
        List<int[][]> ls = new ArrayList<>();
        for (int a = 0; a < N; a++) for (int b = 0; b < N; b++) {
            int[][] lx = new int[N][3], ly = new int[N][3], lz = new int[N][3];
            for (int i = 0; i < N; i++) {
                lx[i] = new int[]{i, a, b};
                ly[i] = new int[]{a, i, b};
                lz[i] = new int[]{a, b, i};
            }
            ls.add(lx); ls.add(ly); ls.add(lz);
        }
        for (int k = 0; k < N; k++) {
            int[][] d1 = new int[N][3], d2 = new int[N][3];
            int[][] d3 = new int[N][3], d4 = new int[N][3];
            int[][] d5 = new int[N][3], d6 = new int[N][3];
            for (int i = 0; i < N; i++) {
                d1[i] = new int[]{i, i, k};
                d2[i] = new int[]{i, N - 1 - i, k};
                d3[i] = new int[]{i, k, i};
                d4[i] = new int[]{i, k, N - 1 - i};
                d5[i] = new int[]{k, i, i};
                d6[i] = new int[]{k, i, N - 1 - i};
            }
            ls.add(d1); ls.add(d2); ls.add(d3); ls.add(d4); ls.add(d5); ls.add(d6);
        }
        int[][] m1 = new int[N][3], m2 = new int[N][3], m3 = new int[N][3], m4 = new int[N][3];
        for (int i = 0; i < N; i++) {
            m1[i] = new int[]{i, i, i};
            m2[i] = new int[]{i, i, N - 1 - i};
            m3[i] = new int[]{i, N - 1 - i, i};
            m4[i] = new int[]{N - 1 - i, i, i};
        }
        ls.add(m1); ls.add(m2); ls.add(m3); ls.add(m4);
        return ls;
    }

    class CellButton extends JComponent {
        final int x, y, z;
        boolean hover = false;

        CellButton(int x, int y, int z) {
            this.x = x; this.y = y; this.z = z;
            setPreferredSize(new Dimension(78, 78));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { play(x, y, z); }
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Mark m = board[x][y][z];

            Color bg;
            switch (m) {
                case X:       bg = C_X; break;
                case O:       bg = C_O; break;
                case STAR:    bg = C_STAR; break;
                case DIAMOND: bg = C_DIAMOND; break;
                case HEART:   bg = C_HEART; break;
                case BLOCK:   bg = new Color(90, 90, 90); break;
                default:      bg = hover ? new Color(245, 245, 250) : new Color(225, 225, 235);
            }
            g2.setColor(bg);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 14, 14);
            g2.setColor(new Color(20, 20, 30));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(2, 2, w - 4, h - 4, 14, 14);

            String s = "";
            switch (m) {
                case X:       s = "X"; break;
                case O:       s = "O"; break;
                case STAR:    s = "★"; break;
                case DIAMOND: s = "◆"; break;
                case HEART:   s = "♥"; break;
                case BLOCK:   s = "✕"; break;
                default:
            }
            if (!s.isEmpty()) {
                g2.setColor(m == Mark.STAR ? new Color(80, 60, 0) : Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 36));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(s);
                int th = fm.getAscent();
                g2.drawString(s, (w - tw) / 2, (h + th) / 2 - 6);
            }
            g2.dispose();
        }
    }

    class IsoPanel extends JPanel {
        double yaw = Math.toRadians(35);
        double pitch = Math.toRadians(-22);
        double scale = 34;
        int lastX, lastY;

        IsoPanel() {
            setBackground(new Color(20, 20, 28));
            MouseAdapter ma = new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    lastX = e.getX(); lastY = e.getY();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
                public void mouseReleased(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                }
                public void mouseDragged(MouseEvent e) {
                    yaw += (e.getX() - lastX) * 0.012;
                    pitch -= (e.getY() - lastY) * 0.012;
                    pitch = Math.max(-Math.PI / 2 + 0.05, Math.min(Math.PI / 2 - 0.05, pitch));
                    lastX = e.getX(); lastY = e.getY();
                    repaint();
                }
                public void mouseWheelMoved(MouseWheelEvent e) {
                    scale -= e.getWheelRotation() * 2.5;
                    scale = Math.max(14, Math.min(80, scale));
                    repaint();
                }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
            addMouseWheelListener(ma);
        }

        double[] rotate(double x, double y, double z) {
            double cyA = Math.cos(yaw), syA = Math.sin(yaw);
            double x1 = x * cyA + z * syA;
            double z1 = -x * syA + z * cyA;
            double cp = Math.cos(pitch), sp = Math.sin(pitch);
            double y2 = y * cp - z1 * sp;
            double z2 = y * sp + z1 * cp;
            return new double[]{x1, y2, z2};
        }

        int[] proj(double x, double y, double z, int cx, int cy) {
            double[] r = rotate(x, y, z);
            return new int[]{(int) (cx + r[0] * scale), (int) (cy + r[1] * scale)};
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(20, 20, 28));
            g2.fillRect(0, 0, w, h);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("Arrasta = rodar  |  Roda do rato = zoom", 8, 14);

            int cx = w / 2;
            int cy = h / 2 + 12;
            double sz = 0.44;

            g2.setColor(new Color(70, 70, 95));
            g2.setStroke(new BasicStroke(1f));
            for (int x = 0; x < N; x++)
                for (int y = 0; y < N; y++)
                    for (int z = 0; z < N; z++)
                        if (board[x][y][z] == Mark.EMPTY)
                            drawWireframe(g2, x - 1, y - 1, z - 1, sz, cx, cy);

            List<int[]> cubes = new ArrayList<>();
            for (int x = 0; x < N; x++)
                for (int y = 0; y < N; y++)
                    for (int z = 0; z < N; z++)
                        if (board[x][y][z] != Mark.EMPTY)
                            cubes.add(new int[]{x, y, z});

            cubes.sort((a, b) -> {
                double[] ra = rotate(a[0] - 1, a[1] - 1, a[2] - 1);
                double[] rb = rotate(b[0] - 1, b[1] - 1, b[2] - 1);
                return Double.compare(rb[2], ra[2]);
            });

            for (int[] c : cubes) drawSolidCube(g2, c[0], c[1], c[2], sz, cx, cy);

            int legendY = h - 70;
            g2.setColor(new Color(220, 220, 230));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString("X / O = jogadores", 8, legendY);
            g2.drawString("★ Estrela  ◆ Diamante  ♥ Coracao", 8, legendY + 14);
            g2.drawString("✕ = especial ja usado", 8, legendY + 28);
            g2.dispose();
        }

        void drawWireframe(Graphics2D g2, double bx, double by, double bz, double sz, int cx, int cy) {
            int[][] edges = {{0,1},{1,3},{3,2},{2,0},{4,5},{5,7},{7,6},{6,4},{0,4},{1,5},{2,6},{3,7}};
            int[][] verts = new int[8][];
            int i = 0;
            for (int dz = 0; dz < 2; dz++)
                for (int dy = 0; dy < 2; dy++)
                    for (int dx = 0; dx < 2; dx++) {
                        verts[i++] = proj(bx + (dx == 0 ? -sz : sz),
                                          by + (dy == 0 ? -sz : sz),
                                          bz + (dz == 0 ? -sz : sz), cx, cy);
                    }
            for (int[] e : edges) {
                g2.drawLine(verts[e[0]][0], verts[e[0]][1], verts[e[1]][0], verts[e[1]][1]);
            }
        }

        void drawSolidCube(Graphics2D g2, int gx, int gy, int gz, double sz, int cx, int cy) {
            Mark m = board[gx][gy][gz];
            Color base;
            switch (m) {
                case X:       base = C_X; break;
                case O:       base = C_O; break;
                case STAR:    base = C_STAR; break;
                case DIAMOND: base = C_DIAMOND; break;
                case HEART:   base = C_HEART; break;
                case BLOCK:   base = C_BLOCK; break;
                default:      return;
            }
            double bx = gx - 1, by = gy - 1, bz = gz - 1;
            double[][] rv = new double[8][];
            int[][] pv = new int[8][];
            int i = 0;
            for (int dz = 0; dz < 2; dz++)
                for (int dy = 0; dy < 2; dy++)
                    for (int dx = 0; dx < 2; dx++) {
                        double xx = bx + (dx == 0 ? -sz : sz);
                        double yy = by + (dy == 0 ? -sz : sz);
                        double zz = bz + (dz == 0 ? -sz : sz);
                        rv[i] = rotate(xx, yy, zz);
                        pv[i] = new int[]{(int) (cx + rv[i][0] * scale),
                                          (int) (cy + rv[i][1] * scale)};
                        i++;
                    }
            int[][] faces = {
                {0,1,3,2}, {4,6,7,5},
                {0,4,5,1}, {2,3,7,6},
                {0,2,6,4}, {1,5,7,3}
            };
            double[][] normals = {{0,0,-1},{0,0,1},{0,-1,0},{0,1,0},{-1,0,0},{1,0,0}};
            double[] fd = new double[6];
            for (int f = 0; f < 6; f++) {
                double d = 0;
                for (int idx : faces[f]) d += rv[idx][2];
                fd[f] = d / 4.0;
            }
            Integer[] order = {0, 1, 2, 3, 4, 5};
            Arrays.sort(order, (a, b) -> Double.compare(fd[b], fd[a]));

            for (int f : order) {
                double[] n = rotate(normals[f][0], normals[f][1], normals[f][2]);
                double dot = -n[1] * 0.85 - n[2] * 0.35;
                double light = 0.55 + 0.45 * Math.max(0, dot);
                Color shaded = shade(base, light);
                Polygon p = new Polygon();
                for (int idx : faces[f]) p.addPoint(pv[idx][0], pv[idx][1]);
                g2.setColor(shaded);
                g2.fillPolygon(p);
                g2.setColor(new Color(20, 20, 30));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawPolygon(p);
            }

            String s = null;
            switch (m) {
                case X:       s = "X"; break;
                case O:       s = "O"; break;
                case STAR:    s = "★"; break;
                case DIAMOND: s = "◆"; break;
                case HEART:   s = "♥"; break;
                case BLOCK:   s = "✕"; break;
                default:
            }
            if (s != null) {
                double[] cr = rotate(bx, by, bz);
                int px = (int) (cx + cr[0] * scale);
                int py = (int) (cy + cr[1] * scale);
                int fs = Math.max(11, (int) (scale * 0.55));
                g2.setFont(new Font("SansSerif", Font.BOLD, fs));
                g2.setColor(m == Mark.STAR ? new Color(60, 40, 0) : Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(s);
                g2.drawString(s, px - tw / 2, py + fm.getAscent() / 2 - 2);
            }
        }

        Color shade(Color c, double f) {
            int r = clamp((int) (c.getRed() * f));
            int g = clamp((int) (c.getGreen() * f));
            int b = clamp((int) (c.getBlue() * f));
            return new Color(r, g, b);
        }
        int clamp(int v) { return Math.max(0, Math.min(255, v)); }
    }

    static class SplashScreen extends JDialog {
        double yaw = 0.5;
        double pitch = -0.35;
        javax.swing.Timer timer;

        SplashScreen(JFrame parent) {
            super(parent, true);
            setUndecorated(true);
            setSize(560, 580);
            setLocationRelativeTo(parent);

            JPanel canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();

                    GradientPaint gp = new GradientPaint(0, 0, new Color(60, 30, 100),
                                                         0, h, new Color(12, 12, 30));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, w, h);

                    g2.setStroke(new BasicStroke(3));
                    g2.setColor(new Color(180, 150, 230));
                    g2.drawRect(3, 3, w - 7, h - 7);

                    String t1 = "CUBO MAGICO";
                    g2.setFont(new Font("SansSerif", Font.BOLD, 50));
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(t1);
                    g2.setColor(new Color(0, 0, 0, 200));
                    g2.drawString(t1, (w - tw) / 2 + 4, 90);
                    g2.setColor(new Color(255, 215, 100));
                    g2.drawString(t1, (w - tw) / 2, 86);

                    String t2 = "T I C   T A C   T O E   3 D";
                    g2.setFont(new Font("SansSerif", Font.BOLD, 20));
                    fm = g2.getFontMetrics();
                    g2.setColor(new Color(220, 200, 255));
                    g2.drawString(t2, (w - fm.stringWidth(t2)) / 2, 125);

                    g2.setStroke(new BasicStroke(1.5f));
                    g2.setColor(new Color(180, 150, 230, 160));
                    g2.drawLine(80, 145, w - 80, 145);

                    drawSpinCube(g2, w / 2, 295, 75);

                    String sub = "Junta 3 (X ou O) em linha para vencer!";
                    g2.setFont(new Font("SansSerif", Font.BOLD, 15));
                    fm = g2.getFontMetrics();
                    g2.setColor(new Color(245, 245, 255));
                    g2.drawString(sub, (w - fm.stringWidth(sub)) / 2, 440);

                    String legend = "★ Estrela  +2     ◆ Diamante  +5     ♥ Coracao  +3";
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    fm = g2.getFontMetrics();
                    g2.setColor(new Color(210, 200, 230));
                    g2.drawString(legend, (w - fm.stringWidth(legend)) / 2, 465);

                    g2.dispose();
                }

                void drawSpinCube(Graphics2D g2, int cx, int cy, double scale) {
                    double[][] verts = new double[8][];
                    int idx = 0;
                    for (int dz = 0; dz < 2; dz++)
                        for (int dy = 0; dy < 2; dy++)
                            for (int dx = 0; dx < 2; dx++) {
                                double x = dx == 0 ? -1 : 1;
                                double y = dy == 0 ? -1 : 1;
                                double z = dz == 0 ? -1 : 1;
                                verts[idx++] = rotate3(x, y, z);
                            }
                    int[][] proj = new int[8][];
                    for (int i = 0; i < 8; i++)
                        proj[i] = new int[]{(int) (cx + verts[i][0] * scale),
                                            (int) (cy + verts[i][1] * scale)};

                    int[][] faces = {
                        {0,1,3,2}, {4,6,7,5},
                        {0,4,5,1}, {2,3,7,6},
                        {0,2,6,4}, {1,5,7,3}
                    };
                    Color[] faceColors = {
                        C_X, C_O, C_STAR, C_DIAMOND, C_HEART, new Color(120, 220, 160)
                    };
                    String[] faceLabels = {"X", "O", "★", "◆", "♥", "3D"};

                    double[] fd = new double[6];
                    for (int f = 0; f < 6; f++) {
                        double d = 0;
                        for (int v : faces[f]) d += verts[v][2];
                        fd[f] = d / 4.0;
                    }
                    Integer[] order = {0, 1, 2, 3, 4, 5};
                    Arrays.sort(order, (a, b) -> Double.compare(fd[b], fd[a]));

                    for (int f : order) {
                        Polygon p = new Polygon();
                        for (int v : faces[f]) p.addPoint(proj[v][0], proj[v][1]);
                        g2.setColor(faceColors[f]);
                        g2.fillPolygon(p);
                        g2.setColor(new Color(15, 15, 25));
                        g2.setStroke(new BasicStroke(2.2f));
                        g2.drawPolygon(p);

                        int sx = 0, sy = 0;
                        for (int v : faces[f]) { sx += proj[v][0]; sy += proj[v][1]; }
                        sx /= 4; sy /= 4;
                        String lbl = faceLabels[f];
                        int fs = (int) (scale * 0.65);
                        g2.setFont(new Font("SansSerif", Font.BOLD, fs));
                        g2.setColor(f == 2 ? new Color(70, 50, 0) : Color.WHITE);
                        FontMetrics fm = g2.getFontMetrics();
                        int lw = fm.stringWidth(lbl);
                        g2.drawString(lbl, sx - lw / 2, sy + fm.getAscent() / 2 - 4);
                    }
                }

                double[] rotate3(double x, double y, double z) {
                    double cy_ = Math.cos(yaw), sy = Math.sin(yaw);
                    double x1 = x * cy_ + z * sy;
                    double z1 = -x * sy + z * cy_;
                    double cp = Math.cos(pitch), sp = Math.sin(pitch);
                    double y2 = y * cp - z1 * sp;
                    double z2 = y * sp + z1 * cp;
                    return new double[]{x1, y2, z2};
                }
            };
            canvas.setLayout(null);

            JButton start = new JButton("COMECAR JOGO");
            start.setFont(new Font("SansSerif", Font.BOLD, 17));
            start.setBackground(new Color(120, 220, 160));
            start.setForeground(new Color(20, 30, 20));
            start.setFocusPainted(false);
            start.setBorder(BorderFactory.createLineBorder(new Color(80, 180, 120), 2));
            start.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            start.setBounds(180, 500, 200, 45);
            start.addActionListener(e -> {
                if (timer != null) timer.stop();
                dispose();
            });
            canvas.add(start);

            setContentPane(canvas);

            timer = new javax.swing.Timer(35, e -> {
                yaw += 0.025;
                pitch = -0.35 + Math.sin(yaw * 0.6) * 0.18;
                canvas.repaint();
            });
            timer.start();
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            TicTacToe3D game = new TicTacToe3D();
            SplashScreen splash = new SplashScreen(game);
            splash.setVisible(true);
            game.setVisible(true);
        });
    }
}
