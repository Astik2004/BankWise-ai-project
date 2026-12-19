package com.bankwise.service;

import com.bankwise.entity.RagQuery;
import com.bankwise.entity.RagResult;

public interface RagService {

    RagResult answer(RagQuery query);
}