package net.developerden.randomtp;

/** Where to pick locations: min inclusive, max exclusive. */
record SearchArea(int minX, int maxX, int minZ, int maxZ) {
    /** Blocks to stay inside a world border, so nobody lands against its edge. */
    static final int MARGIN = 16;

    /**
     * The configured area cut down to the world's border. If they do not overlap,
     * the border wins: a configured area outside it is unreachable anyway.
     */
    SearchArea within(double centerX, double centerZ, double radiusX, double radiusZ) {
        final var border = new SearchArea(
                (int) Math.ceil(centerX - radiusX) + MARGIN, (int) Math.floor(centerX + radiusX) - MARGIN,
                (int) Math.ceil(centerZ - radiusZ) + MARGIN, (int) Math.floor(centerZ + radiusZ) - MARGIN);
        final var overlap = new SearchArea(
                Math.max(minX, border.minX), Math.min(maxX, border.maxX),
                Math.max(minZ, border.minZ), Math.min(maxZ, border.maxZ));
        return overlap.minX < overlap.maxX && overlap.minZ < overlap.maxZ ? overlap : border;
    }
}
