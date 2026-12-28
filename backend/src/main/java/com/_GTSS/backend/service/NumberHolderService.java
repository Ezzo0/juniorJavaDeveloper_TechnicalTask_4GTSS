package com._GTSS.backend.service;

import com._GTSS.backend.entity.Operator;

public interface NumberHolderService {

    public Operator getCurrentHolder(String phoneNumber);
}
