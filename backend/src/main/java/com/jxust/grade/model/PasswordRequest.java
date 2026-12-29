package com.jxust.grade.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordRequest(@NotBlank String oldPassword,
                              @NotBlank @Size(min = 6, max = 32, message = "新密码长度应为6至32位") String newPassword) {}
