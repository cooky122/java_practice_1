package java_practice_1;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Plate4X4Frame extends JFrame {
	private Color [] color = {Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN,
			Color.BLUE, Color.MAGENTA, Color.LIGHT_GRAY, Color.PINK, Color.GRAY, Color.WHITE,
			Color.DARK_GRAY, new Color(128, 0, 128), new Color(165, 42, 42), new Color(191, 255, 0), new Color(0, 0, 128)};
	
	private static final int DRAG_THRESHOLD = 5;
	private JLabel[] labels = new JLabel[16];
	
	JLabel clickedLabel;
    JLabel draggedLabel;
    JLabel copyLabel;

    Point dragOffset;

    JLayeredPane layeredPane;
    Container c;
    
	public Plate4X4Frame() {
		super("4x4 Color 프레임_20011555 채승현");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	
		c = getContentPane();
		c.setLayout(new GridLayout(4,4));
	
		layeredPane = getLayeredPane();
		
		MouseAdapter mouseAdapter = new MouseAdapter() {
			
			@Override
			public void mouseClicked(MouseEvent e) {
				clickedLabel = (JLabel)e.getSource();
				
				Color selectedColor = JColorChooser.showDialog(
					clickedLabel,
					"색상 선택",
					clickedLabel.getBackground()
				);
				
				if(selectedColor != null) {
					clickedLabel.setBackground(selectedColor);
				}
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				draggedLabel = (JLabel)e.getSource();
				
				dragOffset = e.getPoint();
			}
			
			@Override
			public void mouseDragged(MouseEvent e) {
				if(draggedLabel == null)
					return;
				
				Point p = SwingUtilities.convertPoint(
		        	draggedLabel,
		        	e.getPoint(),
		        	layeredPane
		        );
				
				if(copyLabel == null) {
					int dx = e.getX() - dragOffset.x;
					int dy = e.getY() - dragOffset.y;
					
					if (dx*dx + dy*dy < DRAG_THRESHOLD*DRAG_THRESHOLD) {
					    return;
					}
					
					copyLabel = new JLabel(draggedLabel.getText());
					
					copyLabel.setOpaque(true);
					copyLabel.setBackground(draggedLabel.getBackground());
					copyLabel.setSize(draggedLabel.getSize());
					
			        layeredPane.add(copyLabel, JLayeredPane.DRAG_LAYER);
			        
			        draggedLabel.setVisible(false);
				}
				
	            copyLabel.setLocation(
		        	p.x - dragOffset.x,
		        	p.y - dragOffset.y
		        );
	            
	            layeredPane.repaint();
			}
			
			@Override
			public void mouseReleased(MouseEvent e) {
				if (draggedLabel == null)
					return;

				if (copyLabel != null) {
	                Point p = SwingUtilities.convertPoint(
	                        draggedLabel,
	                        e.getPoint(),
	                        c
	                );

	                Component target = c.getComponentAt(p);

	                if (target instanceof JLabel && target != draggedLabel) {
	                    swapLabels(draggedLabel, (JLabel)target);
	                }

	                layeredPane.remove(copyLabel);
	                layeredPane.repaint();
				}

                draggedLabel.setVisible(true);

                draggedLabel = null;
                copyLabel = null;
                dragOffset = null;
			}
		};
		
		for(int i=0; i<labels.length; i++) {
			labels[i] = new JLabel(String.valueOf(i+1));
			labels[i].setOpaque(true);
			labels[i].setBackground(color[i]);
			
			//기능1.해당 색 라벨 클릭 시 ColorChooser 로 색상 변경이 가능하도록 추가
			//기능2.해당 색 라벨을 클릭 후 끌어서 위치 변경하도록 추가
			labels[i].addMouseListener(mouseAdapter);
			labels[i].addMouseMotionListener(mouseAdapter);
			c.add(labels[i]);
		}
		
		setSize(600, 300);
		setVisible(true);
	}
	
	 private void swapLabels(JLabel a, JLabel b) {
	 	int from = c.getComponentZOrder(a);
	 	int to = c.getComponentZOrder(b);

	 	JLabel tmp = labels[from];
	 	labels[from] = labels[to];
	 	labels[to] = tmp;

	 	c.removeAll();

	 	for (JLabel label : labels) {
	    	c.add(label);
	    }

	  	c.revalidate();
	  	c.repaint();
	 }
	 
	public static void main(String[] args) {
		new Plate4X4Frame();
	}
}