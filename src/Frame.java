import javax.swing.*;
import java.awt.*;

public class Frame extends JFrame {

    Graphics graphics = new Graphics();

    public Frame(int rows, int cols) {
        int width = cols * MazeGenerator.gridSize;
        int height = rows * MazeGenerator.gridSize;
        this.setSize(width, height);
        this.setPreferredSize(new Dimension(width, height + 30));
        this.pack();
        this.setResizable(false);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.add(graphics);
        this.setVisible(true);
    }
}
