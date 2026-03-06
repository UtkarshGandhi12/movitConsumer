package com.elitesoft.salessystem.printer;

import android.graphics.Bitmap;
import java.io.ByteArrayOutputStream;

public class EscPosPrinterUtils {

    public static byte[] bitmapToEscPos(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int bytesPerRow = (width + 7) / 8;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Set line spacing to 0
        baos.write(0x1B);
        baos.write(0x33);
        baos.write(0x00);

        for (int y = 0; y < height; y++) {
            // ESC * command
            baos.write(0x1B);
            baos.write('*');
            baos.write(33); // 24-dot double density
            baos.write(bytesPerRow & 0xFF); // width low byte
            baos.write((bytesPerRow >> 8) & 0xFF); // width high byte

            for (int x = 0; x < bytesPerRow * 8; x += 8) {
                byte b = 0;
                for (int bit = 0; bit < 8; bit++) {
                    int pixelX = x + bit;
                    int pixelY = y;
                    if (pixelX < width && pixelY < height) {
                        int pixel = bitmap.getPixel(pixelX, pixelY);
                        int luminance = (int) (0.299 * ((pixel >> 16) & 0xFF)
                                + 0.587 * ((pixel >> 8) & 0xFF)
                                + 0.114 * (pixel & 0xFF));
                        if (luminance < 128) { // dark pixel
                            b |= (1 << (7 - bit));
                        }
                    }
                }
                baos.write(b);
            }
            baos.write(0x0A); // line feed
        }

        return baos.toByteArray();
    }
}
