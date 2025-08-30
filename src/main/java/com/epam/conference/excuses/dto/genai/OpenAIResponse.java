package com.epam.conference.excuses.dto.genai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenAIResponse {

    private List<Choice> choices;

    public record Choice(
        Message message
    ) {}

    public record Message(
        String content
    ) {}
}