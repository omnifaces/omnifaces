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
package org.omnifaces.test.util;

import static com.google.zxing.EncodeHintType.CHARACTER_SET;
import static com.google.zxing.EncodeHintType.QR_MASK_PATTERN;
import static com.google.zxing.EncodeHintType.QR_VERSION;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.stream.Collectors.joining;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.omnifaces.util.QrCodes;
import org.omnifaces.util.QrCodes.ErrorCorrection;
import org.xml.sax.InputSource;

import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.Decoder;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.decoder.Version;
import com.google.zxing.qrcode.encoder.Encoder;

class QrCodesTest {

    private static final int MAX_VERSION = 40;
    private static final int BYTE_MODE_HEADER_BITS = 4;
    private static final int FIRST_VERSION_WITH_LONG_LENGTH = 10;
    private static final int MASKS = 8;
    private static final Pattern RUN = Pattern.compile("(.)\\1{4,}");
    private static final Pattern FINDER = Pattern.compile("(?=#\\.###\\.#\\.{4}|\\.{4}#\\.###\\.#)");

    @ParameterizedTest
    @EnumSource(ErrorCorrection.class)
    void everyVersionMatchesReferenceEncoder(ErrorCorrection errorCorrection) throws Exception {
        for (var version = 1; version <= MAX_VERSION; version++) {
            var maxLength = getMaxLength(version, errorCorrection);

            for (var length : new int[] { maxLength - 1, maxLength }) {
                var value = randomAscii(length);
                var modules = QrCodes.encode(value, errorCorrection);

                assertEquals(17 + 4 * version, modules.length, "width of version " + version);
                assertEquals(value, decode(modules));
                assertMatchesReferenceEncoder(value, errorCorrection, modules, Map.of());
            }
        }
    }

    @ParameterizedTest
    @MethodSource("valuesWithDistinctPenalties")
    void maskWithLowestPenaltyIsChosen(String value) throws Exception {
        var modules = QrCodes.encode(value, ErrorCorrection.M);
        var penalties = new ArrayList<Integer>();

        for (var mask = 0; mask < MASKS; mask++) {
            penalties.add(getPenalty(encodeByReferenceEncoder(value, ErrorCorrection.M, modules.length, mask, Map.of())));
        }

        assertEquals(penalties.indexOf(Collections.min(penalties)), getMask(modules), penalties.toString());
    }

    /** The two repeated values are unbalanced, so that the penalty for the balance of dark and light modules is decisive. */
    static Stream<String> valuesWithDistinctPenalties() {
        var lengths = IntStream.of(1, 2, 3, 5, 10, 20, 25, 39, 50, 100, 200, 300, 500, 1000, 2331);
        return Stream.concat(lengths.mapToObj(QrCodesTest::randomAscii), Stream.of("&".repeat(14), ")".repeat(12)));
    }

    @ParameterizedTest
    @ValueSource(strings = { "é", "Curaçao", "€ 12,50", "日本語", "😀 emoji", "naïve café à la crème brûlée, s'il vous plaît" })
    void nonAsciiIsMarkedAsUtf8(String value) throws Exception {
        for (var errorCorrection : ErrorCorrection.values()) {
            var modules = QrCodes.encode(value, errorCorrection);
            assertEquals(value, decode(modules));
            assertMatchesReferenceEncoder(value, errorCorrection, modules, Map.of(CHARACTER_SET, UTF_8.name()));
        }
    }

    @ParameterizedTest
    @ValueSource(
        strings = { "1", "0123456789", "HELLO WORLD", "https://example.com/?a=b&c=<d>", "otpauth://totp/Example:user?secret=JBSWY3DPEHPK3PXP&issuer=Example" }
    )
    void asciiIsDecodable(String value) throws Exception {
        for (var errorCorrection : ErrorCorrection.values()) {
            assertEquals(value, decode(QrCodes.encode(value, errorCorrection)));
        }
    }

    @ParameterizedTest
    @CsvSource({ "L,2953", "M,2331", "Q,1663", "H,1273" })
    void valueWhichDoesNotFitIsRejectedWithoutExposingIt(ErrorCorrection errorCorrection, int maxLength) throws Exception {
        var longestAscii = "s".repeat(maxLength);
        assertEquals(longestAscii, decode(QrCodes.encode(longestAscii, errorCorrection)));
        assertTooLong(longestAscii + "s", errorCorrection, maxLength);

        var longestNonAscii = "s".repeat(maxLength - 3) + "é";
        assertEquals(longestNonAscii, decode(QrCodes.encode(longestNonAscii, errorCorrection)));
        assertTooLong(longestNonAscii + "s", errorCorrection, maxLength - 1);
    }

    @Test
    void emptyValueIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> QrCodes.encode(null, ErrorCorrection.M));
        assertThrows(IllegalArgumentException.class, () -> QrCodes.encode("", ErrorCorrection.M));
    }

    @Test
    void errorCorrectionIsRequired() {
        assertThrows(NullPointerException.class, () -> QrCodes.encode("x", null));
        assertThrows(NullPointerException.class, () -> QrCodes.toSvg("x", null, null));
    }

    @Test
    void svgPathDrawsExactlyTheDarkModulesShiftedByTheQuietZone() {
        var modules = QrCodes.encode("https://example.com", ErrorCorrection.M);
        var width = QrCodes.getWidthWithQuietZone(modules);
        var drawn = new boolean[width][width];
        var matcher = Pattern.compile("M(\\d+) (\\d+)h(\\d+)v1h-(\\d+)z").matcher(QrCodes.toSvgPath(modules));
        var end = 0;

        while (matcher.find()) {
            assertEquals(end, matcher.start(), "no unexpected path commands");
            assertEquals(matcher.group(3), matcher.group(4));
            end = matcher.end();
            var start = Integer.parseInt(matcher.group(1));
            IntStream.range(start, start + Integer.parseInt(matcher.group(3))).forEach(x -> drawn[Integer.parseInt(matcher.group(2))][x] = true);
        }

        assertEquals(QrCodes.toSvgPath(modules).length(), end, "no unexpected path commands");

        for (var y = 0; y < width; y++) {
            for (var x = 0; x < width; x++) {
                var row = y - QrCodes.QUIET_ZONE;
                var column = x - QrCodes.QUIET_ZONE;
                var inside = row >= 0 && row < modules.length && column >= 0 && column < modules.length;
                assertEquals(inside && modules[row][column], drawn[y][x], "module " + x + "," + y);
            }
        }
    }

    @Test
    void svgIsWellFormedAndEscapesAlt() throws Exception {
        var alt = "<b> & \"quotes\"";
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        var svg = factory.newDocumentBuilder().parse(new InputSource(new StringReader(QrCodes.toSvg("x", ErrorCorrection.L, alt)))).getDocumentElement();

        assertEquals("http://www.w3.org/2000/svg", svg.getNamespaceURI());
        assertEquals(alt, svg.getAttribute("aria-label"));
        assertEquals("img", svg.getAttribute("role"));
        assertEquals("0 0 29 29", svg.getAttribute("viewBox"));
        assertEquals("116", svg.getAttribute("width"));
        assertEquals("116", svg.getAttribute("height"));
    }

    @Test
    void svgHasAsciiDigitsInEveryLocale() {
        var defaultLocale = Locale.getDefault();

        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"));
            assertTrue(QrCodes.toSvg("x", ErrorCorrection.L, null).contains("viewBox=\"0 0 29 29\" width=\"116\" height=\"116\""));
        }
        finally {
            Locale.setDefault(defaultLocale);
        }
    }

    @Test
    void svgWithoutAltIsHiddenFromScreenReaders() {
        var svg = QrCodes.toSvg("x", ErrorCorrection.L, null);
        assertTrue(svg.contains("aria-hidden=\"true\""));
        assertFalse(svg.contains("role="));
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static void assertTooLong(String value, ErrorCorrection errorCorrection, int maxLength) {
        var message = assertThrows(IllegalArgumentException.class, () -> QrCodes.encode(value, errorCorrection)).getMessage();
        assertTrue(message.contains(value.getBytes(UTF_8).length + " bytes"), message);
        assertTrue(message.contains(maxLength + " bytes"), message);
        assertFalse(message.contains("sss"), message);
    }

    private static void assertMatchesReferenceEncoder(
        String value, ErrorCorrection errorCorrection, boolean[][] modules, Map<EncodeHintType, Object> extraHints
    )
        throws WriterException
    {
        var expected = encodeByReferenceEncoder(value, errorCorrection, modules.length, getMask(modules), extraHints);
        assertEquals(String.join("\n", expected), toBitMatrix(modules).toString("#", ".").strip());
    }

    /** Returns the rows, with a # for each dark module and a dot for each light module. */
    private static List<String> encodeByReferenceEncoder(
        String value, ErrorCorrection errorCorrection, int width, int mask, Map<EncodeHintType, Object> extraHints
    )
        throws WriterException
    {
        var hints = new EnumMap<EncodeHintType, Object>(EncodeHintType.class);
        hints.put(QR_VERSION, (width - 17) / 4);
        hints.put(QR_MASK_PATTERN, mask);
        hints.putAll(extraHints);
        var matrix = Encoder.encode(value, ErrorCorrectionLevel.valueOf(errorCorrection.name()), hints).getMatrix();
        return IntStream.range(0, width)
            .mapToObj(y -> IntStream.range(0, width).mapToObj(x -> matrix.get(x, y) == 1 ? "#" : ".").collect(joining()))
            .toList();
    }

    private static int getPenalty(List<String> rows) {
        var width = rows.size();
        var columns = IntStream.range(0, width).mapToObj(x -> rows.stream().map(row -> row.substring(x, x + 1)).collect(joining())).toList();
        var lines = Stream.concat(rows.stream(), columns.stream()).toList();
        var runs = lines.stream().flatMap(line -> RUN.matcher(line).results()).mapToInt(run -> run.group().length() - 2).sum();
        var finders = lines.stream().mapToLong(line -> FINDER.matcher(line).results().count()).sum();
        var squares = IntStream.range(0, (width - 1) * (width - 1)).filter(i -> isSquare(rows, i % (width - 1), i / (width - 1))).count();
        var dark = String.join("", rows).replace(".", "").length();
        var balance = (int) (Math.abs(100.0 * dark / (width * width) - 50) / 5);
        return (int) (runs + 40 * finders + 3 * squares + 10 * balance);
    }

    private static boolean isSquare(List<String> rows, int x, int y) {
        var top = rows.get(y).substring(x, x + 2);
        return top.equals(rows.get(y + 1).substring(x, x + 2)) && top.charAt(0) == top.charAt(1);
    }

    private static String decode(boolean[][] modules) throws Exception {
        return new Decoder().decode(toBitMatrix(modules)).getText();
    }

    private static BitMatrix toBitMatrix(boolean[][] modules) {
        return BitMatrix.parse(modules);
    }

    /** The mask is in the 3 format info modules at row 8, column 2 to 4, which are themselves masked by 101. */
    private static int getMask(boolean[][] modules) {
        return ((modules[8][2] ? 4 : 0) | (modules[8][3] ? 2 : 0) | (modules[8][4] ? 1 : 0)) ^ 0b101;
    }

    private static int getMaxLength(int version, ErrorCorrection errorCorrection) {
        var referenceVersion = Version.getVersionForNumber(version);
        var correctionCodewords = referenceVersion.getECBlocksForLevel(ErrorCorrectionLevel.valueOf(errorCorrection.name())).getTotalECCodewords();
        var lengthBits = version < FIRST_VERSION_WITH_LONG_LENGTH ? Byte.SIZE : Short.SIZE;
        return ((referenceVersion.getTotalCodewords() - correctionCodewords) * Byte.SIZE - BYTE_MODE_HEADER_BITS - lengthBits) / Byte.SIZE;
    }

    /** Always has a lowercase letter, so that the reference encoder uses byte mode as well. */
    private static String randomAscii(int length) {
        return "a" + new Random(length).ints(length - 1L, ' ', '~' + 1).mapToObj(Character::toString).collect(joining());
    }

}
