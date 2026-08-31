package com.gaokao.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {

    @Test
    void successShouldHaveCode200() {
        Result<String> result = Result.success("hello");
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("hello", result.getData());
    }

    @Test
    void successWithoutDataShouldHaveNullData() {
        Result<Void> result = Result.success();
        assertEquals(200, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void failShouldCarryCodeAndMessage() {
        Result<Void> result = Result.fail(404, "not found");
        assertEquals(404, result.getCode());
        assertEquals("not found", result.getMessage());
        assertNull(result.getData());
    }
}
