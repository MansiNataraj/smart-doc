package com.example.smart_doc.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.smart_doc.model.DocumentChunk;
import com.example.smart_doc.model.PageContent;

class ChunkingServiceTest {

    private final ChunkingService service = new ChunkingService();

    private static PageContent page(int number, String text) {
        PageContent page = new PageContent();
        page.setPageNumber(number);
        page.setText(text);
        return page;
    }

    @Test
    void shortPageBecomesSingleChunk() {
        List<DocumentChunk> chunks = service.chunkDocument(List.of(page(1, "Hello world.")), "a.pdf");

        assertEquals(1, chunks.size());
        assertEquals("Hello world.", chunks.get(0).getText());
        assertEquals("a.pdf", chunks.get(0).getDocumentName());
        assertEquals(1, chunks.get(0).getPageNumber());
        assertEquals(0, chunks.get(0).getChunkIndex());
    }

    @Test
    void blankOrNullPagesProduceNoChunks() {
        List<DocumentChunk> chunks = service.chunkDocument(
                List.of(page(1, "   \n  "), page(2, null)), "a.pdf");

        assertTrue(chunks.isEmpty());
    }

    @Test
    void chunkIndexKeepsCountingAcrossPages() {
        List<DocumentChunk> chunks = service.chunkDocument(
                List.of(page(1, "First page."), page(2, "Second page.")), "a.pdf");

        assertEquals(2, chunks.size());
        assertEquals(0, chunks.get(0).getChunkIndex());
        assertEquals(1, chunks.get(1).getChunkIndex());
        assertEquals(2, chunks.get(1).getPageNumber());
    }

    @Test
    void longTextSplitsIntoBoundedChunksAndKeepsPageNumber() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 60; i++) {
            text.append("This is sentence number ").append(i).append(". ");
        }

        List<DocumentChunk> chunks = service.chunkDocument(List.of(page(3, text.toString())), "doc.pdf");

        assertTrue(chunks.size() > 1, "long text should be split");
        for (DocumentChunk chunk : chunks) {
            assertEquals(3, chunk.getPageNumber());
            assertTrue(chunk.getText().length() <= 700,
                    "chunk should stay near the 500 char target, was " + chunk.getText().length());
        }
    }

    @Test
    void consecutiveChunksOverlap() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            text.append("Sentence ").append(i).append(" is here. ");
        }

        List<DocumentChunk> chunks = service.chunkDocument(List.of(page(1, text.toString())), "doc.pdf");

        assertTrue(chunks.size() > 1);
        String firstChunk = chunks.get(0).getText();
        String secondChunk = chunks.get(1).getText();
        String lastSentenceOfFirst = firstChunk.substring(firstChunk.lastIndexOf("Sentence"));
        assertTrue(secondChunk.contains(lastSentenceOfFirst),
                "the end of one chunk should carry into the next");
    }

    @Test
    void singleSentenceLongerThanChunkSizeIsHardSplitWithoutLosingText() {
        String giant = "x".repeat(1200);

        List<DocumentChunk> chunks = service.chunkDocument(List.of(page(1, giant)), "doc.pdf");

        assertTrue(chunks.size() >= 3);
        int total = chunks.stream().mapToInt(c -> c.getText().replace(" ", "").length()).sum();
        assertTrue(total >= 1200, "no characters should be dropped");
    }

    @Test
    void paragraphBreaksAreRespected() {
        String text = "Para one is short.\n\nPara two is also short.";

        List<DocumentChunk> chunks = service.chunkDocument(List.of(page(1, text)), "doc.pdf");

        assertEquals(1, chunks.size());
        assertEquals("Para one is short. Para two is also short.", chunks.get(0).getText());
    }
}
