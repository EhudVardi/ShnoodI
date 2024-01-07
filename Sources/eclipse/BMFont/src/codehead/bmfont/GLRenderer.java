package codehead.bmfont;

import codehead.cbfg.*;

import java.io.IOException;
import java.util.Random;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import android.content.Context;
import android.opengl.GLSurfaceView;

public class GLRenderer implements GLSurfaceView.Renderer {
	
    private TexFont fnt;
    private Context mContext;
    private Quad qd;
    private int tex;
    private float angle;
    private Random rand;
    
	public GLRenderer(Context context)
	{
	 mContext = context;
	 qd = new Quad();
	 angle = 180.0f;
	}
	
	public void onSurfaceCreated(GL10 gl, EGLConfig config) 
	{
     gl.glDisable(GL10.GL_DITHER);
     gl.glHint(GL10.GL_PERSPECTIVE_CORRECTION_HINT, GL10.GL_FASTEST);

     gl.glClearColor(.0f, .0f, .0f, 1);
     gl.glShadeModel(GL10.GL_SMOOTH);
     gl.glDisable(GL10.GL_DEPTH_TEST);
     gl.glEnable(GL10.GL_TEXTURE_2D);
        
     // Create font
     fnt = new TexFont(mContext,gl);
     
     // Init RNG
     rand = new Random();


     // Load font file from Assets
     try
     {
      // Note, this is an 8bit BFF file and will be used as alpha channel only
      fnt.LoadFont("Arial-alpha.bff",gl); 
     } 
     catch (IOException e) 
     {
      e.printStackTrace();
     }
		
     // Load texture for backgroud quad
     tex = TextureLoader.loadTexture(gl, mContext, R.drawable.droid);
                
	}    
    
	public void onDrawFrame(GL10 gl) 
	 {
      gl.glClear(GL10.GL_COLOR_BUFFER_BIT | GL10.GL_DEPTH_BUFFER_BIT);

      gl.glMatrixMode(GL10.GL_MODELVIEW);
      gl.glLoadIdentity();
        
      gl.glBindTexture(GL10.GL_TEXTURE_2D, tex);
        
      //gl.glTranslatef(160.0f, 240.0f, 0.0f);
      //gl.glScalef(20.0f,20.0f,20.0f);
      //gl.glScalef(1.0f,1.0f,1.0f);
      //gl.glColor4f(0.25f, 0.25f, 0.25f, 1.0f);
      //gl.glRotatef(angle,0.0f,0.0f,1.f);
      //angle+=0.2f;
        
      //qd.draw(gl);
      
      
      //gl.glDisable(GL10.GL_DEPTH_TEST);
 	 
 	 
  	  //gl.glEnable(GL10.GL_TEXTURE_2D);
      
      gl.glEnable(GL10.GL_BLEND);
      gl.glBlendFunc(GL10.GL_SRC_ALPHA, GL10.GL_ONE_MINUS_SRC_ALPHA);
         
 	
      
      // Multi-coloured fonts on the fly are achieved by using the cursor to maintain the text position
      // and changing the polygon colour for each new block of text.   
      fnt.SetCursor(2, 250);
      fnt.SetPolyColor(1.0f, 0.0f, 0.0f);
      fnt.Print(gl, "Red and ");
      fnt.SetPolyColor(1.0f, 1.0f, 0.0f);
      fnt.Print(gl, "Yellow and ");
      fnt.SetPolyColor(1.0f, 0.5f, 0.5f);
      fnt.Print(gl, "Pink and ");
      fnt.SetPolyColor(0.0f, 1.0f, 0.0f);
      fnt.Print(gl, "Green");
      
      fnt.SetCursor(40,200);
      fnt.SetPolyColor(0.75f, 0.0f, 0.75f);
      fnt.Print(gl, "Purple and ");
      fnt.SetPolyColor(1.0f, 0.5f, 0.0f);
      fnt.Print(gl, "Orange and ");
      fnt.SetPolyColor(0.0f, 0.0f, 1.0f);
      fnt.Print(gl, "Blue");
      
      fnt.SetCursor(40,150);
      fnt.SetPolyColor(1.0f, 1.0f, 1.0f);
      fnt.Print(gl, "CBFG can sing a ");
      
      // This may induce vomiting or nausea.
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "R");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "A");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "I");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "N");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "B");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "O");
      fnt.SetPolyColor(rand.nextFloat(), rand.nextFloat(), rand.nextFloat());
      fnt.Print(gl, "W");
     
	 }

	public void onSurfaceChanged(GL10 gl, int width, int height) 
	{
	 gl.glViewport(0, 0, width, height);

	 // Select and reset the projection matrix
	 gl.glMatrixMode(GL10.GL_PROJECTION);
     gl.glLoadIdentity();
	
     // We're using an ortho view for now
     gl.glOrthof(0.0f, 320.0f, 480.0f, 0.0f, -1.0f, 100.0f);
		
 	 // Select and reset the modelview matrix
	 gl.glMatrixMode(GL10.GL_MODELVIEW);
	 gl.glLoadIdentity();
		
	}



}
