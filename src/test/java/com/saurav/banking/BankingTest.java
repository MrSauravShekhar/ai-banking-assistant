package com.saurav.banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.ai.chat.client.ChatClient;
import java.util.List;

class BankingTest {
    @Test void overlapPreservesBoundary() {
        var parts = PolicyIndex.chunks("one ".repeat(100)+"two ".repeat(20)+"three");
        assertEquals(2,parts.size());
        assertEquals("two ".repeat(20)+"three",parts.getLast());
    }
    @Test void noRedundantChunk() {
        assertEquals(1,PolicyIndex.chunks("word ".repeat(120)).size());
    }
    @Test void missingEvidenceSkipsGeneration() {
        var index = mock(PolicyIndex.class);
        when(index.search("fees")).thenReturn(List.of());
        var builder = mock(ChatClient.Builder.class);
        var client = mock(ChatClient.class);
        when(builder.build()).thenReturn(client);
        var api = new BankingApi(index,builder,new BankingTools());
        assertEquals("No matching policy found.",api.ask(new BankingApi.Question("fees")).answer());
        verifyNoInteractions(client);
    }
}
