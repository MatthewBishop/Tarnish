package com.osroyale;

import com.osroyale.skeletal.ABW;

public final class FrameBase {

    public final int id;
    public final int length;
    final int[] types;
    final int[][] frameMaps;

    public final ABW abw;

    public FrameBase(final int id, final Buffer in) {
        this.id = id;

        final int length = this.length = in.readUnsignedByte();
        final int[] types = this.types = new int[length];
        final int[][] frameMaps = this.frameMaps = new int[length][];

        for (int i = 0; i < length; ++i) {
            types[i] = in.readUnsignedByte();
        }

        for (int i = 0; i < length; ++i) {
            frameMaps[i] = new int[in.readUnsignedByte()];
        }

        for (int i = 0; i < length; ++i) {
            final int[] frameMap = frameMaps[i];
            for (int j = 0; j < frameMap.length; ++j) {
                frameMap[j] = in.readUnsignedByte();
            }
        }

        this.abw = loadABW(in);
    }

    public int getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public int[] getTypes() {
        return types;
    }

    public int[][] getFrameMaps() {
        return frameMaps;
    }

    public ABW getAbw() {
        return abw;
    }

    private static ABW loadABW(final Buffer in) {
        if (in.position < in.array.length) {
            final int abwLength = in.readUnsignedShort();
            return abwLength > 0
                    ? new ABW(in, abwLength)
                    : null;
        }

        return null;
    }

    public static final FrameBase[] frameBases = new FrameBase[4000];

}