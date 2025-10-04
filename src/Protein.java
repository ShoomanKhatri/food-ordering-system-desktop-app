/**
 * Created by suman
 */
public enum Protein {
    BEEF, CHICKEN, VEGAN, NA;

    public String toString(){
        return switch (this) {
            case BEEF -> "Beef";
            case CHICKEN -> "Chicken";
            case VEGAN -> "Vegan";
            case NA -> "I don't mind";
        };
    }


}
