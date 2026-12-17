package company.tap.gosellapi.internal.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SecretKeyMaskerTest {
    @Test
    public void masksLiveKeyEmbeddedInLogMessage() {
        assertEquals(
                "Authorization: Bearer sk_live_ABCD****MNOP",
                SecretKeyMasker.mask("Authorization: Bearer sk_live_ABCDEFGHMNOP")
        );
    }

    @Test
    public void masksTestKeyAndPreservesMiddleLength() {
        assertEquals(
                "sk_test_1211*****9999",
                SecretKeyMasker.mask("sk_test_1211abcde9999")
        );
    }

    @Test
    public void masksKeyWithoutEnvironmentLabel() {
        assertEquals("sk_1234****CDEF", SecretKeyMasker.mask("sk_12345678CDEF"));
    }

    @Test
    public void masksKeysCaseInsensitively() {
        assertEquals("Sk_Live_ABCD****MNOP", SecretKeyMasker.mask("Sk_Live_ABCDEFGHMNOP"));
    }

    @Test
    public void masksEveryKeyInOneValue() {
        assertEquals(
                "sk_live_ABCD*JKLM and sk_test_1234*6789",
                SecretKeyMasker.mask("sk_live_ABCDXJKLM and sk_test_123456789")
        );
    }

    @Test
    public void masksShortKeysCompletely() {
        assertEquals("sk_test_********", SecretKeyMasker.mask("sk_test_12345678"));
    }

    @Test
    public void leavesUnrelatedTextAndNullUnchanged() {
        assertEquals("pk_live_ABCDEFGHIJKL", SecretKeyMasker.mask("pk_live_ABCDEFGHIJKL"));
        assertNull(SecretKeyMasker.mask(null));
    }
}
