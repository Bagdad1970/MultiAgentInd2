package io.github.bagdad.model;

import io.github.bagdad.util.ItemsFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Receipt implements Serializable, IFormattable {
    private static final long serialVersionUID = 1L;

    private List<OrderItem> items;
    private double total;

    @Override
    public String format() {
        return "Receipt:\n"
                + "  items=" + ItemsFormatter.format(items) + "\n"
                + "  total=" + total;
    }
}