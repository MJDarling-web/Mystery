package service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.EnumMap;
import java.util.Map;

public class ClueQrService {
    public byte[] createPng(String target, int width, int height) throws IOException {
        URI uri;
        try {
            uri = URI.create(target);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("QR destination must be an absolute HTTP(S) URL.", e);
        }
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || width < 128 || height < 128 || width > 1024 || height > 1024) {
            throw new IllegalArgumentException("Invalid QR destination or image dimensions.");
        }

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 2);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(
                    new QRCodeWriter().encode(target, BarcodeFormat.QR_CODE, width, height, hints),
                    "PNG",
                    output);
            return output.toByteArray();
        } catch (WriterException e) {
            throw new IOException("Unable to create clue QR code.", e);
        }
    }
}
