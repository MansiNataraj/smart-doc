package com.example.smart_doc.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.example.smart_doc.model.AnswerResponse;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;

class AnswerServiceTest {

    private static EmbeddingMatch<TextSegment> match(String text, Metadata metadata) {
        return new EmbeddingMatch<>(0.9, "id", Embedding.from(new float[] {0.1f}), TextSegment.from(text, metadata));
    }

    @Test
    void answerComesFromChatModelAndPromptContainsContextAndQuestion() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn("42");
        AnswerService service = new AnswerService(chatModel);

        Metadata metadata = new Metadata().put("documentName", "guide.pdf").put("pageNumber", 2).put("chunkIndex", 5);
        AnswerResponse response = service.generateAnswer("What is the answer?",
                List.of(match("The answer is forty two.", metadata)));

        assertEquals("42", response.getAnswer());

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(chatModel).chat(prompt.capture());
        assertTrue(prompt.getValue().contains("The answer is forty two."));
        assertTrue(prompt.getValue().contains("What is the answer?"));
    }

    @Test
    void citationIsBuiltFromChunkMetadata() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn("ok");
        AnswerService service = new AnswerService(chatModel);

        Metadata metadata = new Metadata().put("documentName", "guide.pdf").put("pageNumber", 2).put("chunkIndex", 5);
        AnswerResponse response = service.generateAnswer("q", List.of(match("text", metadata)));

        assertEquals(1, response.getSources().size());
        assertEquals("guide.pdf", response.getSources().get(0).getDocument());
        assertEquals(2, response.getSources().get(0).getPage());
        assertEquals(5, response.getSources().get(0).getChunk());
    }

    @Test
    void chunkWithIncompleteMetadataGetsNoCitation() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn("ok");
        AnswerService service = new AnswerService(chatModel);

        Metadata metadata = new Metadata().put("documentName", "guide.pdf");
        AnswerResponse response = service.generateAnswer("q", List.of(match("text", metadata)));

        assertTrue(response.getSources().isEmpty());
    }

    @Test
    void noMatchesStillAsksTheModelAndReturnsNoSources() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn("not available");
        AnswerService service = new AnswerService(chatModel);

        AnswerResponse response = service.generateAnswer("q", List.of());

        assertEquals("not available", response.getAnswer());
        assertTrue(response.getSources().isEmpty());
    }
}
