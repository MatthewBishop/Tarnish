package dev.advo;

import com.displee.cache.CacheLibrary;
import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.displee.cache.index.archive.file.File;
import com.osroyale.*;
import com.osroyale.skeletal.SkeletalFrame;

public class CacheShim {
    private static Index skeletalIndex;
    private static Index frameIndex;
    private static final NormalFrame[][] allFrames = new NormalFrame[100000][];
    private static final SkeletalFrame[][] allFrames2 = new SkeletalFrame[4000][];

    private static final String CACHE_PATH = "C:\\Users\\Advo\\Downloads\\cache-oldschool-live-en-b235-2026-01-14-11-45-09-openrs2#2413\\cache\\";

    public static void load() {
        CacheLibrary library = new CacheLibrary(CACHE_PATH, false, null);

        //load the data from the osrs cache
        Archive archive = library.index(2).archive(12);
        int highestId = archive.nextFileId();
        Animation[] animations = new Animation[highestId];

        File[] files = archive.files();

        for(File file : files) {
            if(file.getData() != null) {
                Animation animation = new Animation(file.getId());
                animations[file.getId()] = animation;

                animation.decode(new Buffer(file.getData()));
            }
        }

        //set the value for the decoded data.
        Animation.animations = animations;

        //load the bases
        var baseIndex = library.index(1);
        baseIndex.cache();//needed to preload them all
        for (var bases : baseIndex.archives()) {
            int groupId = bases.getId();

            if (!bases.containsData()) {
                throw new IllegalStateException("Err: FrameBase " + groupId + " no data.");
            }

            var file = bases.file(0);
            if (file == null) {
                throw new IllegalStateException("Err: FrameBase " + groupId + " missing file (0)");
            }

            byte[] data = file.getData();
            if (data == null) {
                throw new IllegalStateException("Err: FrameBase " + groupId + " missing data");
            }
            FrameBase.frameBases[groupId] = new FrameBase(groupId, new Buffer(data));
        }
        frameIndex = library.index(0);
        frameIndex.cache();
        skeletalIndex = library.index(22);
        skeletalIndex.cache();
    }

    public static NormalFrame getFrame(final int frameId) {
        final int groupId = frameId >>> 16;

        if (allFrames[groupId] == null) {
            NormalFrame[] loaded = getFrames(groupId);
            if(loaded == null)
                return null;
            allFrames[groupId] = loaded;
        }
        final NormalFrame[] frames = allFrames[groupId];
        final int fileId = frameId & 0xFFFF;
        return (NormalFrame) frames[fileId];
    }

    public static SkeletalFrame getSkeletalFrame(final int frameId) {
        final int groupId = frameId >>> 16;

        if (allFrames2[groupId] == null) {
            SkeletalFrame[] loaded = getSkeleFrames(groupId);
            if(loaded == null)
                return null;
            allFrames2[groupId] = loaded;
        }
        final SkeletalFrame[] frames = allFrames2[groupId];
        final int fileId = frameId & 0xFFFF;
        return (SkeletalFrame) frames[fileId];
    }

    private static NormalFrame[] getFrames(int archiveId) {
        Archive archive = frameIndex.archive(archiveId);
        if (!archive.containsData()) {
            return null;
        }

        final NormalFrame[] frames = new NormalFrame[archive.nextFileId()];

        for (File file : archive.files()) {
            int fileId = file.getId();
            byte[] data = file.getData();

            if (data == null) {
                throw new NullPointerException("File data is null");
            }

            final NormalFrame frame = new NormalFrame(archiveId, data);
            frames[fileId] = frame;
        }
        return frames;
    }

    private static SkeletalFrame[] getSkeleFrames(int archiveId) {
        Archive archive = skeletalIndex.archive(archiveId);
        if (!archive.containsData()) {
            return null;
        }

        final SkeletalFrame[] frames = new SkeletalFrame[archive.nextFileId()];

        for (File file : archive.files()) {
            int fileId = file.getId();
            byte[] data = file.getData();

            if (data == null) {
                throw new NullPointerException("File data is null");
            }

            final SkeletalFrame frame = new SkeletalFrame(data);
            frames[fileId] = frame;
        }
        return frames;
    }

}
