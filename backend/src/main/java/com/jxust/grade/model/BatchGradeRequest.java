package com.jxust.grade.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BatchGradeRequest(@NotNull Long teachingClassId,
                                @NotEmpty List<@Valid GradeInput> grades) {}
