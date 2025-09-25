import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Minesweeper extends JFrame {
    private int rows = 9, cols = 9, bombs = 10;
    private char[][] board;
    private JButton[][] cells;
    private boolean[][] flagged;
    private boolean firstClick = true;
    private JPanel grid, top;
    private JLabel status;
    private JComboBox<String> difficulty, themeBox;
    private Theme theme = Theme.mint();

    public Minesweeper() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        setTitle("Minesweeper");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton reset = new JButton("New Game");
        difficulty = new JComboBox<>(new String[]{"Beginner 9×9 (10)", "Intermediate 16×16 (40)", "Expert 30×16 (99)"});
        themeBox = new JComboBox<>(new String[]{"Mint", "Cotton Candy"});
        status = new JLabel();
        reset.addActionListener(e -> { applyDifficulty(); newGame(); });
        difficulty.addActionListener(e -> { applyDifficulty(); newGame(); });
        themeBox.addActionListener(e -> { theme = themeBox.getSelectedItem().toString().startsWith("Mint") ? Theme.mint() : Theme.cotton(); applyTheme(); });
        top.add(reset);
        top.add(difficulty);
        top.add(themeBox);
        top.add(status);
        add(top, BorderLayout.NORTH);
        grid = new JPanel();
        add(grid, BorderLayout.CENTER);
        applyDifficulty();
        newGame();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void applyDifficulty() {
        String d = (String) difficulty.getSelectedItem();
        if (d.startsWith("Beginner")) { rows = 9; cols = 9; bombs = 10; }
        else if (d.startsWith("Intermediate")) { rows = 16; cols = 16; bombs = 40; }
        else { rows = 16; cols = 30; bombs = 99; }
    }

    private void newGame() {
        board = Problem9.makeBoard(rows, cols, bombs);
        flagged = new boolean[rows][cols];
        firstClick = true;
        grid.removeAll();
        grid.setLayout(new GridLayout(rows, cols, 1, 1));
        cells = new JButton[rows][cols];
        Font f = new Font("Dialog", Font.BOLD, 16);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton b = new JButton(" ");
                b.setFont(f);
                b.setMargin(new Insets(0,0,0,0));
                b.setFocusPainted(false);
                b.setOpaque(true);
                b.setBackground(theme.cellHidden);
                b.setBorder(new LineBorder(theme.cellBorder, 1, true));
                b.putClientProperty("r", r);
                b.putClientProperty("c", c);
                b.addActionListener(e -> {
                    JButton src = (JButton) e.getSource();
                    int rr = (int) src.getClientProperty("r");
                    int cc = (int) src.getClientProperty("c");
                    handleLeftClick(rr, cc);
                });
                b.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        JButton src = (JButton) e.getSource();
                        int rr = (int) src.getClientProperty("r");
                        int cc = (int) src.getClientProperty("c");
                        boolean mac = System.getProperty("os.name").toLowerCase().contains("mac");
                        boolean right = SwingUtilities.isRightMouseButton(e);
                        boolean left = SwingUtilities.isLeftMouseButton(e);
                        boolean flagClick = right
                                || (mac && left && (e.isMetaDown() || e.isControlDown()))  // ⌘/⌃ + click on mac
                                || (!mac && left && (e.isAltDown() || e.isControlDown())); // Alt/Ctrl + click on Windows/Linux
                        if (flagClick) toggleFlag(rr, cc);
                    }
                });


                cells[r][c] = b;
                grid.add(b);
            }
        }
        applyTheme();
        updateStatus();
        grid.revalidate();
        grid.repaint();
        pack();
    }

    private void applyTheme() {
        getContentPane().setBackground(theme.windowBg);
        top.setBackground(theme.topBg);
        grid.setBackground(theme.gridBg);
        if (cells != null) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    JButton b = cells[i][j];
                    if (b == null) continue;
                    if (!b.isEnabled() && "💣".equals(b.getText())) {
                        b.setBackground(theme.bombBg);
                        b.setBorder(new LineBorder(theme.bombBorder, 1, true));
                    } else if (flagged != null && flagged[i][j]) {
                        b.setBackground(theme.flagBg);
                        b.setBorder(new LineBorder(theme.flagBorder, 1, true));
                    } else if (!b.isEnabled()) {
                        b.setBackground(theme.cellRevealed);
                        b.setBorder(new LineBorder(theme.cellBorderRevealed, 1, true));
                    } else {
                        b.setBackground(theme.cellHidden);
                        b.setBorder(new LineBorder(theme.cellBorder, 1, true));
                    }
                }
            }
        }
        status.setForeground(theme.statusFg);
    }

    private void ensureFirstClickSafe(int r, int c) {
        if (board[r][c] != 'B') return;
        do { board = Problem9.makeBoard(rows, cols, bombs); } while (board[r][c] == 'B');
    }

    private void handleLeftClick(int r, int c) {
        if (!cells[r][c].isEnabled()) return;
        if (flagged[r][c]) return;
        if (firstClick) {
            ensureFirstClickSafe(r, c);
            firstClick = false;
        }
        if (board[r][c] == 'B') {
            revealAllBombs();
            disableAll();
            status.setText("Game over 💥");
            return;
        }
        Problem9.extPath(board, r, c);
        syncFromBoard();
        if (isWin()) {
            flagAllBombs();
            disableAll();
            status.setText("You win 🎉");
        } else {
            updateStatus();
        }
    }

    private void toggleFlag(int r, int c) {
        if (!cells[r][c].isEnabled()) return;
        flagged[r][c] = !flagged[r][c];
        cells[r][c].setText(flagged[r][c] ? "🚩" : " ");
        if (flagged[r][c]) {
            cells[r][c].setBackground(theme.flagBg);
            cells[r][c].setBorder(new LineBorder(theme.flagBorder, 1, true));
        } else {
            cells[r][c].setBackground(theme.cellHidden);
            cells[r][c].setBorder(new LineBorder(theme.cellBorder, 1, true));
        }
        updateStatus();
    }

    private void revealAllBombs() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (board[i][j] == 'B') {
                    cells[i][j].setText("💣");
                    cells[i][j].setEnabled(false);
                    cells[i][j].setBackground(theme.bombBg);
                    cells[i][j].setBorder(new LineBorder(theme.bombBorder, 1, true));
                }
    }

    private void flagAllBombs() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (board[i][j] == 'B') {
                    cells[i][j].setText("🚩");
                    cells[i][j].setEnabled(false);
                    cells[i][j].setBackground(theme.flagBg);
                    cells[i][j].setBorder(new LineBorder(theme.flagBorder, 1, true));
                }
    }

    private void disableAll() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                cells[i][j].setEnabled(false);
    }

    private boolean isWin() {
        int safe = rows * cols - bombs;
        int revealed = 0;
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (board[i][j] != '-' && board[i][j] != 'B') revealed++;
        return revealed == safe;
    }

    private void syncFromBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                char ch = board[i][j];
                if (ch == '-' || ch == 'B') continue;
                JButton b = cells[i][j];
                if (!b.isEnabled()) continue;
                if (flagged[i][j]) continue;
                if (ch == 'X') {
                    b.setText(" ");
                    b.setEnabled(false);
                    b.setBackground(theme.cellRevealed);
                    b.setBorder(new LineBorder(theme.cellBorderRevealed, 1, true));
                } else {
                    b.setText(String.valueOf(ch));
                    b.setForeground(colorForNumber(ch));
                    b.setEnabled(false);
                    b.setBackground(theme.cellRevealed);
                    b.setBorder(new LineBorder(theme.cellBorderRevealed, 1, true));
                }
            }
        }
    }

    private Color colorForNumber(char ch) {
        switch (ch) {
            case '1': return new Color(0, 0, 255);
            case '2': return new Color(0, 128, 0);
            case '3': return new Color(255, 0, 0);
            case '4': return new Color(0, 0, 128);
            case '5': return new Color(128, 0, 0);
            case '6': return new Color(0, 128, 128);
            case '7': return new Color(0, 0, 0);
            case '8': return new Color(128, 128, 128);
            default:  return new Color(50, 50, 50);
        }
    }

    private void updateStatus() {
        int flags = 0;
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (flagged[i][j]) flags++;
        int remaining = Math.max(0, bombs - flags);
        status.setText("💣 " + bombs + "   🚩 " + flags + "   Left: " + remaining);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Minesweeper::new);
    }

    private static class Theme {
        final Color windowBg, topBg, gridBg;
        final Color cellHidden, cellRevealed, cellBorder, cellBorderRevealed;
        final Color flagBg, flagBorder, bombBg, bombBorder, statusFg;
        private Theme(Color w, Color t, Color g, Color ch, Color cr, Color cb, Color cbr, Color fb, Color fbr, Color bb, Color bbr, Color s) {
            windowBg=w; topBg=t; gridBg=g; cellHidden=ch; cellRevealed=cr; cellBorder=cb; cellBorderRevealed=cbr; flagBg=fb; flagBorder=fbr; bombBg=bb; bombBorder=bbr; statusFg=s;
        }
        static Theme mint() {
            return new Theme(
                    new Color(232,248,238),
                    new Color(189,234,197),
                    new Color(224,245,232),
                    new Color(198,234,204),
                    new Color(244,252,246),
                    new Color(170,210,178),
                    new Color(200,225,205),
                    new Color(255,217,234),
                    new Color(240,170,195),
                    new Color(255,205,210),
                    new Color(240,170,170),
                    new Color(20,90,60)
            );
        }
        static Theme cotton() {
            return new Theme(
                    new Color(255,245,250),
                    new Color(255,220,235),
                    new Color(255,240,247),
                    new Color(255,228,240),
                    new Color(255,252,255),
                    new Color(238,195,210),
                    new Color(240,210,225),
                    new Color(255,210,230),
                    new Color(235,145,175),
                    new Color(255,200,200),
                    new Color(235,150,150),
                    new Color(120,40,80)
            );
        }
    }
}

class Problem9 {
    static boolean isValidMove(char[][] board, int mx, int my) {
        return mx >= 0 && mx < board.length && my >= 0 && my < board[0].length;
    }
    static List<int[]> getValidNeighbors(char[][] board, int mx, int my) {
        List<int[]> neighbors = new ArrayList<>();
        for (int i = -1; i <= 1; i++)
            for (int j = -1; j <= 1; j++) {
                int newX = mx + i, newY = my + j;
                if (!(i == 0 && j == 0) && isValidMove(board, newX, newY))
                    neighbors.add(new int[]{newX, newY});
            }
        return neighbors;
    }
    static List<int[]> getNonMineNeighbors(char[][] board, int mx, int my) {
        List<int[]> v = getValidNeighbors(board, mx, my);
        List<int[]> out = new ArrayList<>();
        for (int[] n : v) if (board[n[0]][n[1]] != 'B') out.add(n);
        return out;
    }
    static List<int[]> getMineNeighbors(char[][] board, int mx, int my) {
        List<int[]> v = getValidNeighbors(board, mx, my);
        List<int[]> out = new ArrayList<>();
        for (int[] n : v) if (board[n[0]][n[1]] == 'B') out.add(n);
        return out;
    }
    static int countAdjacentMines(char[][] board, int mx, int my) {
        return getMineNeighbors(board, mx, my).size();
    }
    static void extPath(char[][] board, int mx, int my) {
        if (!isValidMove(board, mx, my)) return;
        if (board[mx][my] != '-') return;
        int adjacentMines = countAdjacentMines(board, mx, my);
        if (adjacentMines > 0) { board[mx][my] = (char) (adjacentMines + '0'); return; }
        board[mx][my] = 'X';
        List<int[]> n = getNonMineNeighbors(board, mx, my);
        for (int[] nb : n) extPath(board, nb[0], nb[1]);
    }
    static char[][] makeBoard(int N, int M, int B) {
        char[][] board = new char[N][M];
        for (int i = 0; i < N; i++) for (int j = 0; j < M; j++) board[i][j] = '-';
        List<int[]> positions = new ArrayList<>();
        for (int i = 0; i < N; i++) for (int j = 0; j < M; j++) positions.add(new int[]{i, j});
        Random rand = new Random();
        for (int i = positions.size() - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int[] tmp = positions.get(i);
            positions.set(i, positions.get(j));
            positions.set(j, tmp);
        }
        for (int k = 0; k < B; k++) {
            int[] pos = positions.get(k);
            board[pos[0]][pos[1]] = 'B';
        }
        return board;
    }
    static char[][] play(char[][] board, int mx, int my) {
        if (board[mx][my] == 'B') return null;
        extPath(board, mx, my);
        return board;
    }
}
