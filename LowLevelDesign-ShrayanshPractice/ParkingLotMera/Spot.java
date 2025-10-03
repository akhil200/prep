public class Spot{
    Location location;//x,y,floorNum
    Bool isAvailable;
    SpotType spotType;//enum
    int userid;
    int vehichleID;
    public Bool assignVehichle(Vehichle vehichle){
        this.vehichleID=vehichle.getID();
        this.isAvailable=false;
        return true;
    }
    public Bool releaseSpot(){
        this.isAvailable=true;
        this.vehichleID=null;
        return true;
    }
}