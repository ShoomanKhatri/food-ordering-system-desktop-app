/**
 * Created by suman
 */
public enum Dressing {
    RANCH,FRENCH,ITALIAN,GREEN_GODDESS,NA;

    public String toString(){
        return switch (this) {
            case RANCH -> "Ranch";
            case FRENCH -> "French";
            case ITALIAN -> "Italian";
            case GREEN_GODDESS -> "Green goddess";
            case NA -> "I don't mind...";
        };
    }

}
