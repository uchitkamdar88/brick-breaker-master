import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class Map {

    private int[][] map;
    private int rows;
    private int cols;

    private int brickWidth;
    private int brickHeight;

    private int panelWidthCache;

    private final int topOffset = 80;
    private final int sidePadding = 60;
    private final int gap = 6;

    public Map(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        map = new int[rows][cols];
        initializeBricks();

        brickWidth = 50;
        brickHeight = 28;
        panelWidthCache = 0;
    }

    private void initializeBricks() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                map[i][j] = 1;
            }
        }
    }

    private void computeDimensions(int panelWidth) {
        if (panelWidth == panelWidthCache && panelWidthCache != 0) {
            return;
        }

        int totalWidth = panelWidth - (2 * sidePadding);
        brickWidth = (totalWidth - (cols - 1) * gap) / cols;
        if (brickWidth < 10) brickWidth = 10;

        brickHeight = 28;
        panelWidthCache = panelWidth;
    }

    public void draw(Graphics2D g, int panelWidth) {
        if (g == null) return;

        computeDimensions(panelWidth);

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int startX = sidePadding;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (map[i][j] > 0) {
                    int x = startX + j * (brickWidth + gap);
                    int y = topOffset + i * (brickHeight + gap);
                    drawBrick(g, x, y, i);
                }
            }
        }
    }

    private void drawBrick(Graphics2D g, int x, int y, int row) {
        Shape shape = new RoundRectangle2D.Float(x, y, brickWidth, brickHeight, 14, 14);
        Color base = getBrickColor(row);

        GradientPaint gradient = new GradientPaint(
                x, y, base.brighter(),
                x, y + brickHeight, base.darker()
        );
        g.setPaint(gradient);
        g.fill(shape);

        g.setColor(new Color(0, 0, 0, 90));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(shape);

        g.setColor(new Color(255, 255, 255, 50));
        int glossyHeight = Math.max(2, brickHeight / 3);
        RoundRectangle2D glossy = new RoundRectangle2D.Float(
                x + 3, y + 3,
                brickWidth - 6, glossyHeight,
                10, 10
        );
        g.fill(glossy);
    }

    private Color getBrickColor(int row) {
        switch (row % 5) {
            case 0: return new Color(255, 87, 87);
            case 1: return new Color(79, 172, 254);
            case 2: return new Color(67, 233, 123);
            case 3: return new Color(255, 195, 0);
            default: return new Color(186, 104, 200);
        }
    }

    public void setBrickValue(int value, int row, int col) {
        if (row >= 0 && row < rows && col >= 0 && col < cols) {
            map[row][col] = value;
        }
    }

    public int[][] getMap() {
        return map;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getBrickWidth() {
        return brickWidth;
    }

    public int getBrickHeight() {
        return brickHeight;
    }

    public int getTopOffset() {
        return topOffset;
    }

    public int getGap() {
        return gap;
    }

    public int getSidePadding() {
        return sidePadding;
    }
}