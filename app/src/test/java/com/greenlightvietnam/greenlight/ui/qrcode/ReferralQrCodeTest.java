package com.greenlightvietnam.greenlight.ui.qrcode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public final class ReferralQrCodeTest {
    @Test
    public void readsPlainAndNormalizedCodes() {
        assertEquals("GL3", ReferralQrCode.read("GL3"));
        assertEquals("GL3", ReferralQrCode.read("  gl3\n"));
    }

    @Test
    public void readsOnlyTheCodeQueryParameter() {
        assertEquals("GL3", ReferralQrCode.read("https://example.com/moi?code=GL3"));
        assertEquals("GL3", ReferralQrCode.read("https://example.com/moi?from=qr&code=%20gl3%20#fragment"));
    }

    @Test
    public void rejectsMissingEmptyAndMalformedCodes() {
        for (String input : new String[]{
                "", "GL", "GL 3", "wrong", "https://example.com/moi", "https://example.com/moi?code=",
                "https://example.com/moi?code=GLX", "https://example.com/moi?other=code=GL3",
                "https://example.com/moi#code=GL3", "https://example.com/moi?code=%ZZ",
                "https://example.com/moi?code=GL3&code=GL4", "https:///moi?code=GL3"
        }) {
            assertNull(input, ReferralQrCode.read(input));
        }
    }
}
