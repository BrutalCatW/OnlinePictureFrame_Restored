package com.creativemd.opf;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;

/**
 * File-based cache for downloaded images with HTTP caching support Stores images in OPF-Cache directory with metadata
 * (ETag, Last-Modified, Expires)
 */
public class TextureCache {

    private final File cacheDirectory = new File("..", "OPF-Cache");
    private final File indexFile;
    private Map<String, CacheEntry> entries;

    public TextureCache() {
        this.indexFile = new File(this.cacheDirectory, "index");
        this.entries = new HashMap<String, CacheEntry>();

        if (!this.cacheDirectory.exists()) {
            this.cacheDirectory.mkdirs();
        }

        loadIndex();
    }

    /**
     * Get cache file for a URL
     * 
     * @param url Image URL
     * @return File in cache directory (base64-encoded URL as filename)
     */
    private static File getCacheFile(String url) {
        return new File(DownloadThread.textureCache.cacheDirectory, Base64.encodeBase64String(url.getBytes()));
    }

    /**
     * Save image data to cache with metadata
     * 
     * @param url          Image URL
     * @param etag         HTTP ETag header
     * @param lastModified Last-Modified timestamp
     * @param expireTime   Expiration timestamp
     * @param data         Image binary data
     */
    public void saveToCache(String url, String etag, long lastModified, long expireTime, byte[] data) {
        CacheEntry entry = new CacheEntry(url, etag, lastModified, expireTime);
        boolean saved = false;
        FileOutputStream out = null;

        try {
            out = new FileOutputStream(entry.getCacheFile());
            out.write(data);
            saved = true;
        } catch (IOException e) {
            // Failed to save - ignore
        } finally {
            IOUtils.closeQuietly(out);
        }

        if (saved) {
            this.entries.put(url, entry);
            saveIndex();
        }
    }

    /**
     * Get cache entry for a URL
     * 
     * @param url Image URL
     * @return CacheEntry or null if not cached
     */
    public CacheEntry getEntry(String url) {
        return this.entries.get(url);
    }

    /**
     * Get loaded texture for a URL
     * 
     * @param url Image URL
     * @return PictureTexture or null if not loaded
     */
    public PictureTexture get(String url) {
        return DownloadThread.loadedImages.get(url);
    }

    /**
     * Load cache index from disk (GZIP-compressed)
     */
    private void loadIndex() {
        if (this.indexFile.exists()) {
            Map<String, CacheEntry> previousEntries = this.entries;
            this.entries = new HashMap<String, CacheEntry>();
            DataInputStream in = null;

            try {
                in = new DataInputStream(new GZIPInputStream(Files.newInputStream(this.indexFile.toPath())));
                int entryCount = in.readInt();

                for (int i = 0; i < entryCount; i++) {
                    String url = in.readUTF();
                    String etag = in.readUTF();
                    long lastModified = in.readLong();
                    long expireTime = in.readLong();

                    CacheEntry entry = new CacheEntry(url, !etag.isEmpty() ? etag : null, lastModified, expireTime);
                    this.entries.put(entry.getUrl(), entry);
                }
            } catch (IOException e) {
                // Failed to load index - use previous entries
                this.entries = previousEntries;
            } finally {
                IOUtils.closeQuietly(in);
            }
        }
    }

    /**
     * Save cache index to disk (GZIP-compressed)
     */
    private void saveIndex() {
        DataOutputStream out = null;

        try {
            out = new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(this.indexFile.toPath())));
            out.writeInt(this.entries.size());

            Iterator<Entry<String, CacheEntry>> iterator = this.entries.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry<String, CacheEntry> mapEntry = iterator.next();
                CacheEntry entry = mapEntry.getValue();

                out.writeUTF(entry.getUrl());
                out.writeUTF(entry.getETag() == null ? "" : entry.getETag());
                out.writeLong(entry.getLastModified());
                out.writeLong(entry.getExpireTime());
            }
        } catch (IOException e) {
            // Failed to save index - ignore
        } finally {
            IOUtils.closeQuietly(out);
        }
    }

    /**
     * Remove URL from cache (delete entry and file)
     * 
     * @param url Image URL
     */
    public void removeFromCache(String url) {
        this.entries.remove(url);

        // Remove from loaded textures in memory
        synchronized (DownloadThread.LOCK) {
            DownloadThread.loadedImages.remove(url);
        }

        File file = getCacheFile(url);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * Cache entry with HTTP metadata for a single cached image
     */
    public static class CacheEntry {

        private final String url;
        private String etag;
        private long lastModified;
        private long expireTime;

        public CacheEntry(String url, String etag, long lastModified, long expireTime) {
            this.url = url;
            this.etag = etag;
            this.lastModified = lastModified;
            this.expireTime = expireTime;
        }

        /**
         * Get cache file for this entry
         */
        public File getCacheFile() {
            return TextureCache.getCacheFile(this.url);
        }

        /**
         * Get URL
         */
        public String getUrl() {
            return this.url;
        }

        /**
         * Get HTTP ETag
         */
        public String getETag() {
            return this.etag;
        }

        /**
         * Get Last-Modified timestamp
         */
        public long getLastModified() {
            return this.lastModified;
        }

        /**
         * Get expiration timestamp
         */
        public long getExpireTime() {
            return this.expireTime;
        }

        /**
         * Set HTTP ETag
         */
        public void setETag(String etag) {
            this.etag = etag;
        }

        /**
         * Set Last-Modified timestamp
         */
        public void setLastModified(long lastModified) {
            this.lastModified = lastModified;
        }

        /**
         * Set expiration timestamp
         */
        public void setExpireTime(long expireTime) {
            this.expireTime = expireTime;
        }
    }
}
