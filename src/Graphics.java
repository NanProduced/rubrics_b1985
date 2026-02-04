import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Graphics extends JPanel {

    int gridSize;
    private BufferedImage mouseImage;
    public Rectangle restartButton;
    public Rectangle resetButton;

    public Graphics(){
        gridSize = MazeGenerator.gridSize;
        restartButton = new Rectangle();
        resetButton = new Rectangle();
        try {
            mouseImage = ImageIO.read(new File("src/assets/mouse.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            mouseImage = null;
        }
    }

    public void paintMazeLabels(java.awt.Graphics g){
        // Draw Start label at the beginning of the maze
        g.setColor(Color.black);
        g.setFont(new Font("Arial", Font.BOLD, gridSize/5));
        g.drawString("START", gridSize/5, gridSize/3);
        
        // Draw cheese at bottom-right corner
        if (MazeGenerator.cells != null && MazeGenerator.cells.length > 0 && MazeGenerator.cells[0].length > 0) {
            int endX = MazeGenerator.cols - 1;
            int endY = MazeGenerator.rows - 1;

            g.setColor(Color.yellow);
            int[] xPoints = {
                endX * gridSize + gridSize/4,
                endX * gridSize + gridSize/2,
                endX * gridSize + 3*gridSize/4
            };
            int[] yPoints = {
                endY * gridSize + 3*gridSize/4,
                endY * gridSize + gridSize/4,
                endY * gridSize + 3*gridSize/4
            };
            g.fillPolygon(xPoints, yPoints, 3);
            
            g.setColor(Color.orange);
            int ovalSize = gridSize/10;
            g.fillOval(xPoints[0] + ovalSize, yPoints[0] - 3*ovalSize/2, ovalSize, ovalSize);
            g.fillOval(xPoints[1] - ovalSize/2, yPoints[1] + 3*ovalSize/2, ovalSize, ovalSize);
            g.fillOval(xPoints[2] - 2*ovalSize, yPoints[2] - 3*ovalSize/2, ovalSize, ovalSize);
        }
    }

    public void paintComponent(java.awt.Graphics g){
        super.paintComponent(g);

        paintMazeLabels(g);

        // Paint all cells in MazeGenerator.cells
        for (int i = 0; i < MazeGenerator.cols; i++) {
            for (int j = 0; j < MazeGenerator.rows; j++) {
                Cell c = MazeGenerator.cells[i][j];
                g.setColor(Color.black);
                if (c.left) g.drawLine(c.x*gridSize, c.y*gridSize, c.x*gridSize, c.y*gridSize + gridSize);
                if (c.right) g.drawLine(c.x*gridSize + gridSize, c.y*gridSize, c.x*gridSize +  gridSize, c.y*gridSize + gridSize);
                if (c.up) g.drawLine(c.x*gridSize, c.y*gridSize, c.x*gridSize + gridSize, c.y*gridSize);
                if (c.down) g.drawLine(c.x*gridSize, c.y*gridSize + gridSize, c.x*gridSize + gridSize, c.y*gridSize + gridSize);
                if (c == MazeGenerator.current) {
                    g.setColor(Color.red);
                    g.fillRect(c.x*gridSize, c.y*gridSize, gridSize, gridSize);
                }
            }
        }

        Graphics2D g2d = (Graphics2D) g;
        if (MazeGenerator.current.x != -1 && MazeGenerator.current.y != -1) {
            g.setColor(Color.red);
            g.fillRect(MazeGenerator.current.x * gridSize, MazeGenerator.current.y * gridSize, gridSize, gridSize);
        } else if (MazeGenerator.isPlayable && MazeGenerator.mousePosition != null && mouseImage != null && !MazeGenerator.hasWon) {
            // Draw mouse image at mousePosition with scaling and direction-based transformation
            int mouseSize = (int) (gridSize * 0.8); // Scale to 80% of cell for padding
            int offsetX = MazeGenerator.mousePosition.x * gridSize + (gridSize - mouseSize) / 2;
            int offsetY = MazeGenerator.mousePosition.y * gridSize + (gridSize - mouseSize) / 2;

            // Apply transformation to show mouse direction
            AffineTransform transform = new AffineTransform();
            transform.translate(offsetX, offsetY);
            double scaleWidth = (double) mouseSize / mouseImage.getWidth();
            double scaleHeight = (double) mouseSize / mouseImage.getHeight();
            if (MazeGenerator.currentDirection == "left"){
                transform.scale(scaleWidth, scaleHeight);
            } else {
                // Flip horizontally/mirror for right-facing
                transform.scale(-scaleWidth, scaleHeight);
                transform.translate(-mouseImage.getWidth(), 0);
            }
            g2d.drawImage(mouseImage, transform, null);
        } else if (MazeGenerator.hasWon) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, getWidth(), getHeight());
            
            g.setColor(Color.yellow);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            String winMessage = "YOU WIN!";
            FontMetrics fm = g.getFontMetrics();
            int messageWidth = fm.stringWidth(winMessage);
            g.drawString(winMessage, (getWidth() - messageWidth) / 2, getHeight() / 2 - 60);
            
            g.setFont(new Font("Arial", Font.BOLD, 20));
            String instruction = "Play again?";
            int instructionWidth = fm.stringWidth(instruction);
            g.setColor(Color.white);
            g.drawString(instruction, (getWidth() - instructionWidth) / 2, getHeight() / 2);
            
            int buttonWidth = 140;
            int buttonHeight = 40;
            int buttonY = getHeight() / 2 + 30;
            int restartX = getWidth() / 2 - buttonWidth - 10;
            int resetX = getWidth() / 2 + 10;
            
            restartButton.setBounds(restartX, buttonY, buttonWidth, buttonHeight);
            resetButton.setBounds(resetX, buttonY, buttonWidth, buttonHeight);
            
            g.setColor(new Color(70, 130, 180));
            g.fillRect(restartButton.x, restartButton.y, restartButton.width, restartButton.height);
            g.setColor(Color.white);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            String restartText = "Restart";
            int restartTextWidth = g.getFontMetrics().stringWidth(restartText);
            g.drawString(restartText, restartButton.x + (buttonWidth - restartTextWidth) / 2, restartButton.y + 27);
            
            g.setColor(new Color(70, 130, 180));
            g.fillRect(resetButton.x, resetButton.y, resetButton.width, resetButton.height);
            g.setColor(Color.white);
            String resetText = "Reset";
            int resetTextWidth = g.getFontMetrics().stringWidth(resetText);
            g.drawString(resetText, resetButton.x + (buttonWidth - resetTextWidth) / 2, resetButton.y + 27);
        }
    }
}