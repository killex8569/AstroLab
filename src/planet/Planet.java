package src.planet;

public class Planet {
    private static int instance; 
    private final int id;
    private String name;
    private double temperaturePlanet;
    private double circumference;
    private boolean isSolid;
    private int nbMoon;


    // Constructeur

    public Planet(String name, int nbMoon){
        this.name = name;
        this.nbMoon = nbMoon;

        // incrémentation
        this.id = instance;
        instance++;
    }

    // Getter 

    public static int getInstance(){
        return Planet.instance;
    }

    public String getName(){
        return this.name;
    }
    public int getNbMoon(){
        return this.nbMoon;
    }

    public double getTemperaturePlanet(){
        return this.temperaturePlanet;
    }

    public double getCircumference(){
        return this.circumference;
    }

    public boolean getIsSolid(){
        return this.isSolid;
    }


    // Setter

    public void setName(String newName){
        if (newName instanceof String){
            this.name = newName;
        }
    }

    public void setNbMoon(int nbMoon){
        this.nbMoon = nbMoon;
    }

    public void setTemperaturePlanet(double temperaturePlanet){
        this.temperaturePlanet = temperaturePlanet;
    }

    public void setCircumference(double circumference){
        this.circumference = circumference;
    }

    public void setIsSolid(boolean isSolid){
        this.isSolid = isSolid;
    }


    // Méthodes

    public static void generatePlanet(){

    }

    public String toString(){
        return "\nName : " + this.getName() +
                "\nNombre de satellite : " + this.nbMoon +
                "\nID : " + id;
    }

}
