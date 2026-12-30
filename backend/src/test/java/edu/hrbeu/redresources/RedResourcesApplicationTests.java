package edu.hrbeu.redresources;

import edu.hrbeu.redresources.common.util.CryptoUtil;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RedResourcesApplicationTests {

    @Test
    void cryptoEncryptDecryptRoundTrip() {
        String secret = "HRBEU-RedResources-2026-SecretKey!";
        String raw = "sk-test-1234567890abcdef";
        String cipher = CryptoUtil.encrypt(raw, secret);
        assertThat(cipher).isNotBlank().isNotEqualTo(raw);
        assertThat(CryptoUtil.decrypt(cipher, secret)).isEqualTo(raw);
        assertThat(CryptoUtil.maskSecret(raw)).isEqualTo("sk-****cdef");
    }
}
