/*
 * Copyright OmniFaces
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
/*
 * This class is based on https://github.com/nayuki/QR-Code-generator:
 *
 * QR Code generator library (Java)
 *
 * Copyright (c) Project Nayuki. (MIT License)
 * https://www.nayuki.io/page/qr-code-generator-library
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 * - The above copyright notice and this permission notice shall be included in
 *   all copies or substantial portions of the Software.
 * - The Software is provided "as is", without warranty of any kind, express or
 *   implied, including but not limited to the warranties of merchantability,
 *   fitness for a particular purpose and noninfringement. In no event shall the
 *   authors or copyright holders be liable for any claim, damages or other
 *   liability, whether in an action of contract, tort or otherwise, arising from,
 *   out of or in connection with the Software or the use or other dealings in the
 *   Software.
 */
package org.omnifaces.util;

import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.requireNonNull;
import static org.omnifaces.util.Utils.isEmpty;

import java.util.Locale;

import org.omnifaces.component.output.QrCode;

/**
 * <p>
 * Collection of utility methods to create a QR code conform ISO/IEC 18004. The value is encoded in byte mode as UTF-8, in the smallest version which fits it. A
 * value with non-ASCII characters is marked as UTF-8 by an ECI header, so that the scanner does not need to guess the character encoding.
 * <p>
 * In a Faces page, use <code>&lt;o:qrCode&gt;</code>. Outside Faces, such as in a servlet, use {@link #toSvg(String, ErrorCorrection, String)}:
 *
 * <pre>
 *
 * String svg = QrCodes.toSvg("https://example.com", ErrorCorrection.M, "Link to example.com");
 * </pre>
 * <p>
 * The encoder is based on the <a href="https://github.com/nayuki/QR-Code-generator">QR Code generator library</a> of Project Nayuki, which is available under
 * the MIT License, see <code>META-INF/licenses/qr-code-generator.txt</code>.
 *
 * @author Bauke Scholtz
 * @since 5.6
 * @see QrCode
 */
public final class QrCodes {

    // Public constants -----------------------------------------------------------------------------------------------

    /** The width of the light border which a QR code needs on each side, in modules. */
    public static final int QUIET_ZONE = 4;

    /** The default width of a single module in the SVG image, in CSS pixels. */
    public static final int MODULE_WIDTH = 4;

    /**
     * The error correction level: how much of the QR code may be damaged or covered.
     */
    public enum ErrorCorrection {

        /** About 7%. */
        L(
            1,
            new int[] { 7, 10, 15, 20, 26, 18, 20, 24, 30, 18, 20, 24, 26, 30, 22, 24, 28, 30, 28, 28, 28, 28, 30, 30, 26, 28, 30, 30, 30, 30, 30, 30, 30, 30,
                30, 30, 30, 30, 30, 30 },
            new int[] { 1, 1, 1, 1, 1, 2, 2, 2, 2, 4, 4, 4, 4, 4, 6, 6, 6, 6, 7, 8, 8, 9, 9, 10, 12, 12, 12, 13, 14, 15, 16, 17, 18, 19, 19, 20, 21, 22, 24,
                25 }
        ),

        /** About 15%. */
        M(
            0,
            new int[] { 10, 16, 26, 18, 24, 16, 18, 22, 22, 26, 30, 22, 22, 24, 24, 28, 28, 26, 26, 26, 26, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28,
                28, 28, 28, 28, 28, 28 },
            new int[] { 1, 1, 1, 2, 2, 4, 4, 4, 5, 5, 5, 8, 9, 9, 10, 10, 11, 13, 14, 16, 17, 17, 18, 20, 21, 23, 25, 26, 28, 29, 31, 33, 35, 37, 38, 40, 43,
                45, 47, 49 }
        ),

        /** About 25%. */
        Q(
            3,
            new int[] { 13, 22, 18, 26, 18, 24, 18, 22, 20, 24, 28, 26, 24, 20, 30, 24, 28, 28, 26, 30, 28, 30, 30, 30, 30, 28, 30, 30, 30, 30, 30, 30, 30, 30,
                30, 30, 30, 30, 30, 30 },
            new int[] { 1, 1, 2, 2, 4, 4, 6, 6, 8, 8, 8, 10, 12, 16, 12, 17, 16, 18, 21, 20, 23, 23, 25, 27, 29, 34, 34, 35, 38, 40, 43, 45, 48, 51, 53, 56, 59,
                62, 65, 68 }
        ),

        /** About 30%. */
        H(
            2,
            new int[] { 17, 28, 22, 16, 22, 28, 26, 26, 24, 28, 24, 28, 22, 24, 24, 30, 28, 28, 26, 28, 30, 24, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30,
                30, 30, 30, 30, 30, 30 },
            new int[] { 1, 1, 2, 4, 4, 4, 5, 6, 8, 8, 11, 11, 16, 16, 18, 16, 19, 21, 25, 25, 25, 34, 30, 32, 35, 37, 40, 42, 45, 48, 51, 54, 57, 60, 63, 66,
                70, 74, 77, 81 }
        );

        private final int formatBits;
        private final int[] correctionCodewordsPerBlock;
        private final int[] blocks;

        ErrorCorrection(int formatBits, int[] correctionCodewordsPerBlock, int[] blocks) {
            this.formatBits = formatBits;
            this.correctionCodewordsPerBlock = correctionCodewordsPerBlock;
            this.blocks = blocks;
        }

        private int getCorrectionCodewordsPerBlock(int version) {
            return correctionCodewordsPerBlock[version - 1];
        }

        private int getBlocks(int version) {
            return blocks[version - 1];
        }

        private int getDataCodewords(int version) {
            return getTotalCodewords(version) - getCorrectionCodewordsPerBlock(version) * getBlocks(version);
        }

    }

    // Private constants ----------------------------------------------------------------------------------------------

    private static final String ERROR_EMPTY_VALUE = "The value of a QR code may not be empty.";
    private static final String ERROR_VALUE_TOO_LONG = "The value is %d bytes long, but a QR code with error correction level %s fits at most %d bytes.";

    private static final int MAX_VERSION = 40;
    private static final int BASE_WIDTH = 17;
    private static final int WIDTH_PER_VERSION = 4;
    private static final int MIN_VERSION_WITH_VERSION_INFO = 7;
    private static final int MIN_VERSION_WITH_LONG_LENGTH = 10;
    private static final int MASKS = 8;

    private static final int MODE_BITS = 4;
    private static final int MODE_BYTE = 0b0100;
    private static final int MODE_ECI = 0b0111;
    private static final int ECI_UTF_8 = 26;
    private static final int ECI_HEADER_BITS = MODE_BITS + Byte.SIZE;
    private static final int[] PAD_CODEWORDS = { 0xEC, 0x11 };

    private static final int FORMAT_GENERATOR = 0x537;
    private static final int FORMAT_CORRECTION_BITS = 10;
    private static final int FORMAT_MASK = 0x5412;
    private static final int FORMAT_INFO_BITS = 15;
    private static final int FORMAT_POSITION = 8;
    private static final int VERSION_GENERATOR = 0x1F25;
    private static final int VERSION_CORRECTION_BITS = 12;
    private static final int VERSION_INFO_BITS = 18;
    private static final int VERSION_INFO_OFFSET = 11;

    private static final int TIMING_POSITION = 6;
    private static final int FINDER_RADIUS = 3;
    private static final int FINDER_WIDTH = 2 * FINDER_RADIUS + 1;
    private static final int ALIGNMENT_RADIUS = 2;

    private static final int PENALTY_RUN = 3;
    private static final int PENALTY_RUN_MIN_LENGTH = 5;
    private static final int PENALTY_SQUARE = 3;
    private static final int PENALTY_FINDER = 40;
    private static final int PENALTY_BALANCE = 10;
    private static final int WINDOW_LENGTH = 11;
    private static final int FULL_WINDOW = 1 << WINDOW_LENGTH;
    private static final int FINDER_THEN_LIGHT = 0b10111010000;
    private static final int LIGHT_THEN_FINDER = 0b00001011101;
    private static final int[] WINDOW_PENALTIES = createWindowPenalties();

    private static final int FIELD_GENERATOR = 0x11D;
    private static final int FIELD_ORDER = 255;
    private static final int[] EXPONENTS = new int[FIELD_ORDER * 2];
    private static final int[] LOGARITHMS = new int[FIELD_ORDER + 1];

    static {
        var value = 1;

        for (var exponent = 0; exponent < FIELD_ORDER; exponent++) {
            EXPONENTS[exponent] = value;
            EXPONENTS[exponent + FIELD_ORDER] = value;
            LOGARITHMS[value] = exponent;
            value <<= 1;

            if (value > FIELD_ORDER) {
                value ^= FIELD_GENERATOR;
            }
        }
    }

    // Constructors ---------------------------------------------------------------------------------------------------

    private QrCodes() {
        // Hide constructor.
    }

    // Public ---------------------------------------------------------------------------------------------------------

    /**
     * Returns the modules, the small squares, of the QR code of the given value. They are indexed as <code>[row][column]</code>, where <code>true</code> is a
     * dark module. The quiet zone is not included.
     *
     * @param value The value to encode.
     * @param errorCorrection The error correction level.
     * @return The modules of the QR code of the given value.
     * @throws NullPointerException When the error correction level is <code>null</code>.
     * @throws IllegalArgumentException When the value is empty, or does not fit in a QR code with the given error correction level. The exception message does
     * not contain the value.
     */
    public static boolean[][] encode(String value, ErrorCorrection errorCorrection) {
        requireNonNull(errorCorrection, "errorCorrection");

        if (isEmpty(value)) {
            throw new IllegalArgumentException(ERROR_EMPTY_VALUE);
        }

        var bytes = value.getBytes(UTF_8);
        var ascii = bytes.length == value.length();
        var version = getSmallestVersion(bytes.length, ascii, errorCorrection);
        var data = createDataCodewords(bytes, ascii, version, errorCorrection);
        return new Matrix(version).draw(addCorrectionCodewords(data, version, errorCorrection), errorCorrection);
    }

    /**
     * Returns the QR code of the given value as a complete SVG element. It can be embedded in HTML as well as served as an image on its own.
     *
     * @param value The value to encode.
     * @param errorCorrection The error correction level.
     * @param alt The text for screen readers. When empty, then the image is hidden from screen readers.
     * @return The QR code of the given value as a complete SVG element.
     * @throws NullPointerException When the error correction level is <code>null</code>.
     * @throws IllegalArgumentException When the value is empty, or does not fit in a QR code with the given error correction level. The exception message does
     * not contain the value.
     */
    public static String toSvg(String value, ErrorCorrection errorCorrection, String alt) {
        var modules = encode(value, errorCorrection);
        var width = getWidthWithQuietZone(modules);
        var accessibility = isEmpty(alt) ? "aria-hidden=\"true\"" : "role=\"img\" aria-label=\"" + escapeAttribute(alt) + "\"";

        return String.format(Locale.ROOT, """
            <svg xmlns="http://www.w3.org/2000/svg" %1$s viewBox="0 0 %2$d %2$d" width="%3$d" height="%3$d" shape-rendering="crispEdges">\
            <rect width="%2$d" height="%2$d" fill="#fff"/><path d="%4$s"/></svg>""", accessibility, width, width * MODULE_WIDTH, toSvgPath(modules));
    }

    /**
     * Returns the dark modules of the given QR code as the value of the <code>d</code> attribute of a single SVG path. It counts in modules, and is shifted by
     * the {@link #QUIET_ZONE}.
     *
     * @param modules The modules as returned by {@link #encode(String, ErrorCorrection)}.
     * @return The dark modules as SVG path data.
     */
    public static String toSvgPath(boolean[][] modules) {
        var path = new StringBuilder();

        for (var y = 0; y < modules.length; y++) {
            var row = modules[y];
            var x = 0;

            while (x < row.length) {
                var start = x;

                while (x < row.length && row[x]) {
                    x++;
                }

                if (x > start) {
                    var length = x - start;
                    path.append('M').append(start + QUIET_ZONE).append(' ').append(y + QUIET_ZONE);
                    path.append('h').append(length).append("v1h-").append(length).append('z');
                }

                x++;
            }
        }

        return path.toString();
    }

    /**
     * Returns the width, and thus also the height, of the given QR code including the {@link #QUIET_ZONE} on both sides, in modules.
     *
     * @param modules The modules as returned by {@link #encode(String, ErrorCorrection)}.
     * @return The width of the given QR code including the quiet zone.
     */
    public static int getWidthWithQuietZone(boolean[][] modules) {
        return modules.length + 2 * QUIET_ZONE;
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static String escapeAttribute(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static int getSmallestVersion(int length, boolean ascii, ErrorCorrection errorCorrection) {
        for (var version = 1; version <= MAX_VERSION; version++) {
            if (length <= getMaxLength(version, ascii, errorCorrection)) {
                return version;
            }
        }

        throw new IllegalArgumentException(
            ERROR_VALUE_TOO_LONG.formatted(length, errorCorrection, getMaxLength(MAX_VERSION, ascii, errorCorrection))
        );
    }

    private static int getMaxLength(int version, boolean ascii, ErrorCorrection errorCorrection) {
        var headerBits = (ascii ? 0 : ECI_HEADER_BITS) + MODE_BITS + getLengthBits(version);
        return (errorCorrection.getDataCodewords(version) * Byte.SIZE - headerBits) / Byte.SIZE;
    }

    private static int getLengthBits(int version) {
        return version < MIN_VERSION_WITH_LONG_LENGTH ? Byte.SIZE : Short.SIZE;
    }

    /** All modules, minus those of the finder, timing and alignment patterns, the format info and the version info. */
    private static int getTotalCodewords(int version) {
        var modules = (16 * version + 128) * version + 64;

        if (version > 1) {
            var alignments = getAlignmentsPerSide(version);
            modules -= (25 * alignments - 10) * alignments - 55;
        }

        if (version >= MIN_VERSION_WITH_VERSION_INFO) {
            modules -= 2 * VERSION_INFO_BITS;
        }

        return modules / Byte.SIZE;
    }

    private static int getAlignmentsPerSide(int version) {
        return version / 7 + 2;
    }

    private static byte[] createDataCodewords(byte[] bytes, boolean ascii, int version, ErrorCorrection errorCorrection) {
        var codewords = new byte[errorCorrection.getDataCodewords(version)];
        var position = 0;

        if (!ascii) {
            position = appendBits(codewords, position, MODE_ECI, MODE_BITS);
            position = appendBits(codewords, position, ECI_UTF_8, Byte.SIZE);
        }

        position = appendBits(codewords, position, MODE_BYTE, MODE_BITS);
        position = appendBits(codewords, position, bytes.length, getLengthBits(version));

        for (var b : bytes) {
            position = appendBits(codewords, position, b, Byte.SIZE);
        }

        // ISO/IEC 18004 requires a terminator of 4 zero bits, extended to the end of its codeword.
        var firstPad = position / Byte.SIZE + 1;

        for (var i = firstPad; i < codewords.length; i++) {
            codewords[i] = (byte) PAD_CODEWORDS[(i - firstPad) % PAD_CODEWORDS.length];
        }

        return codewords;
    }

    private static int appendBits(byte[] target, int position, int value, int length) {
        for (var i = 0; i < length; i++) {
            if (isBitSet(value, length - 1 - i)) {
                target[(position + i) / Byte.SIZE] |= (byte) (1 << Byte.SIZE - 1 - (position + i) % Byte.SIZE);
            }
        }

        return position + length;
    }

    private static boolean isBitSet(int value, int index) {
        return (value >>> index & 1) != 0;
    }

    /** Splits the data in blocks, adds the Reed-Solomon correction codewords to each block, and interleaves the blocks. */
    private static byte[] addCorrectionCodewords(byte[] data, int version, ErrorCorrection errorCorrection) {
        var result = new byte[getTotalCodewords(version)];
        var blocks = errorCorrection.getBlocks(version);
        var correctionLength = errorCorrection.getCorrectionCodewordsPerBlock(version);
        var generator = createGenerator(correctionLength);
        var shortBlocks = blocks - data.length % blocks;
        var shortLength = data.length / blocks;
        var offset = 0;

        for (var block = 0; block < blocks; block++) {
            var length = shortLength + (block < shortBlocks ? 0 : 1);
            var correction = createCorrectionCodewords(data, offset, length, generator);

            for (var i = 0; i < length; i++) {
                result[i * blocks + block - (i == shortLength ? shortBlocks : 0)] = data[offset + i];
            }

            for (var i = 0; i < correctionLength; i++) {
                result[data.length + i * blocks + block] = (byte) correction[i];
            }

            offset += length;
        }

        return result;
    }

    /** Returns the coefficients of the product of all (x - 2^i) for i from 0 until the degree, without the leading one. */
    private static int[] createGenerator(int degree) {
        var generator = new int[degree];
        generator[degree - 1] = 1;

        for (var i = 0; i < degree; i++) {
            for (var j = 0; j < degree; j++) {
                generator[j] = multiply(generator[j], EXPONENTS[i]) ^ (j + 1 < degree ? generator[j + 1] : 0);
            }
        }

        return generator;
    }

    private static int[] createCorrectionCodewords(byte[] data, int offset, int length, int[] generator) {
        var remainder = new int[generator.length];

        for (var i = offset; i < offset + length; i++) {
            var factor = Byte.toUnsignedInt(data[i]) ^ remainder[0];
            System.arraycopy(remainder, 1, remainder, 0, remainder.length - 1);
            remainder[remainder.length - 1] = 0;

            for (var j = 0; j < remainder.length; j++) {
                remainder[j] ^= multiply(generator[j], factor);
            }
        }

        return remainder;
    }

    private static int multiply(int left, int right) {
        return left == 0 || right == 0 ? 0 : EXPONENTS[LOGARITHMS[left] + LOGARITHMS[right]];
    }

    /**
     * Returns the penalty which the last module of each possible window adds to its line. A window holds the last modules of the line as bits, at most
     * {@link #WINDOW_LENGTH}, where a 1 bit is a dark module. An extra 1 bit in front marks how many modules it holds.
     */
    private static int[] createWindowPenalties() {
        var penalties = new int[2 * FULL_WINDOW];

        for (var window = 2; window < penalties.length; window++) {
            var run = getLastRunLength(window);

            if (run == PENALTY_RUN_MIN_LENGTH) {
                penalties[window] = PENALTY_RUN;
            }
            else if (run > PENALTY_RUN_MIN_LENGTH) {
                penalties[window] = 1;
            }
        }

        penalties[FULL_WINDOW + FINDER_THEN_LIGHT] += PENALTY_FINDER;
        penalties[FULL_WINDOW + LIGHT_THEN_FINDER] += PENALTY_FINDER;
        return penalties;
    }

    private static int getLastRunLength(int window) {
        var length = Integer.SIZE - 1 - Integer.numberOfLeadingZeros(window);
        var run = 1;

        while (run < length && isBitSet(window, run) == isBitSet(window, 0)) {
            run++;
        }

        return run;
    }

    private static final class Matrix {

        private final int version;
        private final int width;
        private final boolean[][] modules;
        private final boolean[][] reserved;

        private Matrix(int version) {
            this.version = version;
            width = getWidth(version);
            modules = new boolean[width][width];
            reserved = new boolean[width][width];
        }

        private boolean[][] draw(byte[] codewords, ErrorCorrection errorCorrection) {
            drawTimingPatterns();
            drawFinderPatterns();
            drawAlignmentPatterns();
            drawVersionInfo();
            drawFormatInfo(errorCorrection, 0);
            drawCodewords(codewords);
            drawBestMask(errorCorrection);
            return modules;
        }

        private void drawTimingPatterns() {
            for (var i = 0; i < width; i++) {
                reserve(TIMING_POSITION, i, i % 2 == 0);
                reserve(i, TIMING_POSITION, i % 2 == 0);
            }
        }

        private void drawFinderPatterns() {
            drawFinderPattern(0, 0);
            drawFinderPattern(width - FINDER_WIDTH, 0);
            drawFinderPattern(0, width - FINDER_WIDTH);
        }

        private void drawFinderPattern(int left, int top) {
            for (var i = 0; i <= FINDER_WIDTH; i++) {
                reserve(left == 0 ? FINDER_WIDTH : left - 1, top == 0 ? i : width - 1 - i, false);
                reserve(left == 0 ? i : width - 1 - i, top == 0 ? FINDER_WIDTH : top - 1, false);
            }

            drawRing(left + FINDER_RADIUS, top + FINDER_RADIUS, FINDER_RADIUS, FINDER_RADIUS - 1);
        }

        private void drawAlignmentPatterns() {
            var positions = getAlignmentPositions(version);
            var last = positions.length - 1;

            for (var i = 0; i <= last; i++) {
                for (var j = 0; j <= last; j++) {
                    var overlapsFinder = i == 0 && j == 0 || i == 0 && j == last || i == last && j == 0;

                    if (!overlapsFinder) {
                        drawRing(positions[i], positions[j], ALIGNMENT_RADIUS, ALIGNMENT_RADIUS - 1);
                    }
                }
            }
        }

        /** Draws a dark center with a light ring at the given distance, and everything else within the given radius dark. */
        private void drawRing(int centerX, int centerY, int radius, int lightRing) {
            for (var y = centerY - radius; y <= centerY + radius; y++) {
                for (var x = centerX - radius; x <= centerX + radius; x++) {
                    reserve(x, y, max(abs(x - centerX), abs(y - centerY)) != lightRing);
                }
            }
        }

        private void drawVersionInfo() {
            if (version < MIN_VERSION_WITH_VERSION_INFO) {
                return;
            }

            var bits = appendCorrectionBits(version, VERSION_GENERATOR, VERSION_CORRECTION_BITS);

            for (var i = 0; i < VERSION_INFO_BITS; i++) {
                var far = width - VERSION_INFO_OFFSET + i % 3;
                var near = i / 3;
                reserve(far, near, isBitSet(bits, i));
                reserve(near, far, isBitSet(bits, i));
            }
        }

        /** Draws the 15 bits of the format info twice: around the top left finder pattern, and split over the two others. */
        private void drawFormatInfo(ErrorCorrection errorCorrection, int mask) {
            var bits = appendCorrectionBits(errorCorrection.formatBits << 3 | mask, FORMAT_GENERATOR, FORMAT_CORRECTION_BITS) ^ FORMAT_MASK;

            for (var i = 0; i < Byte.SIZE; i++) {
                var dark = isBitSet(bits, i);
                reserve(FORMAT_POSITION, i < TIMING_POSITION ? i : i + 1, dark);
                reserve(width - 1 - i, FORMAT_POSITION, dark);
            }

            for (var i = Byte.SIZE; i < FORMAT_INFO_BITS; i++) {
                var dark = isBitSet(bits, i);
                reserve(i == Byte.SIZE ? TIMING_POSITION + 1 : FORMAT_INFO_BITS - 1 - i, FORMAT_POSITION, dark);
                reserve(FORMAT_POSITION, width - FORMAT_INFO_BITS + i, dark);
            }

            reserve(FORMAT_POSITION, width - FORMAT_POSITION, true);
        }

        private void reserve(int x, int y, boolean dark) {
            modules[y][x] = dark;
            reserved[y][x] = true;
        }

        /** Draws the codewords in columns of two modules wide, from right to left, alternately upwards and downwards, around the reserved modules. */
        private void drawCodewords(byte[] codewords) {
            var bits = codewords.length * Byte.SIZE;
            var position = 0;
            var upwards = true;

            for (var right = width - 1; right > 0; right -= 2) {
                var column = right <= TIMING_POSITION ? right - 1 : right;

                for (var i = 0; i < width * 2; i++) {
                    var x = column - i % 2;
                    var y = upwards ? width - 1 - i / 2 : i / 2;

                    if (!reserved[y][x] && position < bits) {
                        modules[y][x] = isBitSet(codewords[position / Byte.SIZE], Byte.SIZE - 1 - position % Byte.SIZE);
                        position++;
                    }
                }

                upwards = !upwards;
            }
        }

        private void drawBestMask(ErrorCorrection errorCorrection) {
            var bestMask = 0;
            var lowestPenalty = Integer.MAX_VALUE;

            for (var mask = 0; mask < MASKS; mask++) {
                drawFormatInfo(errorCorrection, mask);
                toggleMask(mask);
                var penalty = getPenalty();
                toggleMask(mask);

                if (penalty < lowestPenalty) {
                    bestMask = mask;
                    lowestPenalty = penalty;
                }
            }

            drawFormatInfo(errorCorrection, bestMask);
            toggleMask(bestMask);
        }

        private void toggleMask(int mask) {
            for (var y = 0; y < width; y++) {
                for (var x = 0; x < width; x++) {
                    modules[y][x] ^= !reserved[y][x] && isMasked(mask, x, y);
                }
            }
        }

        private static boolean isMasked(int mask, int x, int y) {
            return switch (mask) {
                case 0 -> (x + y) % 2 == 0;
                case 1 -> y % 2 == 0;
                case 2 -> x % 3 == 0;
                case 3 -> (x + y) % 3 == 0;
                case 4 -> (x / 3 + y / 2) % 2 == 0;
                case 5 -> x * y % 2 + x * y % 3 == 0;
                case 6 -> (x * y % 2 + x * y % 3) % 2 == 0;
                default -> ((x + y) % 2 + x * y % 3) % 2 == 0;
            };
        }

        private int getPenalty() {
            var penalty = getSquaresPenalty() + getBalancePenalty();
            var column = new boolean[width];

            for (var i = 0; i < width; i++) {
                for (var y = 0; y < width; y++) {
                    column[y] = modules[y][i];
                }

                penalty += getLinePenalty(modules[i]) + getLinePenalty(column);
            }

            return penalty;
        }

        /** Penalizes each run of 5 or more modules of the same color, and each sequence which looks like a finder pattern. */
        private static int getLinePenalty(boolean[] line) {
            var penalty = 0;
            var window = 1;

            for (var dark : line) {
                window = window << 1 | (dark ? 1 : 0);

                if (window >= 2 * FULL_WINDOW) {
                    window = window % FULL_WINDOW + FULL_WINDOW;
                }

                penalty += WINDOW_PENALTIES[window];
            }

            return penalty;
        }

        /** Penalizes each square of 2x2 modules of the same color. */
        private int getSquaresPenalty() {
            var penalty = 0;

            for (var y = 1; y < width; y++) {
                for (var x = 1; x < width; x++) {
                    var dark = modules[y][x];

                    if (dark == modules[y][x - 1] && dark == modules[y - 1][x] && dark == modules[y - 1][x - 1]) {
                        penalty += PENALTY_SQUARE;
                    }
                }
            }

            return penalty;
        }

        /** Penalizes each full 5% which the share of dark modules is away from 50%. */
        private int getBalancePenalty() {
            var dark = 0;

            for (var row : modules) {
                for (var module : row) {
                    dark += module ? 1 : 0;
                }
            }

            var total = width * width;
            return abs(dark * 20 - total * 10) / total * PENALTY_BALANCE;
        }

        private static int getWidth(int version) {
            return BASE_WIDTH + WIDTH_PER_VERSION * version;
        }

        /** Returns the centers of the alignment patterns: the first one is fixed, the others are evenly spaced back from the opposite side. */
        private static int[] getAlignmentPositions(int version) {
            if (version == 1) {
                return new int[0];
            }

            var positions = new int[getAlignmentsPerSide(version)];
            var step = (version * 8 + positions.length * 3 + 5) / (positions.length * 4 - 4) * 2;
            var position = getWidth(version) - 1 - TIMING_POSITION;

            for (var i = positions.length - 1; i > 0; i--) {
                positions[i] = position;
                position -= step;
            }

            positions[0] = TIMING_POSITION;
            return positions;
        }

        /** Appends the remainder of the division of the value by the generator to the value. */
        private static int appendCorrectionBits(int value, int generator, int correctionBits) {
            var remainder = value;

            for (var i = 0; i < correctionBits; i++) {
                remainder = remainder << 1 ^ (remainder >>> correctionBits - 1) * generator;
            }

            return value << correctionBits | remainder;
        }

    }

}
