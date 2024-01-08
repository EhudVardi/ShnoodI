package shnoodI.Common.GameObjects;

import shnoodI.Common.Constants.Variables;
import shnoodI.Common.Enums.BallState;
import shnoodI.Common.Enums.BallType;
import shnoodI.Common.Geometry.Vector2d;

    public class Ball
    {
    	
    	private int colorIndex = 1;
    	
        public Vector2d Location; 
        public Vector2d Speed; 
        public Vector2d SpeedP; 

        public double Radious; 
        public double Mass; 

        public int Health; 
        public int Color; 

        public BallState State; 
        public BallType Type; 

        public Boolean IsInvincible; 

        public Ball(Ball b)
        {
            this.Location = new Vector2d(b.Location);
            this.Speed = new Vector2d(b.Speed);
            this.SpeedP = new Vector2d(b.SpeedP);
            this.Radious = b.Radious;
            this.Mass = b.Mass;
            this.Health = b.Health;
            this.Color = b.Color;
            this.State = b.State;
            this.Type = b.Type;
            this.IsInvincible = b.IsInvincible;
        }

        public Ball()
        {

        }
        
        public void nextColor()
        {
        	colorIndex = (colorIndex + 1) % Variables.Colors.length;
        	this.Color = Variables.Colors[colorIndex];
        }

		public void MergeWith(Ball b2) {
			
			//this.Radious += b2.Radious*0.1;
            this.Mass += b2.Mass;
            this.Health += b2.Health; 
            
            b2.State = BallState.Dead;
            
		}
    }

    

    


    

    

    


    

    
    

    
