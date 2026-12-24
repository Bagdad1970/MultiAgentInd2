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
public class Order implements Serializable, IFormattable {
    private static final long serialVersionUID = 1L;

    private List<OrderItem> items;

    @Override
    public String format() {
        return "Order:\n"
                + "  items=" + ItemsFormatter.format(items);
    }
}