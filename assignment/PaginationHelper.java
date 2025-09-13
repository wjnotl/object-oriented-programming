package assignment;

import java.util.ArrayList;

public class PaginationHelper {
    public static int getTotalPages(int pageSize, int itemsSize) {
        return (int) Math.ceil((double) itemsSize / pageSize);
    }

    public static <T> ArrayList<T> getPaginatedItems(int page, int pageSize, ArrayList<T> items) {
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, items.size());

        if (start >= items.size() || start < 0) {
            return new ArrayList<>(); // return empty if page is out of bounds
        }

        return new ArrayList<>(items.subList(start, end));
    }
}
