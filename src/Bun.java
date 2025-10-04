/**
 * Created by Suman
 */
public enum Bun {
    SIGNATURE, BRIOCHE, MULTI_GRAIN, WHOLEMEAL, RYE, NA;

    public String toString(){
        return switch (this) {
            case SIGNATURE -> "Signature";
            case BRIOCHE -> "Brioche";
            case MULTI_GRAIN -> "Multi-grain";
            case WHOLEMEAL -> "Wholemeal";
            case RYE -> "Rye";
            case NA -> "I don't mind";
        };
    }
}
