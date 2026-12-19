package com.bankwise.ingestion.metadata;

import java.util.Map;

public interface MetadataExtractor {

    Map<String, Object> extract(String text);
}