import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Graphics extends JPanel {

    int gridSize;
    private BufferedImage mouseImage;
    private boolean buttonsAdded = false;

    public Graphics(){
        gridSize = MazeGenerator.gridSize;
        setLayout(null);
        try {
            mouseImage = ImageIO.read(new File("src/assets/mouse.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            mouseImage = null;
        }
    }

    public void addGameOverButtons() {
        if (buttonsAdded) return;
        
        int buttonWidth = 150;
        int buttonHeight = 40;
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        
        MazeGenerator.restartButton = new JButton("Restart");
        MazeGenerator.restartButton.setBounds((panelWidth - buttonWidth) / 2 - buttonWidth / 2 - 10, panelHeight / 2 + 30, buttonWidth, buttonHeight);
        MazeGenerator.restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeGameOverButtons();
                MazeGenerator.resetGameplay();
            }
        });
        
        MazeGenerator.resetButton = new JButton("New Maze");
        MazeGenerator.resetButton.setBounds((panelWidth - buttonWidth) / 2 + buttonWidth / 2 + 10, panelHeight / 2 + 30, buttonWidth, buttonHeight);
        MazeGenerator.resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeGameOverButtons();
                try {
                    MazeGenerator.resetMaze();
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        });
        
        add(MazeGenerator.restartButton);
        add(MazeGenerator.resetButton);
        buttonsAdded = true;
        revalidate();
        repaint();
    }

    public void removeGameOverButtons() {
        if (!buttonsAdded) return;
        
        remove(MazeGenerator.restartButton);
        remove(MazeGenerator.resetButton);
        buttonsAdded = false;
        revalidate();
        repaint();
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
            int mouseSize = (int) (gridSize * 0.8);
            int offsetX = MazeGenerator.mousePosition.x * gridSize + (gridSize - mouseSize) / 2;
            int offsetY = MazeGenerator.mousePosition.y * gridSize + (gridSize - mouseSize) / 2;

            AffineTransform transform = new AffineTransform();
            transform.translate(offsetX, offsetY);
            double scaleWidth = (double) mouseSize / mouseImage.getWidth();
            double scaleHeight = (double) mouseSize / mouseImage.getHeight();
            if (MazeGenerator.currentDirection == "left"){
                transform.scale(scaleWidth, scaleHeight);
            } else {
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
            g.drawString(winMessage, (getWidth() - messageWidth) / 2, getHeight() / 2);
            
            if (!buttonsAdded) {
                addGameOverButtons();
            }
            MazeGenerator.restartButton.setVisible(true);
            MazeGenerator.resetButton.setVisible(true);
        } else {
            if (buttonsAdded) {
                MazeGenerator.restartButton.setVisible(false);
                MazeGenerator.resetButton.setVisible(false);
            }
        }
    }
}