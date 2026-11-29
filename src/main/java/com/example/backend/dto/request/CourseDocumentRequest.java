package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseDocumentRequest {
    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    private String description;

    @NotBlank(message = "Le nom du module est obligatoire")
    private String moduleName;

    @NotBlank(message = "Le lien du document est obligatoire")
    private String fileUrl;
}
