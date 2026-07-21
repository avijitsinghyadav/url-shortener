package com.paytm.url_shortener.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Base62EncoderTest {

    @Test
    void shouldEncodeZero() {
        assertEquals("0", Base62Encoder.encode(0));
    }

    @Test
    void shouldEncodeOne() {
        assertEquals("1", Base62Encoder.encode(1));
    }

    @Test
    void shouldEncodeSixtyOne() {
        assertEquals("z", Base62Encoder.encode(61));
    }

    @Test
    void shouldGenerateDifferentCodes() {

        String first = Base62Encoder.encode(100);
        String second = Base62Encoder.encode(101);

        assertNotEquals(first, second);
    }

    @Test
    void shouldNotReturnNull() {

        assertNotNull(Base62Encoder.encode(1000));
    }
}