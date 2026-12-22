package src.planet;

public class Planet {
    private static int instance; 
    private final int id;
    private String name;
    private int nbMoon;


    // 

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


    // Setter

    public void setName(String newName){
        if (newName instanceof String){
            this.name = newName;
        }
    }

    public void setNbMoon(int nbMoon){
        this.nbMoon = nbMoon;
    }


    // Méthodes
    public String toString(){
        return "\nName : " + this.getName() +
                "\nNombre de satellite : " + this.nbMoon +
                "\nID : " + id;
    }

}
