import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;

/** Checks a native 16×16 weapon icon against the Malum inventory sprite references. */
public final class CheckWeaponIcon {
    private static final int SIZE = 16;
    private static final int PIXELS = SIZE * SIZE;

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java tools/pixel-art-check/CheckWeaponIcon.java <icon.png> [icon.png ...]");
            System.exit(2);
        }

        boolean passed = true;
        for (String arg : args) {
            System.out.println(arg);
            try {
                passed &= check(Path.of(arg));
            } catch (IOException e) {
                System.err.println("  ERROR: " + e.getMessage());
                passed = false;
            }
        }
        if (!passed) {
            System.exit(1);
        }
    }

    private static boolean check(Path path) throws IOException {
        BufferedImage image = ImageIO.read(path.toFile());
        if (image == null || image.getWidth() != SIZE || image.getHeight() != SIZE) {
            System.out.println("  ERROR: expected a readable 16x16 image");
            return false;
        }

        int[] pixels = image.getRGB(0, 0, SIZE, SIZE, null, 0, SIZE);
        boolean[] visible = new boolean[PIXELS];
        int[] values = new int[PIXELS];
        int[] sorted = new int[PIXELS];
        Set<Integer> colors = new HashSet<>();
        int count = 0;
        boolean hardAlpha = true;
        for (int i = 0; i < PIXELS; i++) {
            int alpha = pixels[i] >>> 24;
            if (alpha == 0) {
                continue;
            }
            if (alpha != 255) {
                System.out.printf("  ERROR: partial alpha at (%d,%d) A=%d%n", i % SIZE, i / SIZE, alpha);
                hardAlpha = false;
            }
            visible[i] = true;
            colors.add(pixels[i] & 0xffffff);
            values[i] = luminance(pixels[i]);
            sorted[count++] = values[i];
        }
        if (!hardAlpha || count == 0 || count == PIXELS) {
            if (count == 0 || count == PIXELS) {
                System.out.println("  ERROR: expected both visible pixels and a transparent background");
            }
            return false;
        }

        Arrays.sort(sorted, 0, count);
        int low = sorted[(count - 1) / 10];
        int high = sorted[(count - 1) * 9 / 10];
        int range = high - low;
        // The brightest visible outline in the five references is 37.8% into this interval.
        int rimLimit = low + range * 40 / 100;
        int shadowLimit = low + range * 30 / 100;
        int highlightStart = low + (range * 72 + 99) / 100;
        boolean[] bright = new boolean[PIXELS];
        boolean[] dark = new boolean[PIXELS];
        char[] map = new char[PIXELS];
        int rims = 0;
        int leaks = 0;
        int tips = 0;
        int brightCount = 0;
        int darkCount = 0;
        Arrays.fill(map, '.');
        for (int i = 0; i < PIXELS; i++) {
            if (!visible[i]) {
                continue;
            }
            bright[i] = range > 0 && values[i] >= highlightStart;
            dark[i] = range > 0 && values[i] <= shadowLimit;
            brightCount += bright[i] ? 1 : 0;
            darkCount += dark[i] ? 1 : 0;
            int adjacent = sharedEdges(visible, i);
            if (adjacent <= 1) {
                tips++;
                System.out.printf("  TIP (%d,%d) shares %d edge(s); review its role in the silhouette%n",
                        i % SIZE, i / SIZE, adjacent);
            }
            if (adjacent < 4) {
                rims++;
                if (values[i] > rimLimit) {
                    map[i] = '!';
                    leaks++;
                    System.out.printf("  EDGE (%d,%d) #%06X Y=%d > %d%n",
                            i % SIZE, i / SIZE, pixels[i] & 0xffffff, values[i], rimLimit);
                } else {
                    map[i] = adjacent <= 1 ? 't' : 'o';
                }
            } else {
                map[i] = bright[i] ? '+' : dark[i] ? '-' : '#';
            }
        }

        Clusters silhouette = clusters(visible, false);
        Clusters highlights = clusters(bright, true);
        Clusters shadows = clusters(dark, true);
        System.out.printf("  %d pixels, %d colors, Y P10/P90=%d/%d (span %d)%n",
                count, colors.size(), low, high, range);
        System.out.printf("  rim Y<=%d: %d/%d; largest highlight: %d/%d; largest shadow: %d/%d%n",
                rimLimit, rims - leaks, rims, highlights.largest(), brightCount, shadows.largest(), darkCount);
        System.out.printf("  %d single-edge or detached pixels (references: 0-1)%n", tips);
        if (silhouette.count() > 1) {
            System.out.printf("  REVIEW: %d edge-connected silhouette regions; references have one%n", silhouette.count());
        }
        if (colors.size() > 15) {
            System.out.println("  REVIEW: palette is larger than the reference range (10-15 colors)");
        }
        if (range < 129) {
            System.out.println("  REVIEW: contrast span is below the references (129-212)");
        }
        if (highlights.largest() * 3 < brightCount * 2 || shadows.largest() * 20 < darkCount * 19) {
            System.out.println("  REVIEW: highlights or shadows are more fragmented than in the references");
        }
        System.out.println("     0123456789ABCDEF");
        for (int y = 0; y < SIZE; y++) {
            System.out.printf("  %X  %s%n", y, new String(map, y * SIZE, SIZE));
        }
        System.out.println("  . transparent  o dark rim  ! exposed tone  t tip  + highlight  - shadow  # midtone");
        return leaks == 0;
    }

    private static int luminance(int rgb) {
        int red = (rgb >> 16) & 255;
        int green = (rgb >> 8) & 255;
        int blue = rgb & 255;
        return (2126 * red + 7152 * green + 722 * blue + 5000) / 10000;
    }

    private static int sharedEdges(boolean[] visible, int i) {
        int x = i % SIZE;
        int y = i / SIZE;
        return (x > 0 && visible[i - 1] ? 1 : 0)
                + (x < SIZE - 1 && visible[i + 1] ? 1 : 0)
                + (y > 0 && visible[i - SIZE] ? 1 : 0)
                + (y < SIZE - 1 && visible[i + SIZE] ? 1 : 0);
    }

    private static Clusters clusters(boolean[] pixels, boolean diagonal) {
        boolean[] remaining = pixels.clone();
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        int count = 0;
        int largest = 0;
        for (int start = 0; start < PIXELS; start++) {
            if (!remaining[start]) {
                continue;
            }
            count++;
            int size = 0;
            remaining[start] = false;
            queue.add(start);
            while (!queue.isEmpty()) {
                int i = queue.removeFirst();
                size++;
                int x = i % SIZE;
                int y = i / SIZE;
                for (int ny = Math.max(0, y - 1); ny <= Math.min(SIZE - 1, y + 1); ny++) {
                    for (int nx = Math.max(0, x - 1); nx <= Math.min(SIZE - 1, x + 1); nx++) {
                        if (!diagonal && nx != x && ny != y) {
                            continue;
                        }
                        int next = ny * SIZE + nx;
                        if (remaining[next]) {
                            remaining[next] = false;
                            queue.add(next);
                        }
                    }
                }
            }
            largest = Math.max(largest, size);
        }
        return new Clusters(count, largest);
    }

    private record Clusters(int count, int largest) {}
}
