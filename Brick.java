package dksbmb;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Random;

/**
 * Brick Class.
 * @author David Schoonover & Brad Boone
 */
@SuppressWarnings("serial")
public class Brick extends Rectangle{
	
	private static ArrayList<Color> colorArray;
	private static Random colorGen;
	private Color color;
	
	/**
	 * Constructs a brick 
	 * @param x x-coordinate
	 * @param y y-coordinate
	 * @param brickWidth width of brick
	 * @param brickHeight height of brick
	 */
	public Brick(int x, int y, int brickWidth, int brickHeight)
	{
		height = brickHeight;
		width = brickWidth;
		this.x = x;
		this.y = y;
		
		colorArray = new ArrayList<Color>();
		colorArray.add(Color.BLACK);
		colorArray.add(Color.BLUE);
		
		colorGen = new Random();
		color = colorArray.get(colorGen.nextInt(colorArray.size()));
	}
	
	/**
	 * Gets color of brick
	 * @return the color of brick
	 */
	public Color getColor()
	{
		return color;
	}
	
	/**
	 * Sets color of brick
	 * @param c
	 */
	public void setColor(Color c)
	{
		color = c;
	}
}