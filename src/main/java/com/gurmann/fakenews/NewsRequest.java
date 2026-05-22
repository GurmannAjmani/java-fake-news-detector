package com.gurmann.fakenews;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NewsRequest {

    @NotBlank(message = "Article text must not be blank")
    @Size(min = 20, max = 10000, message = "Article text must be between 20 and 10000 characters")
    private String text;

    private String source;   // optional: e.g. "BBC", "Twitter"
    private String url;      // optional: original article URL
}
