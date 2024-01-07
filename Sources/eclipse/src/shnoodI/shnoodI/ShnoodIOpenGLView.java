package shnoodI;

import android.widget.RemoteViews.ActionException;

public class ShnoodIOpenGLView {

	public  Event EventHandler DrawGameFrame;

    public OpenGLView() : base()
    {
        this.KeyDown += new KeyEventHandler(OurView_OnKeyDown);
    }

    public override void glDraw()
    {
        if (DrawGameFrame != null)
            DrawGameFrame(this, EventArgs.Empty);

        this.SwapBuffer();
    }
    protected override void InitGLContext()
    {
        //GL.glShadeModel(GL.GL_SMOOTH);         // Set Smooth Shading                 
        //GL.glClearColor(0.0f, 0.0f, 0.0f, 0.5f);     // BackGround Color         
        //GL.glClearDepth(1.0f);                 // Depth buffer setup             
        //GL.glEnable(GL.GL_DEPTH_TEST);         // Enables Depth Testing             
        //GL.glDepthFunc(GL.GL_LEQUAL);             // The Type Of Depth Test To Do     
        //GL.glHint(GL.GL_PERSPECTIVE_CORRECTION_HINT, GL.GL_NICEST);     /* Really Nice Perspective Calculations */
    }
    protected override void OnSizeChanged(EventArgs e)
    {
        base.OnSizeChanged(e);

        //Size s = Size;
        //double aspect_ratio = (double)s.Width / (double)s.Height;
        //GL.glMatrixMode(GL.GL_PROJECTION); // Select The Projection Matrix
        //GL.glLoadIdentity(); // Reset The Projection Matrix

        //// Calculate The Aspect Ratio Of The Window
        //GL.gluPerspective(45.0f, aspect_ratio, 0.1f, 100.0f);

        //GL.glMatrixMode(GL.GL_MODELVIEW); // Select The Modelview Matrix
        //GL.glLoadIdentity();// Reset The Modelview Matrix

        Size s = this.Size;
        double XSize = s.Width, YSize = s.Height;
        GL.glMatrixMode (GL.GL_PROJECTION);
        GL.glLoadIdentity ();
        GL.glOrtho (0, XSize, YSize, 0, 0, 1);
        GL.glDisable(GL.GL_DEPTH_TEST);
        GL.glMatrixMode (GL.GL_MODELVIEW);
    }
    protected void OurView_OnKeyDown(object Sender, KeyEventArgs kea)
    {

        if (kea.KeyCode == Keys.Q && kea.Modifiers == Keys.Shift)
        {
            Application.Exit();
        }
    }
	
}
