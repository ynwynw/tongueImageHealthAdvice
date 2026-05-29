package com.tonguehealth.backend.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class PasswordUtilTests {

    @Test
    void shouldCreateStableSha256() {
        String left = PasswordUtil.sha256("123456");
        String right = PasswordUtil.sha256("123456");
        Assertions.assertEquals(left, right);
        Assertions.assertNotEquals(left, PasswordUtil.sha256("654321"));
    }
}
