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
public class ProfitReport implements Serializable, IFormattable {
    private static final long serialVersionUID = 1L;

    private double profit;
    private long periodMs;

    @Override
    public String format() {
        return "ProfitReport:\n"
                + "  profit=" + profit + "\n"
                + "  periodMs=" + periodMs;
    }
}