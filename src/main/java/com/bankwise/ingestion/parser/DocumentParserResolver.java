package com.bankwise.ingestion.parser;

public interface DocumentParserResolver {

    DocumentParser resolve(String contentType, String extension);
}