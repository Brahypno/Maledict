package org.brahypno.maledict.client.tooltip;

import java.util.ArrayList;
import java.util.List;

/** Pixel geometry, independent of the renderer so small and asymmetric frames can be checked. */
public record TooltipFrameLayout(int x, int y, int width, int height) {
    // TooltipRenderUtil adds three pixels of padding and a one-pixel outer silhouette.
    private static final int VANILLA_EXTENT = 4;

    public static TooltipFrameLayout around(int x, int y, int contentWidth, int contentHeight,
                                            Insets outset) {
        return new TooltipFrameLayout(x - VANILLA_EXTENT - outset.left(),
                y - VANILLA_EXTENT - outset.top(),
                contentWidth + 2 * VANILLA_EXTENT + outset.left() + outset.right(),
                contentHeight + 2 * VANILLA_EXTENT + outset.top() + outset.bottom());
    }

    /** Keep the artwork's inner rails against the panel when short frames compress the caps. */
    public static Insets fitOutset(int contentHeight, Insets border, Insets outset) {
        int panelHeight = contentHeight + 2 * VANILLA_EXTENT;
        int capHeight = border.top() + border.bottom();
        int outerHeight = outset.top() + outset.bottom();
        if (panelHeight + outerHeight >= capHeight) return outset;
        double scale = (double) panelHeight / (capHeight - outerHeight);
        return new Insets(outset.left(), (int) Math.round(outset.top() * scale),
                outset.right(), (int) Math.round(outset.bottom() * scale));
    }

    public TooltipFrameLayout topDecoration(Insets outset, int decorationWidth, int decorationHeight,
                                             int overlap) {
        int backgroundWidth = width - outset.left() - outset.right();
        return new TooltipFrameLayout(x + outset.left() + (backgroundWidth - decorationWidth) / 2,
                y + outset.top() + overlap - decorationHeight, decorationWidth, decorationHeight);
    }

    public TooltipFrameLayout bottomDecoration(Insets outset, int decorationWidth, int decorationHeight,
                                                int overlap) {
        int backgroundWidth = width - outset.left() - outset.right();
        return new TooltipFrameLayout(x + outset.left() + (backgroundWidth - decorationWidth) / 2,
                y + height - outset.bottom() - overlap, decorationWidth, decorationHeight);
    }

    /** Matches GuiGraphics, including its single-component height adjustment. */
    public static Size measure(List<Size> components) {
        int width = 0;
        int height = components.size() == 1 ? -2 : 0;
        for (Size component : components) {
            width = Math.max(width, component.width());
            height += component.height();
        }
        return new Size(width, height);
    }

    /** Stretch edges/center, keep corners fixed; shrink borders if the destination is tiny. */
    public List<Slice> slices(int textureWidth, int textureHeight, Insets border, boolean drawCenter) {
        return slices(textureWidth, textureHeight, border, drawCenter, false);
    }

    public List<Slice> slices(int textureWidth, int textureHeight, Insets border,
                              boolean drawCenter, boolean tileEdges) {
        return slices(textureWidth, textureHeight, border, drawCenter, tileEdges, tileEdges);
    }

    public List<Slice> slices(int textureWidth, int textureHeight, Insets border,
                              boolean drawCenter, boolean tileHorizontal, boolean tileVertical) {
        int left = fitLeadingBorder(width, border.left(), border.right());
        int right = Math.min(border.right(), width - left);
        int top = fitLeadingBorder(height, border.top(), border.bottom());
        int bottom = Math.min(border.bottom(), height - top);
        int[] xs = {x, x + left, x + width - right, x + width};
        int[] ys = {y, y + top, y + height - bottom, y + height};
        int[] us = {0, border.left(), textureWidth - border.right(), textureWidth};
        int[] vs = {0, border.top(), textureHeight - border.bottom(), textureHeight};
        List<Slice> slices = new ArrayList<>(9);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                if (!drawCenter && row == 1 && column == 1) continue;
                int w = xs[column + 1] - xs[column];
                int h = ys[row + 1] - ys[row];
                int sourceWidth = us[column + 1] - us[column];
                int sourceHeight = vs[row + 1] - vs[row];
                if (w > 0 && h > 0 && sourceWidth > 0 && sourceHeight > 0) {
                    boolean horizontalTile = tileHorizontal && column == 1 && row != 1;
                    boolean verticalTile = tileVertical && row == 1 && column != 1;
                    int tileWidth = horizontalTile ? sourceWidth : w;
                    int tileHeight = verticalTile ? sourceHeight : h;
                    for (int offsetY = 0; offsetY < h; offsetY += tileHeight) {
                        for (int offsetX = 0; offsetX < w; offsetX += tileWidth) {
                            int drawnWidth = Math.min(tileWidth, w - offsetX);
                            int drawnHeight = Math.min(tileHeight, h - offsetY);
                            slices.add(new Slice(xs[column] + offsetX, ys[row] + offsetY,
                                    drawnWidth, drawnHeight, us[column], vs[row],
                                    horizontalTile ? drawnWidth : sourceWidth,
                                    verticalTile ? drawnHeight : sourceHeight));
                        }
                    }
                }
            }
        }
        return slices;
    }

    // Asymmetric corners keep their natural size whenever the pair fits. For a tiny frame,
    // share the available space in the same ratio instead of independently capping each half.
    private static int fitLeadingBorder(int available, int leading, int trailing) {
        int total = leading + trailing;
        return total <= available ? leading : (int) ((long) available * leading / total);
    }

    public record Size(int width, int height) {}

    /** All inset values are in GUI pixels, in left / top / right / bottom order. */
    public record Insets(int left, int top, int right, int bottom) {
        public Insets {
            if (left < 0 || top < 0 || right < 0 || bottom < 0) {
                throw new IllegalArgumentException("Tooltip insets must be nonnegative");
            }
        }

        public static Insets all(int value) {
            return new Insets(value, value, value, value);
        }
    }

    public record Slice(int x, int y, int width, int height,
                        int u, int v, int sourceWidth, int sourceHeight) {}
}
