package utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class SetIntersectionUtil {
    private SetIntersectionUtil() {
    }

    public static <T> List<T> intersect(List<T> first, List<T> second) {
        List<T> result = new ArrayList<>();
        if (first == null || second == null || first.isEmpty() || second.isEmpty()) {
            return result;
        }

        HashMap<T, Integer> counts = new HashMap<>();
        for (T item : first) {
            counts.put(item, counts.getOrDefault(item, 0) + 1);
        }

        for (T item : second) {
            Integer count = counts.get(item);
            if (count != null && count > 0) {
                result.add(item);
                counts.put(item, count - 1);
            }
        }

        return result;
    }
}
