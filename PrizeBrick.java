package dksbmb;
import java.awt.Color;
import java.util.ArrayList;

/**
 * Prize brick class.
 * @author David Schoonover & Brad Boone
 */
@SuppressWarnings("serial")
public class PrizeBrick extends Brick implements Runnable {

	private static ArrayList<Color> colorArray;
	private static final int DELAY = 250;
	private boolean isPaused = false;
	
	/**
	 * Constructs a PrizeBrick
	 * @param x the x position
	 * @param y the y position
	 * @param brickWidth the brick width
	 * @param brickHeight the brick height
	 */
	public PrizeBrick(int x, int y, int brickWidth, int brickHeight) {
		super(x, y, brickWidth, brickHeight);
		
		colorArray = new ArrayList<Color>();
		colorArray.add(Color.BLACK);
		colorArray.add(Color.BLUE);
		colorArray.add(Color.WHITE);
		
	    setColor(colorArray.get(0));
	}

	//Changes the color of the brick
	public void run()
	{
		try
		{
			for(int i = 0; i <= colorArray.size(); i++)
			{	
				if (i == colorArray.size()) i = 0;
				if(!isPaused)
				{	
					setColor(colorArray.get(i));
				}	
					
				Thread.sleep(DELAY);
			}
		}
		catch(InterruptedException exception)
		{}
	}
	
	/**
	 * Makes the brick stop flashing and sets color to white
	 */
	public void pauseBrick()
	{
		isPaused = true;
		setColor(Color.WHITE);
	}
	
	/**
	 * makes the brick start flashing
	 */
	public void resumeBrick()
	{
		isPaused = false;
	}
	
}
