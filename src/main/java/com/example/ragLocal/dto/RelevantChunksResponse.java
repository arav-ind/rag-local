package com.example.ragLocal.dto;

import java.util.List;

public record RelevantChunksResponse(
        String query,
        List<String> context
) {}
