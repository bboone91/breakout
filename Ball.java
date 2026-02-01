package dksbmb;

import java.awt.Color;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Random;

/**
 * Ball class.
 * @author David Schoonover & Brad Boone
 */
@SuppressWarnings("serial")
public class Ball extends Ellipse2D.Double implements Runnable
{
	//declare constants
	
	//private JComponent gameComponent;
	private boolean movingLeft;
	private boolean movingUp = true;
	private boolean alive = true;
	private boolean paused = true;
	private Color color;
	private int delay;
	
	private static ArrayList<Color> colorArray;
	private static Random colorGen;
	private static Random ballDirectionSelector;
	
	/**
	 * Create a Ball
	 * @param ballX The x-position of the ball
	 * @param ballY The y-position of the ball
	 * @param diameter ball diameter
	 * @param gameDelay the delay to be used by the Ball
	 */
	public Ball(int ballX, int ballY, int diameter, int gameDelay)
	{
		height = diameter;
		width = diameter;
		x = ballX;
		y = ballY;
		delay = gameDelay;
	
		colorArray = new ArrayList<Color>();
		colorArray.add(Color.WHITE);
		colorArray.add(Color.BLUE);
		
		colorGen = new Random();
		color = colorArray.get(colorGen.nextInt(colorArray.size()));
		
		ballDirectionSelector = new Random();
		movingLeft = ballDirectionSelector.nextBoolean();
	}
	
	/**
	 *Moves the ball
	 */
	public void run()
	{
		try
		{
			while(alive)
			{				
				if(!paused)
				{
					incrementX();
					incrementY();
				}
				
				Thread.sleep(delay);
			}
		}
		catch(InterruptedException exception)
		{}
	}
	
	/**
	 * Set the x-position of the ball
	 * @param x The x-position to put the corner of the ball at
	 */
	public void setX(double x)
	{
		this.x = (int)x;
	}
	
	/**
	 * Set the y-position of the ball
	 * @param y The y-position to put the corner of the ball at
	 */
	public void setY(double y)
	{
		this.y = (int)y;
	}
	
	/**
	 * Moves the ball horizontally
	 */
	public void incrementX()
	{
		if(movingLeft)
			--x;
		else
			++x;
	}
	
	/**
	 * Moves the ball vertically
	 */
	public void incrementY()
	{
		if(movingUp)
			--y;
		else
			++y;
	}
	
	/**
	 * Change ball horizontal direction to Left
	 */
	public void bounceLeft()
	{
		movingLeft = true;
	}
	
	/**
	 * Changes ball vertical direction to up
	 */
	public void bounceUp()
	{
		movingUp = true;
	
	}
	
	/**
	 * Changes ball horizontal direction to right
	 */
	public void bounceRight()
	{
		movingLeft = false;
	}
	
	/**
	 * Changes ball vertical direction to down
	 */
	public void bounceDown()
	{
		movingUp = false;
	}
	
	/**
	 * Switches on paused boolean, making the ball stop moving.
	 */
	public void pauseBall()
	{
		paused = true;
	}
	
	/**
	 * Switches off paused boolean, making the ball move.
	 */
	public void resumeBall()
	{
		paused = false;
	}
	
	/**
	 * Gets color of ball
	 * @return color of ball
	 */
	public Color getColor()
	{
		return color;
	}
}
