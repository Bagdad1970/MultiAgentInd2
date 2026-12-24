package io.github.bagdad.util;

import io.github.bagdad.model.IFormattable;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
public final class ItemsFormatter {

    public static String format(List<?> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            Object item = items.get(i);
            sb.append(item instanceof IFormattable f ? f.format() : String.valueOf(item));
        }
        sb.append("]");
        return sb.toString();
    }
}