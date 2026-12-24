package io.github.bagdad.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem implements Serializable, IFormattable {
    private static final long serialVersionUID = 1L;

    private String name;
    private int quantity;

    @Override
    public String format() {
        return "OrderItem(\"" + name + "\", " + quantity + ")";
    }
}