package com.paytm.url_shortener.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Base62EncoderTest {

    @Test
    void testEncodeZero() {
        assertEquals("0", Base62Encoder.encode(0));
    }

    @Test
    void testEncodeOne() {
        assertEquals("1", Base62Encoder.encode(1));
    }

    @Test
    void testEncodeUnique() {

        String first = Base62Encoder.encode(100);

        String second = Base62Encoder.encode(101);

        assertNotEquals(first, second);
    }
}