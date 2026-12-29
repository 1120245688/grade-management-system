package com.jxust.grade.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record GradeInput(@NotNull Long id,
                         @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal usualScore,
                         @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal midtermScore,
                         @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal finalScore,
                         String remark) {}
