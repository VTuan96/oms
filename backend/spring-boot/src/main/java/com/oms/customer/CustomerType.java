package com.oms.customer;

import com.fasterxml.jackson.annotation.JsonValue;

public enum CustomerType {
    PERSON, COMPANY;

    @JsonValue
    public String toValue() {
        return this.name();
    }
}
