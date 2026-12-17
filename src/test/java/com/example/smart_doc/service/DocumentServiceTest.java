package com.example.smart_doc.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.example.smart_doc.model.PageContent;

class DocumentServiceTest {

    private final DocumentService service = new DocumentService(mock(OcrService.class));

    private static MockMultipartFile file(String name, byte[] bytes) {
        return new MockMultipartFile("file", name, "application/pdf", bytes);
    }

    private static PageContent page(String text) {
        PageContent page = new PageContent();
        page.setPageNumber(1);
        page.setText(text);
        return page;
    }

    @Test
    void acceptsFileThatStartsWithPdfSignature() {
        byte[] bytes = "%PDF-1.7 rest of the file".getBytes(StandardCharsets.US_ASCII);
        assertTrue(service.isPdfFile(file("a.pdf", bytes)));
    }

    @Test
    void rejectsPlainTextEvenIfNamedPdf() {
        byte[] bytes = "just some text".getBytes(StandardCharsets.US_ASCII);
        assertFalse(service.isPdfFile(file("fake.pdf", bytes)));
    }

    @Test
    void rejectsFileShorterThanTheSignature() {
        assertFalse(service.isPdfFile(file("tiny.pdf", new byte[] {'%', 'P'})));
    }

    @Test
    void rejectsEmptyFile() {
        assertFalse(service.isPdfFile(file("empty.pdf", new byte[0])));
    }

    @Test
    void hasExtractableTextIsTrueWhenAnyPageHasText() {
        assertTrue(service.hasExtractableText(List.of(page("  "), page("real text"))));
    }

    @Test
    void hasExtractableTextIsFalseForBlankOrNullPages() {
        assertFalse(service.hasExtractableText(List.of(page(""), page("   \n"), page(null))));
    }

    @Test
    void hasExtractableTextIsFalseForNoPages() {
        assertFalse(service.hasExtractableText(List.of()));
    }
}
