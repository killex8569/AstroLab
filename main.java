// Import ressources
import src.planet.Earth;
import src.planet.Planet;



public class main {
    public static void main(String[] args) {
        System.out.println("Bonjour !");

        // Déclaration des planètes 

        src.planet.Planet maPlanet = new src.planet.Planet("terre", 1);
        System.out.println(maPlanet.toString());

        src.planet.Planet maPlanet2 = new src.planet.Planet("Mars", 2);
        System.out.println(maPlanet2.toString());

        src.planet.Planet maPlanet3 = new src.planet.Planet("Jupiter", 8);
        System.out.println(maPlanet3.toString());
    }

}