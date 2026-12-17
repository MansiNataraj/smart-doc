package com.example.smart_doc.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.smart_doc.model.DocumentChunk;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;

class EmbeddingServiceTest {

    @Test
    void generateEmbeddingReturnsModelVector() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(Response.from(Embedding.from(new float[] {1f, 2f})));

        float[] vector = new EmbeddingService(model).generateEmbedding("hello");

        assertArrayEquals(new float[] {1f, 2f}, vector);
    }

    @Test
    void generateEmbeddingsSetsVectorOnEveryChunk() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.embed(anyString())).thenReturn(Response.from(Embedding.from(new float[] {3f})));

        DocumentChunk a = new DocumentChunk();
        a.setText("one");
        DocumentChunk b = new DocumentChunk();
        b.setText("two");

        new EmbeddingService(model).generateEmbeddings(List.of(a, b));

        assertArrayEquals(new float[] {3f}, a.getEmbedding());
        assertArrayEquals(new float[] {3f}, b.getEmbedding());
        verify(model, times(2)).embed(anyString());
    }
}
