package org.the4thlaw.commons.services.image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import de.androidpit.colorthief.ColorThief;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for image services, providing some utilities for concrete implementations.
 */
public abstract class BaseImageService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseImageService.class);

    private static final int CT_QUALITY = 1;
    private static final int CT_NUM_COLORS = 5;

    protected static BufferedImage loadImage(Path imagePath) {
        try {
            return ImageIO.read(imagePath.toFile());
        } catch (IOException e) {
            throw new ImageProcessingException("Failed to load " + imagePath, e);
        }
    }

    /**
     * Returns the dominant and significant colors for an image.
     * 
     * @param imagePath The image to process.
     * @return An array of two colors: the first one is the dominant and the second one is the significant.
     */
    protected static String[] getColors(Path imagePath) {
        BufferedImage img = null;
        try {
            img = loadImage(imagePath);

            int[][] palette = ColorThief.getPalette(img, CT_NUM_COLORS, CT_QUALITY, false);

            int[] significant = getSignificantFromPalette(palette, 40);
            if (significant == null) {
                // Be a bit more gentle
                significant = getSignificantFromPalette(palette, 10);
            }
            if (significant == null) {
                // Too bad, take the first one.
                significant = palette[0];
            }

            String significantColorHex = createRGBHexString(significant);
            String dominantColorHex = createRGBHexString(palette[0]);

            LOGGER.info("Colors for {} are: dominant={}, significant={}", imagePath, dominantColorHex,
                    significantColorHex);

            return new String[] { dominantColorHex, significantColorHex };
        } finally {
            if (img != null) {
                img.flush();
            }
        }
    }

    private static int[] getSignificantFromPalette(int[][] palette, int tolerance) {
        for (int[] color : palette) {
            int min = Math.min(color[0], Math.min(color[1], color[2]));
            int max = Math.max(color[0], Math.max(color[1], color[2]));
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Palette color: {}", createRGBHexString(color));
            }
            LOGGER.trace("min = {}, max = {}", min, max);
            if (max - min > tolerance) {
                if (LOGGER.isDebugEnabled()) {
                    LOGGER.debug("Optimal color with tolerance {} is {}", tolerance, createRGBHexString(color));
                }
                return color;
            }
        }
        LOGGER.debug("No optimal color with tolerance {}", tolerance);
        return null;
    }

    // Also taken from ColorThief
    private static String createRGBHexString(int[] rgb) {
        String rgbHex = Integer.toHexString(rgb[0] << 16 | rgb[1] << 8 | rgb[2]);

        // Left-pad with 0s
        int length = rgbHex.length();
        if (length < 6) {
            rgbHex = "00000".substring(0, 6 - length) + rgbHex;
        }

        return "#" + rgbHex;
    }
}
