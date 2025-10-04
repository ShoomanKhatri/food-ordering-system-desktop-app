/**
 * Created by suman
 */
public enum Cheese {
    CHEDDAR, BRIE, SWISS, AMERICAN_CHEESE, PEPPER_JACK, BLUE_CHEESE, VEGAN_CHEDDAR, PROVOLONE, NA;

    public String toString(){
        return switch (this) {
            case CHEDDAR -> "Cheddar Cheese";
            case BRIE -> "Brie";
            case SWISS -> "Swiss Cheese";
            case AMERICAN_CHEESE -> "American Cheese";
            case PEPPER_JACK -> "Pepper Jack";
            case BLUE_CHEESE -> "Blue Cheese";
            case VEGAN_CHEDDAR -> "Vegan Cheddar";
            case PROVOLONE -> "Provolone Cheese";
            case NA -> "I don't mind";
        };
    }
}
