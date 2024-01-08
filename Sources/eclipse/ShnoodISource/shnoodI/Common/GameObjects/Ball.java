package shnoodI.Common.GameObjects;

import shnoodI.Common.GameEnums.BallState;
import shnoodI.Common.GameEnums.BallType;
import shnoodI.Common.Geometry.vector2d;


    public class Ball
    {
        public vector2d Location; 
        public vector2d Speed; 
        public vector2d SpeedP; 

        public double Radious; 
        public double Mass; 

        public int Health; 
        public int Color; 

        public BallState State; 
        public BallType Type; 

        public Boolean IsInvincible; 

        public Ball(Ball b)
        {
            this.Location = new vector2d(b.Location);
            this.Speed = new vector2d(b.Speed);
            this.SpeedP = new vector2d(b.SpeedP);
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
    }

    

    


    

    

    


    

    
    

    
