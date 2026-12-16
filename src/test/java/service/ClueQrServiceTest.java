package service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

class ClueQrServiceTest {

    @Test
    void createsScannableQrCodeForTheClueSubmissionUrl() throws Exception {
        String target = "https://mystery.example/Players/scanClue?game=ABCD2345&clue=42";

        byte[] png = new ClueQrService().createPng(target, 320, 320);

        assertTrue(png.length > 0);
        assertEquals(target, new MultiFormatReader().decode(new BinaryBitmap(
                new HybridBinarizer(new BufferedImageLuminanceSource(
                        ImageIO.read(new ByteArrayInputStream(png)))))).getText());
    }

    @Test
    void rejectsNonHttpQrDestinations() {
        assertThrows(IllegalArgumentException.class,
                () -> new ClueQrService().createPng("javascript:alert(1)", 320, 320));
    }
}
