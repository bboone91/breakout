package dksbmb;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Random;

import javax.swing.JComponent;

/**
 * Runs displays the game.
 * @author David Schoonover & Brad Boone
 */
@SuppressWarnings("serial")
public class GameComponentRunnable extends JComponent implements Runnable
{
	//declare constants
	private static final int DELAY = 5;
	private static final int BRICK_HEIGHT = 15;
	private static final int BRICK_OFFSET = 30;
	private static final int NUM_BRICKS_ROW = 10;
	private static final int NUM_BRICKS_COLUMN = 10;
	private static final int HIT_MARGIN = 2;
	private static final int PADDLE_OFFSET = 50;
	private static final int START_LIVES = 2;
	private static final int START_LIVES_SUPER = 14;
	private static final int PRIZE_PROB = 50;
	private static final int DISPLAY_COUNT = 50;
	private static final int BALL_DIAMETER = 15;
	
	//declare fields
	private BufferedImage backbuffer;
	private Graphics2D g2d;
	private Paddle gamePaddle;
	private Ball gameBall;
	private Ball ball;
	private int gameScore;
	private int numLives;
	private int level;
	private Font font;
	private FontMetrics fm;
	private boolean isPaused = false;
	private boolean endOfGame = false;
	private boolean newBall = true;
	private boolean superBreakout = false;
	private boolean extraLife = false;
	private ArrayList<Brick> brickArray;
	private ArrayList<Thread> prizeBrickThreadArray;
	private ArrayList<PrizeBrick> prizeBrickArray;
	private ArrayList<Ball> ballArray;
	private ArrayList<Thread> ballThreadArray;
	private ArrayList<Color> colorArray;
	private int displayTextCount = DISPLAY_COUNT;
	private Random prizeBrickGenerator;
	
	/**
	 * Construct an object of this type
	 * @param paddle The paddle to be used
	 * @param ball The ball to be used
	 */
	public GameComponentRunnable(int compWidth, int compHeight)
	{	
		setMouseControls();
		
		gamePaddle = new Paddle(compWidth/2, compHeight - PADDLE_OFFSET);
		ball = new Ball((int)(gamePaddle.getX()+ gamePaddle.getWidth()/2), 
				(int)(gamePaddle.getY() - BALL_DIAMETER ), BALL_DIAMETER, DELAY);
		gameScore = 0;
		numLives = START_LIVES;
		level = 0;
		
		
		colorArray = new ArrayList<Color>();
		colorArray.add(Color.BLUE);
		colorArray.add(Color.GREEN);
		colorArray.add(Color.YELLOW);
		colorArray.add(Color.RED);
		
		
		ballArray = new ArrayList<Ball>();		
		ballArray.add(ball);
		
		ballThreadArray = new ArrayList<Thread>();
		Thread ballThread = new Thread(ball);
		ballThreadArray.add(ballThread);
		
		brickArray = new ArrayList<Brick>();
		prizeBrickArray = new ArrayList<PrizeBrick>();
		prizeBrickThreadArray = new ArrayList<Thread>();
		prizeBrickGenerator = new Random();
				
		font = new Font("Serif", Font.BOLD, 20) ;
		fm = this.getFontMetrics(font);
		
		Breakout.updateScore(gameScore);
		Breakout.updateLives(numLives);
		Breakout.updateLevel(level);
		
		backbuffer = new BufferedImage(compWidth, compHeight, BufferedImage.TYPE_INT_RGB);
		g2d = backbuffer.createGraphics();
	}
	
	/**
	 * Paints this "game screen" component
	 */
	public void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g;
		
		g2d.setColor(Color.BLACK);
		g2d.fill(this.getBounds());
		
		g2d.setColor(Color.WHITE);
		g2d.draw(gamePaddle);
			
		
		try
		{
			for(Brick brick : brickArray)
			{		
				g2d.setColor(brick.getColor());
				g2d.fill(brick);
				g2d.setColor(Color.WHITE);
				g2d.draw(brick);
			}
			
			for (Ball ball : ballArray)
			{
				g2d.setColor(ball.getColor());
				g2d.fill(ball);
				g2d.setColor(Color.BLACK);
				g2d.draw(ball);
			}
		}
		catch(ConcurrentModificationException e){}
		
		
		//Displays Extra Life notice on component
		if(extraLife)
		{
			g2d.setFont(font);
			String extraLifeString = new String("Extra Life!");
			g2d.setColor(Color.WHITE);
			g2d.drawString(extraLifeString, 
					this.getWidth()/2 - fm.stringWidth(extraLifeString)/2, 
					this.getHeight()/2);
			displayTextCount--;
			if(displayTextCount == 0)
			{
				extraLife = false;
				displayTextCount = DISPLAY_COUNT;
			}
		}
		
		
		//game over
		if (numLives < 0)
		{
			g2d.setFont(font);
			String gameOverString = new String("Game Over");
			g2d.setColor(Color.WHITE);
			g2d.drawString(gameOverString, 
					this.getWidth()/2 - fm.stringWidth(gameOverString)/2, 
					this.getHeight()/2);
		}

		//next level
		if(brickArray.isEmpty())
		{
			g2d.setFont(font);
			String displayString = new String();
			
			if(level == 0)
				displayString = "Breakout!";
			else
				displayString = "Level " + level + " Completed!";
			
			g2d.setColor(Color.WHITE);
			g2d.drawString(displayString, 
					this.getWidth()/2 - fm.stringWidth(displayString)/2, 
					this.getHeight()/2);
		}
		g2.drawImage(backbuffer, 0, 0, this);
	}

	/**
	 * Set the paddle's x-position
	 * @param x The x-position of the mouse
	 */
	public void setPaddleX(int x)
	{
		if (!isPaused)
		{
			//keep paddle edges on screen
			if(x < gamePaddle.getWidth()/2)
			{
				x = (int)gamePaddle.getWidth()/2;
			}
			else if (x > this.getWidth() - gamePaddle.getWidth()/2)
			{
				x = this.getWidth() - (int)gamePaddle.getWidth()/2;
			}
			//set the paddle so its center X aligns with the mouse's X
			gamePaddle.setX(x - gamePaddle.getWidth()/2);
		}
	}

	/**
	 * Resume a paused game
	 */
	public void resumeGame()
	{
		if (brickArray.isEmpty())
			startNextLevel();
		else
		{
			isPaused = false;
			for (Ball ball : ballArray)
			{
				ball.resumeBall();
			}
			newBall = false;
			
			for (PrizeBrick brick : prizeBrickArray)
				brick.resumeBrick();
			
			for (Thread ballThread : ballThreadArray)
			{
				if (!ballThread.isAlive())
					ballThread.start();
			}
			for (Thread thread : prizeBrickThreadArray)
			{
				if (!thread.isAlive())
					thread.start();
			}
		}
	}
	
	/**
	 * Starts the next level.
	 */
	public void startNextLevel()
	{
		++level;
		resetBricks();
		Breakout.updateLevel(level);
	}
	
	/**
	 * Pauses game
	 */
	public void pauseGame()
	{
		if (!brickArray.isEmpty())
		{
			isPaused = true;
			for (Ball ball : ballArray)
				ball.pauseBall();
			for (PrizeBrick brick : prizeBrickArray)
				brick.pauseBrick();
		}
	}
	
	/**
	 * Creates new game, if superMode is true, Super Breakout mode is active
	 * @param superMode true if Super Breakout is selected
	 */
	public void newGame(boolean superMode)
	{
		endOfGame = false;
		newBall = true;
		isPaused = false;
		clearBallArrays();
		superBreakout = superMode;
		
		gamePaddle.resetPaddleWidth();
		
		ballArray.get(0).pauseBall();
		gameScore = 0;
		if (superBreakout) numLives = START_LIVES_SUPER;
		else numLives = START_LIVES;
		level = 1;
		Breakout.updateScore(gameScore);
		Breakout.updateLives(numLives);
		Breakout.updateLevel(level);
		ballArray.get(0).setY(gamePaddle.getY() - gameBall.getHeight());
		resetBricks();
		repaint();
	}
	
	/**
	 * Resets bricks
	 */
	public void resetBricks()
	{
		brickArray.clear();
		for(Thread thread: prizeBrickThreadArray)
		{
			thread.interrupt();
		}
		prizeBrickThreadArray.clear();
		
		
		for(int i = 0; i < NUM_BRICKS_COLUMN; i++)
		{
			for(int j = 0; j < NUM_BRICKS_ROW; j++)
			{
				int x = j* getWidth()/NUM_BRICKS_ROW;
				int y = i*BRICK_HEIGHT + BRICK_OFFSET;
				Brick newBrick;
				if(prizeBrickGenerator.nextInt(PRIZE_PROB) == PRIZE_PROB-1)
				{
					newBrick = new PrizeBrick(x, y, getWidth()/NUM_BRICKS_ROW, BRICK_HEIGHT);
					Thread prizeThread = new Thread((PrizeBrick)newBrick);
					prizeBrickThreadArray.add(prizeThread);
					prizeBrickArray.add((PrizeBrick)newBrick);
				}
				else
				{
					newBrick = new Brick(x, y, this.getWidth()/NUM_BRICKS_ROW, BRICK_HEIGHT);
				}
				brickArray.add(newBrick);
			}	
			
			for(Thread thread : prizeBrickThreadArray)
			{
				if (!thread.isAlive())
					thread.start();
			}
		}
	}
	
	/**
	 * Goes to the next level
	 */
	public void goToNextLevel()
	{
		repaint();
		newBall = true;
		clearBallArrays();
		gamePaddle.shortenWidth();
		ballArray.get(0).pauseBall();
		ballArray.get(0).setY(gamePaddle.getY() - gameBall.getHeight());
		
	}

	/**
	 * execute this Runnable
	 */
	public void run()
	{
		try
		{
			while (true)
			{
				if(!endOfGame)
				{
					if(!isPaused && !newBall)
					{
						for(int k = 0; k < ballArray.size(); k++)
						{
							gameBall = ballArray.get(k);
					
							checkWallsCollision();
							checkBrickCollision();
							checkPaddleCollision();
					
							//check for lost ball
							if(gameBall.getY() > this.getHeight())
							{
								--numLives;
								if (ballArray.size() == 1)
								{
									gameBall.setY(gamePaddle.getY() - gameBall.getHeight());
									gameBall.setX(gamePaddle.getCenterX() - .5*gameBall.getWidth());
									newBall = true;
									gameBall.pauseBall();
								}
								else 
								{
									ballArray.remove(k);
									ballThreadArray.get(k).interrupt();
									ballThreadArray.remove(k);
									
								}
								
								if (numLives < 0)
								{
									endOfGame = true;
								}
								else
								{
									Breakout.updateLives(numLives);
								}	
							}
						}
					}

					if(newBall)
					{
						gameBall = ballArray.get(0);
						gameBall.setX(gamePaddle.getX() + gamePaddle.getWidth()/2 - gameBall.getWidth()/2);
					}
					repaint();
				}
				Thread.sleep(DELAY);
			}
		}
		catch(InterruptedException exception)
		{}
			
	}
	
	/**
	 * Adds ball to screen only if in Super Breakout Mode
	 */
	public void addBall()
	{	
		if(superBreakout && ballArray.size() <= numLives)
		{
			Ball newBall = new Ball((int)(gamePaddle.getX()+ gamePaddle.getWidth()/2), 
				(int)(gamePaddle.getY() - BALL_DIAMETER), BALL_DIAMETER, DELAY);
			newBall.resumeBall();
			ballArray.add(newBall);
			Thread newBallThread = new Thread(newBall);
			newBallThread.start();
			ballThreadArray.add(newBallThread);
		}
		
	}
	
	/**
	 * Removes all but one balls from the ballArray and ballThreadArray
	 */
	private void clearBallArrays()
	{
		for(int l = ballArray.size() - 1; l > 0; l--)
		{
			ballArray.remove(l);
			ballThreadArray.get(l).interrupt();
			ballThreadArray.remove(l);
		}
	}
	
	/**
	 * Checks for brick collision, takes appropriate bounce.
	 */
	private void checkBrickCollision()
	{
		for(int i = brickArray.size() - 1; i >= 0; --i)
		{
			Brick brick = brickArray.get(i);
			if(gameBall.intersects(brick))
			{	
				if (brick instanceof PrizeBrick)
				{
					numLives++;
					Breakout.updateLives(numLives);
					extraLife = true;
				}
				
				brickArray.remove(i);
				if(Math.abs(gameBall.getY() - (brick.getY() + BRICK_HEIGHT)) <= HIT_MARGIN)
				{
					gameBall.bounceDown();									
				}
				else if (Math.abs(gameBall.getY() + gameBall.getHeight() - brick.getY()) <= HIT_MARGIN)
				{
					gameBall.bounceUp();
				}
				else if (Math.abs(gameBall.getX() + gameBall.getWidth() - brick.getX()) <= HIT_MARGIN)
				{
					gameBall.bounceLeft();
				}
				else
				{
					gameBall.bounceRight();
				}
				
				gameScore += (10 * level * ballArray.size());
				Breakout.updateScore(gameScore);
				if (brickArray.isEmpty())
				{
					goToNextLevel();
				}
			}
		}

		
	}
	
	/**
	 * Checks for paddle collision, ball bounces up if paddle is intersected.
	 */
	private void checkPaddleCollision()
	{
		if(gameBall.intersects(gamePaddle))
		{
			gameBall.bounceUp();
		}

	}
	
	/**
	 * Checks for wall and ceiling collision and takes appropriate bounce.
	 */
	private void checkWallsCollision()
	{
		if ((gameBall.getX() + gameBall.getHeight()) >= getWidth())
		{
			gameBall.bounceLeft();
		}
		else if(gameBall.getX() <= 0)
		{
			gameBall.bounceRight();
		}

		if (gameBall.getY() <= 0)
		{
			gameBall.bounceDown();
		}
	}
	
	/**
	 * Creates mouse listener for paddle controls and releasing ball.
	 */
	private void setMouseControls()
	{
		//releases ball from paddle
		class BallReleaseListener implements MouseListener
		{
			public void mouseClicked(MouseEvent e) {
	
			}
			public void mouseEntered(MouseEvent e) {}
			public void mouseExited(MouseEvent e) {}
			public void mousePressed(MouseEvent e) {
				
				if(!newBall && !isPaused)
				{
					addBall();		
				}
				
				if (brickArray.isEmpty())
				{
					startNextLevel();
				}
				else
				{
					resumeGame();
				}
				
			}
			public void mouseReleased(MouseEvent e) {}
			
		}
		//moves paddle with mouse
		class PaddleMovementListener implements MouseMotionListener
		{
			public void mouseDragged(MouseEvent e) 
			{
			}

			public void mouseMoved(MouseEvent e)
			{
				int x = e.getX();
				setPaddleX(x);
			}

		}
				
		MouseMotionListener movementListener = new PaddleMovementListener();
		addMouseMotionListener(movementListener);		
		
		MouseListener ballReleaseListener = new BallReleaseListener();
		addMouseListener(ballReleaseListener);
	}
	
	
}




