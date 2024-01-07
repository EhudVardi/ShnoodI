package convertedCode;

import shnoodI.ShndI.ShnoodIGame;
import android.graphics.Color;
import android.graphics.Point;

public class ShnoodIWindow {

	private ShnoodIGame game;
    //private OpenGLView view;
    

    private double fps = 40;
    private long ticksAtLastRender = 0;
    private long timerTicks = 0;
    
    ShnoodIWindow()
    {

        //initiate window controls InitializeComponent();

        /*initialize view and connecting it to the panel
        this.view = new OpenGLView();
        this.view.Parent = pnl_canvas;
        pnl_canvas.Controls.Add(this.view);
        this.view.Dock = DockStyle.Fill; // Will fill whole form
        this.view.DrawGameFrame += new EventHandler(view_DrawGameFrame);
        this.view.MouseDown += new System.Windows.Forms.MouseEventHandler(this.pnl_canvas_MouseDown);
        this.view.MouseMove += new System.Windows.Forms.MouseEventHandler(this.pnl_canvas_MouseMove);
        //this.view.MouseUp += new System.Windows.Forms.MouseEventHandler(this.pnl_canvas_MouseUp);
        this.view.KeyDown += new KeyEventHandler(view_KeyDown);
        */
        
    	
        //init game selection// cb_gameSetSelection.SelectedIndex = 2;


        //call init new game// this.btn_newGame_Click(this, EventArgs.Empty);
        // call resizing for the first time// pnl_canvas_Resize(this, EventArgs.Empty);
        

        
    }

    /* handle draw frame event -> call draw scene
    void view_DrawGameFrame(Object sender, EventArgs e)
    {
        OpenGLDraw.Draw2DScene(game);
    }
     */
    
    //note 3
    //note 5
    //note 6
    
    /* main game loop
    private void timer1_Tick(Object sender, EventArgs e)
    {

        double elapsed = timerTicks - ticksAtLastRender;
        double frameTime = (double)TimeSpan.TicksPerSecond / fps;

        game.gameTime += (int)elapsed;


        if (elapsed < frameTime)
        {
            lbl_gameTime.ForeColor = game.turnQueue.Current().Color;
            if (game.gameState == GameState.End)
            {
                Player winner = game.turnQueue.GetWinner();
                lbl_gameTime.Text = string.Format("{0} Wins. Score {1}", winner.Name, winner.Score);
                game.gameState = GameState.Stop;
            }
            else
            {
                lbl_gameTime.Text = string.Format("{0}'s Turn. S= {1}", game.turnQueue.Current().Name, game.turnQueue.Current().Score);
            }
            ticksAtLastRender = timerTicks;

            double ttc = game.DoGameLoop();

            this.view.glDraw();

            Thread.Sleep((int)((frameTime - elapsed) / (double)TimeSpan.TicksPerMillisecond * ttc));
        }

        timerTicks++;
    }
*/

    /* handling input - sizing of fire vector, through mouse movements
    private void pnl_canvas_MouseDown(object sender, MouseEventArgs e)
    {
        if (e.Button == System.Windows.Forms.MouseButtons.Left)
            game.pick = new vector2d(e.X, e.Y);

    }

    private void pnl_canvas_MouseMove(object sender, MouseEventArgs e)
    {
        if (e.Button == System.Windows.Forms.MouseButtons.Left)
            game.release = new vector2d(e.X, e.Y);

    }
*/

    //note 7
    
/* handling input - rotation of fire vector, through keys
    void view_KeyDown(object sender, KeyEventArgs e)
    {
        if (e.KeyValue == (int)Keys.Space)
        {
            game.FireCue();

        }

        double rotateAngleSlow = Math.PI / 16000;
        double rotateAngleMedium = Math.PI / 1800;
        double rotateAngleFast = Math.PI / 60;
        double resizeRate = 0.05;

        if (e.KeyValue == (int)Keys.NumPad3)
        {
            game.rotatePickReleaseLeft(rotateAngleSlow);
        }
        else if (e.KeyValue == (int)Keys.NumPad6)
        {
            game.rotatePickReleaseLeft(rotateAngleMedium);
        }
        else if (e.KeyValue == (int)Keys.NumPad9)
        {
            game.rotatePickReleaseLeft(rotateAngleFast);
        }
        else if (e.KeyValue == (int)Keys.NumPad1)
        {
            game.rotatePickReleaseRight(rotateAngleSlow);
        }
        else if (e.KeyValue == (int)Keys.NumPad4)
        {
            game.rotatePickReleaseRight(rotateAngleMedium);
        }
        else if (e.KeyValue == (int)Keys.NumPad7)
        {
            game.rotatePickReleaseRight(rotateAngleFast);
        }
        else if (e.KeyValue == (int)Keys.NumPad8)
        {
            game.GrowPickRelease(resizeRate);
        }
        else if (e.KeyValue == (int)Keys.NumPad2)
        {
            game.ShrinkPickRelease(resizeRate);
        }
    }
    */

    /* instantiate new game
    private void btn_newGame_Click(Object sender, EventArgs e)
    {
        try
        {
            game = new ShnoodIGame();
            int ballSize = 15;
            int startHP = Convert.ToInt32(tb_startHpValue.Text);
            game.friction = Convert.ToDouble(tb_friction.Text);

            int PotSize = (int)((double)ballSize * 1.1);

            ResizeBoxSize();
            
            BallData cue = game.BallSet_Single(ballSize, startHP, new Point(game.maxX / 2, game.maxY - 6 * (int)ballSize), Color.WHITE);
            game.bd.add(cue);
            for (int i = 0; i < game.turnQueue.Count(); i++)
            {
                Point location = new Point(game.maxX / (game.turnQueue.Count() + 1) * (i + 1) , 6 * (int)ballSize);
                Vector<BallData> playerNBalls = game.BallSet_Snooker(5, ballSize, startHP, location, game.turnQueue.turn.ElementAt(i).Color);
                game.bd.AddRange(playerNBalls);
                game.turnQueue.turn.ElementAt(i).OwnedBalls = playerNBalls;

            }

            game.Table_PoolTable((0.6 * (double)PotSize), PotSize);
            game.ballPeakHealth = startHP;

            game.gameTime = 0;
            
            this.view.Focus();
        }
        catch (Exception)
        {
        }
    }
    */
    
    
    /* containing windows resize event
    private void pnl_canvas_Resize(Object sender, EventArgs e)
    {
        this.ResizeBoxSize();

    }

	*/

    /* resize of max gameboard dimention
    private void ResizeBoxSize()
    {

        game.maxX = pnl_canvas.Width;
        game.maxY = pnl_canvas.Height;

        
    }

    */
}
