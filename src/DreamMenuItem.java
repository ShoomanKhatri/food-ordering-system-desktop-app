import java.util.*;

public class DreamMenuItem {
    /**
     * Created by suman
     */
    private final Map<Filter,Object> filterMap;
    private final double minPrice;
    private final double maxPrice;

    public DreamMenuItem(Map<Filter, Object> filterMap, double minPrice, double maxPrice) {
        this.filterMap=new LinkedHashMap<>(filterMap);
        this.minPrice=minPrice;
        this.maxPrice=maxPrice;
    }
    public DreamMenuItem(Map<Filter, Object> filterMap) {
        this.filterMap=new LinkedHashMap<>(filterMap);
        this.minPrice=-1;
        this.maxPrice=-1;
    }

    public Map<Filter, Object> getAllFilters() {
        return new LinkedHashMap<>(filterMap);
    }
    public Object getFilter(Filter key){return getAllFilters().get(key);}
    public double getMinPrice() {
        return minPrice;
    }
    public double getMaxPrice() {
        return maxPrice;
    }

    public String getInfo(){
        StringBuilder description = new StringBuilder();
        StringBuilder extras = new StringBuilder("\nExtras: ");
        for(Filter key: filterMap.keySet()) {
            if(getFilter(key) instanceof Collection<?>){
                description.append("\n").append(key).append(":");
                for(Object x:((Collection<?>) getFilter(key)).toArray()) description.append("\n").append(" --> ").append(x);
            }
            else if(getFilter(key).equals(true)) extras.append(key).append(", ");
            else if(!getFilter(key).equals(false)) description.append("\n").append(key).append(": ").append(getFilter(key));
        }
        description.append(extras.substring(0,extras.length()-2));
        return description.toString();
    }

    public boolean matches(DreamMenuItem dreamMenuItem){
        for(Filter key : dreamMenuItem.getAllFilters().keySet()) {
            Object searchValue = dreamMenuItem.getFilter(key);
            Object itemValue = this.getFilter(key);

            // Treat "I don't mind" as a wildcard (skip this filter)
            if (searchValue instanceof String && ((String)searchValue).equalsIgnoreCase("I don't mind")) {
                continue;
            }
            if (searchValue instanceof Collection<?> && ((Collection<?>)searchValue).contains("I don't mind")) {
                continue;
            }

            // If search has a value but item doesn't have this filter, exclude the item
            if (itemValue == null) {
                return false;
            }

            if (itemValue instanceof Collection<?> && searchValue instanceof Collection<?>) {
                // For all filters including protein: use intersection (OR condition)
                // This means item needs to have at least one of the searched values
                Set<String> itemSet = new HashSet<>();
                for (Object o : (Collection<?>)itemValue) itemSet.add(o.toString().toLowerCase());
                Set<String> searchSet = new HashSet<>();
                for (Object o : (Collection<?>)searchValue) searchSet.add(o.toString().toLowerCase());
                itemSet.retainAll(searchSet);
                if (itemSet.isEmpty()) return false;
            } else if (itemValue instanceof Collection<?>) {
                // Search value is a string, item is a set
                String searchStr = searchValue.toString().toLowerCase();
                boolean found = false;
                for (Object o : (Collection<?>)itemValue) {
                    if (o.toString().toLowerCase().equals(searchStr)) {
                        found = true;
                        break;
                    }
                }
                if (!found) return false;
            } else if (searchValue instanceof Collection<?>) {
                // Item value is a string, search is a set
                // Check if item matches any of the search values (OR condition)
                String itemStr = itemValue.toString().toLowerCase();
                boolean found = false;
                for (Object o : (Collection<?>)searchValue) {
                    if (o.toString().toLowerCase().equals(itemStr)) {
                        found = true;
                        break;
                    }
                }
                if (!found) return false;
            } else {
                // Both are single values, compare as strings (case-insensitive)
                if (!itemValue.toString().equalsIgnoreCase(searchValue.toString())) return false;
            }
        }
        return true;
    }



}
