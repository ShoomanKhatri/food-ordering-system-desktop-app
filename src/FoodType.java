public enum FoodType {
    /**
     * Created by suman
     */
    BURGER,SALAD;

    public String toString(){
        return switch (this) {
            case BURGER -> "Burger";
            case SALAD -> "Salad";
        };
    }
}












