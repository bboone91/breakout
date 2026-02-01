package dksbmb;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;

/**
 * Main Class for breakout game.
 * @author David Schoonover & Brad Boone
 */
public class Breakout{
	
	//declare constants
	private static final int FRAME_WIDTH = 600;
	private static final int FRAME_HEIGHT = 450;
	
	//declare fields
	private static JFrame frame;
	private static JPanel controlPanel;
	private static JLabel scoreLabel;
	private static JLabel livesLabel;
	private static JLabel levelLabel;
	private static JButton startButton;
	private static JButton pauseButton;
	private static JButton newGameButton;
	private static JButton quitButton;
	private static JRadioButton breakoutButton;
	private static JRadioButton superBreakoutButton;
	private static GameComponentRunnable breakoutGame;
	private static Thread game;
	
	public static void main(String[] args)
	{
		frame = new JFrame();
		
		frame.setSize(FRAME_WIDTH, FRAME_HEIGHT);
		frame.setTitle("Breakout");
		//frame.setResizable(false);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		controlPanel = createControlPanel();
		frame.add(controlPanel, BorderLayout.EAST);
		
		System.out.println(controlPanel.getWidth());
		breakoutGame = new GameComponentRunnable(frame.getWidth() - controlPanel.getWidth(), frame.getHeight());
		game = new Thread(breakoutGame);
		
		frame.add(breakoutGame, BorderLayout.CENTER);
		frame.setVisible(true);
		
		game.start();	
	}
	
	/**
	 * Creates the side panel
	 * @return The control panel to be added to the frame
	 */
	public static JPanel createControlPanel()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(3,1));
		panel.setBorder(new TitledBorder(new EtchedBorder()));
		
		//1st panel
		JPanel statPanel = new JPanel();
		statPanel = createStatPanel();
		
		//2nd panel
		JPanel modePanel = new JPanel();
		modePanel = createModePanel();
		
		//3rd panel
		JPanel buttonPanel = new JPanel();
		buttonPanel = createButtonPanel();
		
		//add smaller panels to big panel
		panel.add(statPanel);
		panel.add(modePanel);
		panel.add(buttonPanel);
		
		return panel;
	}
	
	/**
	 * Creates panel for score and lives left
	 * @return The panel containing score and lives
	 */
	public static JPanel createStatPanel()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(3,1));
		panel.setBorder(new TitledBorder(new EtchedBorder(), new String("Stats")));		
		scoreLabel = new JLabel("Score :");
		livesLabel = new JLabel("Lives :");
		levelLabel = new JLabel("Level :");
		panel.add(scoreLabel);
		panel.add(livesLabel);
		panel.add(levelLabel);
		
		return panel;
	}
	
	/**
	 * Creates panel for switching game mode, must press new game update game mode.
	 * @return Game Mode panel
	 */
	public static JPanel createModePanel()
	{
		
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(5,1));
		panel.setBorder(new TitledBorder(new EtchedBorder(), new String("Mode")));		
		
		breakoutButton = new JRadioButton(new String("Breakout"));
		superBreakoutButton = new JRadioButton(new String("Super Breakout"));
		
		breakoutButton.setSelected(true);
		
		ButtonGroup group = new ButtonGroup();
		group.add(breakoutButton);
		group.add(superBreakoutButton);
		
		JLabel label1 = new JLabel("      - one ball");
		JLabel label2 = new JLabel("      - click to add ball");
		JLabel label3 = new JLabel("New Game updates");
		
		panel.add(breakoutButton);
		panel.add(label1);
		panel.add(superBreakoutButton);
		panel.add(label2);
		panel.add(label3);
		
		return panel;
	}
	
	/**
	 * Creates panel for game buttons, Pause, Resume, New Game, and Quit Game
	 * @return finished button panel
	 */
	public static JPanel createButtonPanel()
	{
		//For Pause Button
		class PauseButtonListener implements ActionListener
		{

			public void actionPerformed(ActionEvent event) {
				breakoutGame.pauseGame();
			}
			
		}
		
		//For Resume Button
		class StartButtonListener implements ActionListener
		{

			public void actionPerformed(ActionEvent event) 
			{
				breakoutGame.resumeGame();
			}
			
		}
		
		//For NewGame Button
		class NewGameButtonListener implements ActionListener
		{

			public void actionPerformed(ActionEvent event) {
				Boolean superMode = new Boolean(superBreakoutButton.isSelected());
				breakoutGame.newGame(superMode);
			}
			
		}
		
		//For Quit button
		class QuitButtonListener implements ActionListener
		{
			public void actionPerformed(ActionEvent event) {
				System.exit(0);
			}
		}
		
		ActionListener pauseListener = new PauseButtonListener();
		ActionListener startListener = new StartButtonListener();
		ActionListener newGameListener = new NewGameButtonListener();
		ActionListener quitGameListener = new QuitButtonListener();
		
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(4,1));
		panel.setBorder(new TitledBorder(new EtchedBorder(), new String("Options")));
		startButton = new JButton("Start/Resume");
		startButton.addActionListener(startListener);
		pauseButton = new JButton("Pause");
		pauseButton.addActionListener(pauseListener);
		newGameButton = new JButton("New Game");
		newGameButton.addActionListener(newGameListener);
		quitButton = new JButton("Quit");
		quitButton.addActionListener(quitGameListener);
		panel.add(startButton);
		panel.add(pauseButton);
		panel.add(newGameButton);
		panel.add(quitButton);
		
		return panel;
	}
	
	/**
	 * Updates the score JLabel
	 * @param gameScore The current game's score
	 */
	public static void updateScore(int gameScore)
	{
		scoreLabel.setText(
				"Score : " + Integer.toString(gameScore));
	}
	
	/**
	 * Updates the Lives JLabel
	 * @param numLives The number of lives remaining
	 */
	public static void updateLives(int numLives)
	{
		livesLabel.setText(
				"Lives Left  : " + Integer.toString(numLives));
	}
	
	/**
	 * Updates the Level JLabel
	 * @param level The current level
	 */
	public static void updateLevel(int level)
	{
		levelLabel.setText(
				"Level : " + Integer.toString(level));
	}

}
