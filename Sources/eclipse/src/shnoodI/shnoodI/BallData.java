package shnoodI;


import android.graphics.Color;


    public class BallData
    {
        public vector2d Location; 
        public vector2d Speed; 
        public vector2d SpeedP; 

        public double Radious; 
        public double Mass; 

        public int Health; 
        public Color Color; 

        public BallState State; 
        public BallType Type; 

        public Boolean IsInvincible; 

        BallData(BallData b)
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

        public BallData()
        {

        }
    }

    

    


    

    

    


    

    
    

    
