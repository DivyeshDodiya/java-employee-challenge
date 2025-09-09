package com.reliaquest.api.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "salary")
public class CreateEmployeeRequest {

    @NotBlank(message = "Name must be provided")
    private String name;

    @Positive @NotNull private Integer salary;

    @NotNull @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 75, message = "Age must be at most 75")
    private Integer age;

    @NotBlank(message = "title must be provided")
    private String title;
}
