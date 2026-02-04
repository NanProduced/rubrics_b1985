import java.util.ArrayList;
import java.util.Stack;
import java.util.concurrent.ThreadLocalRandom;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;

public class MazeGenerator {

    private static Frame f;
    
    // Maze Generation variables
    public static int gridSize = 100;
    public static Cell[][] cells;
    public static Cell[][] savedCells;
    public static Stack<Cell> stack;
    public static boolean generationComplete;
    public static int rows;
    public static int cols;
    public static Cell current;

    // Gameplay variables
    public static Cell mousePosition;
    public static String currentDirection = "left";
    public static boolean isPlayable = false;
    public static boolean hasWon = false;

    public static void startMaze() throws InterruptedException {
        initializeMaze();
        generateMaze();
        setupGameplay();
    }

    private static void initializeMaze() {
        f = new Frame(rows, cols);
        cells = new Cell[cols][rows];
        stack = new Stack<Cell>();
        generationComplete = false;

        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    private static void generateMaze() throws InterruptedException {
        current = cells[0][0];
        current.visited = true;
        stack.push(current);
        f.graphics.repaint();

        while (!generationComplete){
            Cell neighbor = checkNeighbors(current);
            if (neighbor.x != -1) {
                neighbor.visited = true;
                removeWalls(current, neighbor);
                current = neighbor;
                stack.push(current);
            }
            else {
                current = stack.pop();
            }
            if (current == cells[0][0]) generationComplete = true;
            f.graphics.repaint();
        }

        current = new Cell(-1, -1);
        savedCells = copyCells(cells);
        f.graphics.repaint();
    }

    private static void setupGameplay() {
        isPlayable = true;
        mousePosition = cells[0][0];
        currentDirection = "right";

        f.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isPlayable || hasWon) return;

                int key = e.getKeyCode();
                int newX = mousePosition.x;
                int newY = mousePosition.y;

                if (key == KeyEvent.VK_UP && !mousePosition.up && mousePosition.y > 0) {
                    newY--;
                }
                if (key == KeyEvent.VK_DOWN && !mousePosition.down && mousePosition.y < rows - 1) {
                    newY++;
                }
                if (key == KeyEvent.VK_LEFT) {
                    currentDirection = "left";
                    if (!mousePosition.left && mousePosition.x > 0) {
                        newX--;
                    }
                }
                if (key == KeyEvent.VK_RIGHT) {
                    currentDirection = "right";
                    if (!mousePosition.right && mousePosition.x < cols - 1) {
                        newX++;
                    }
                }

                if (newX != mousePosition.x || newY != mousePosition.y) {
                    mousePosition = cells[newX][newY];
                    
                    if (mousePosition.x == cols - 1 && mousePosition.y == rows - 1) {
                        hasWon = true;
                        f.graphics.repaint();
                    }
                }
                f.graphics.repaint();
            }
        });

        f.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (hasWon && f.graphics.restartButton.contains(e.getPoint())) {
                    restartMaze();
                } else if (hasWon && f.graphics.resetButton.contains(e.getPoint())) {
                    resetMaze();
                }
            }
        });

        f.setFocusable(true);
        f.requestFocusInWindow();
    }

    public static void restartMaze() {
        isPlayable = false;
        hasWon = false;
        
        cells = copyCells(savedCells);
        
        mousePosition = cells[0][0];
        currentDirection = "right";
        isPlayable = true;
        
        f.graphics.repaint();
        f.requestFocusInWindow();
    }

    public static void resetMaze() {
        isPlayable = false;
        hasWon = false;
        
        try {
            initializeMaze();
            generateMaze();
            setupGameplay();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }

    private static Cell[][] copyCells(Cell[][] original) {
        Cell[][] copy = new Cell[cols][rows];
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                Cell originalCell = original[i][j];
                Cell newCell = new Cell(originalCell.x, originalCell.y);
                newCell.left = originalCell.left;
                newCell.right = originalCell.right;
                newCell.up = originalCell.up;
                newCell.down = originalCell.down;
                newCell.visited = originalCell.visited;
                copy[i][j] = newCell;
            }
        }
        return copy;
    }

    private static void removeWalls(Cell c, Cell n) {
        int xDiff = n.x - c.x;
        int yDiff = n.y - c.y;

        if (xDiff == 1){
            c.right = false;
            n.left = false;
        }
        else if (xDiff == -1){
            c.left = false;
            n.right = false;
        }
        if (yDiff == 1){
            c.down = false;
            n.up = false;
        }
        else if (yDiff == -1){
            c.up = false;
            n.down = false;
        }
    }

    public static Cell checkNeighbors(Cell c){
        ArrayList<Cell> neighbors = new ArrayList<Cell>();

        if (c.y != 0) {
            if (!cells[c.x][c.y-1].visited) neighbors.add(cells[c.x][c.y-1]);
        }
        if (c.y != rows - 1) {
            if (!cells[c.x][c.y+1].visited) neighbors.add(cells[c.x][c.y+1]);
        }
        if (c.x != 0) {
            if (!cells[c.x-1][c.y].visited) neighbors.add(cells[c.x-1][c.y]);
        }
        if (c.x != cols - 1) {
            if (!cells[c.x+1][c.y].visited) neighbors.add(cells[c.x+1][c.y]);
        }

        if (neighbors.size() > 0){
            int randomNum = ThreadLocalRandom.current().nextInt(0, neighbors.size());
            return neighbors.get(randomNum);
        }
        else return new Cell(-1, -1);
    }

    public static void main(String args[]) {
        // keep it small for easy testing
        rows = 4;
        cols = 5;
        try {
            startMaze();
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }
}