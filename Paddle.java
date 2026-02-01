package dksbmb;
import java.awt.Rectangle;

/**
 * Paddle
 * @author David Schoonover & Brad Boone
 */
@SuppressWarnings("serial")
public class Paddle extends Rectangle
{
	private static final int PADDLE_START_WIDTH = 75;
	private static final int PADDLE_HEIGHT = 2;
	private static final double SHORTEN_FRACTION = .9;
	
	/**
	 * Constructs a Paddle
	 * @param paddleX The x-position of the paddle
	 * @param paddleY The y-position of the paddle
	 */
	public Paddle(int paddleX, int paddleY)
	{
		this.width = PADDLE_START_WIDTH;
		this.height = PADDLE_HEIGHT;
		this.y = paddleY;
		this.x = paddleX;
	}
	
	/**
	 * Sets x of Paddle
	 * @param coordinate x position
	 */
	public void setX(double coordinate)
	{
		x = (int)coordinate;
	}
	
	/**
	 * Sets y
	 * @param coordinate y position
	 */
	public void setY(double coordinate)
	{
		y = (int)coordinate;
	}
	
	/**
	 * Shortens the paddle by given fraction
	 */
	public void shortenWidth()
	{
		width *= SHORTEN_FRACTION;
	}
	
	/**
	 * Resets paddle to original width
	 */
	public void resetPaddleWidth()
	{
		this.width = PADDLE_START_WIDTH;
	}
}
