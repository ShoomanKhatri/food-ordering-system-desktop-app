/**
 * Created by suman
 */
public enum LeafyGreens {
    LETTUCE, BUTTER_LETTUCE, OAK_LETTUCE, COS_LETTUCE, ROCKET, SPINACH, KALE, MIXED_LETTUCE, NA;

    public String toString(){
        return switch (this) {
            case LETTUCE -> "Lettuce";
            case BUTTER_LETTUCE -> "Butter lettuce";
            case OAK_LETTUCE -> "Oak lettuce";
            case COS_LETTUCE -> "Cos lettuce";
            case ROCKET -> "Rocket";
            case SPINACH -> "Spinach";
            case KALE -> "Kale";
            case MIXED_LETTUCE -> "Mixed lettuce";
            case NA -> "I don't mind...";
        };
    }
}
