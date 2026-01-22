package com.creativemd.opf;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.io.IOUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Background thread for downloading images from URLs Supports HTTP caching, proxy, and multiple image formats (static,
 * GIF, video)
 */
@SideOnly(Side.CLIENT)
public class DownloadThread extends Thread {

    // Static cache and tracking
    public static final TextureCache textureCache = new TextureCache();
    public static final DateFormat HTTP_DATE_FORMAT = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z");
    public static final Object LOCK = new Object();
    public static final int MAXIMUM_ACTIVE_DOWNLOADS = 5;
    public static int activeDownloads = 0;
    public static HashMap<String, PictureTexture> loadedImages = new HashMap<String, PictureTexture>();
    public static Set<String> loadingImages = new HashSet<String>();

    // Aliases for backward compatibility
    public static final Object downloadQueue = LOCK;
    public static final Set<String> pendingUrls = loadingImages;

    // Instance fields
    private final String urlString;
    private ProcessedImageData processedData;
    private boolean finished;
    private String errorMessage;
    private boolean isInvalid;

    /**
     * Check if URL is a built-in resource (fallback images)
     */
    private static boolean isBuiltinResource(String url) {
        return url.equals("404.png") || url.equals("vlc32.png")
                || url.equals("vlc64.png")
                || url.equals("not_supported_filetype.png");
    }

    /**
     * Load built-in resource from mod jar
     */
    private static BufferedImage loadBuiltinResource(String resourceName) throws IOException {
        System.out.println("[OPFrame] Loading builtin resource: " + resourceName);
        InputStream stream = DownloadThread.class.getResourceAsStream("/assets/opframe/textures/" + resourceName);
        if (stream == null) {
            System.err.println("[OPFrame] Builtin resource not found: " + resourceName);
            // Create simple error image
            BufferedImage img = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            return img;
        }
        BufferedImage image = ImageIO.read(stream);
        stream.close();
        return image;
    }

    /**
     * Create and start a new download thread
     *
     * @param url URL to download
     */
    public DownloadThread(String url) {
        this.urlString = url;
        synchronized (LOCK) {
            loadingImages.add(url);
            activeDownloads++;
        }

        this.setName("OPFrame Download \"" + url + "\"");
        this.setDaemon(true);
        this.start();
        System.out.println("[OPFrame] Thread.start() called, isAlive=" + this.isAlive() + ", state=" + this.getState());

        System.out.println("[OPFrame] DownloadThread created for: " + url);
    }

    /**
     * Download image data from URL with caching and HTTP proxy support Uses Apache HttpClient for proper proxy
     * authentication
     *
     * @param url URL to download
     * @return byte array of image data
     * @throws IOException          if download fails
     * @throws NotModifiedException if cached version is still valid
     */
    public static byte[] downloadImage(String url) throws IOException, NotModifiedException {
        System.out.println("[OPFrame] downloadImage() called for: " + url);
        TextureCache.CacheEntry entry = textureCache.getEntry(url);
        System.out.println("[OPFrame] Cache entry: " + (entry != null ? "found" : "not found"));
        long requestTime = System.currentTimeMillis();

        // Build HttpClient with proxy support
        RequestConfig.Builder requestConfigBuilder = RequestConfig.custom().setConnectTimeout(15000)
                .setSocketTimeout(30000);

        CloseableHttpClient httpClient;

        if (OPFrame.CONFIG != null && OPFrame.CONFIG.useProxy) {
            System.out.println(
                    "[OPFrame] Configuring Apache HttpClient with proxy: " + OPFrame.CONFIG.proxyHost
                            + ":"
                            + OPFrame.CONFIG.proxyPort);

            HttpHost proxy = new HttpHost(OPFrame.CONFIG.proxyHost, OPFrame.CONFIG.proxyPort);
            requestConfigBuilder.setProxy(proxy);

            // Setup credentials if username is provided
            if (OPFrame.CONFIG.proxyUsername != null && !OPFrame.CONFIG.proxyUsername.isEmpty()) {
                System.out.println("[OPFrame] Setting proxy credentials for user: " + OPFrame.CONFIG.proxyUsername);
                CredentialsProvider credsProvider = new BasicCredentialsProvider();
                credsProvider.setCredentials(
                        new AuthScope(proxy),
                        new UsernamePasswordCredentials(OPFrame.CONFIG.proxyUsername, OPFrame.CONFIG.proxyPassword));

                httpClient = HttpClients.custom().setDefaultCredentialsProvider(credsProvider)
                        .setDefaultRequestConfig(requestConfigBuilder.build()).build();
            } else {
                httpClient = HttpClients.custom().setDefaultRequestConfig(requestConfigBuilder.build()).build();
            }
        } else {
            System.out.println("[OPFrame] Direct connection (no proxy)");
            httpClient = HttpClients.custom().setDefaultRequestConfig(requestConfigBuilder.build()).build();
        }

        HttpGet httpGet = new HttpGet(url);
        httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:25.0) Gecko/20100101 Firefox/25.0");

        // Add cache headers if we have cached data
        if (entry != null) {
            if (entry.getETag() != null) {
                httpGet.setHeader("If-None-Match", entry.getETag());
            } else if (entry.getLastModified() != -1L) {
                httpGet.setHeader("If-Modified-Since", HTTP_DATE_FORMAT.format(new Date(entry.getLastModified())));
            }
        }

        CloseableHttpResponse response = null;
        try {
            System.out.println("[OPFrame] Executing HTTP request to: " + url);
            response = httpClient.execute(httpGet);

            int responseCode = response.getStatusLine().getStatusCode();
            System.out.println("[OPFrame] HTTP Response Code: " + responseCode);

            // Parse cache control headers
            String etag = response.getFirstHeader("ETag") != null ? response.getFirstHeader("ETag").getValue() : null;
            long expireTimestamp = -1L;

            String maxAge = response.getFirstHeader("max-age") != null ? response.getFirstHeader("max-age").getValue()
                    : null;
            if (maxAge != null && !maxAge.isEmpty()) {
                try {
                    expireTimestamp = requestTime + Long.parseLong(maxAge) * 1000L;
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }

            String expires = response.getFirstHeader("Expires") != null ? response.getFirstHeader("Expires").getValue()
                    : null;
            if (expires != null && !expires.isEmpty()) {
                try {
                    expireTimestamp = HTTP_DATE_FORMAT.parse(expires).getTime();
                } catch (ParseException e) {
                    // Ignore
                }
            }

            String lastModified = response.getFirstHeader("Last-Modified") != null
                    ? response.getFirstHeader("Last-Modified").getValue()
                    : null;
            long lastModifiedTimestamp;
            if (lastModified != null && !lastModified.isEmpty()) {
                try {
                    lastModifiedTimestamp = HTTP_DATE_FORMAT.parse(lastModified).getTime();
                } catch (ParseException e) {
                    lastModifiedTimestamp = requestTime;
                }
            } else {
                lastModifiedTimestamp = requestTime;
            }

            // Handle 304 Not Modified - MUST handle BEFORE trying to read entity
            if (responseCode == 304) {
                if (entry != null) {
                    File cacheFile = entry.getCacheFile();
                    if (cacheFile.exists()) {
                        if (etag != null && !etag.isEmpty()) {
                            entry.setETag(etag);
                        }
                        entry.setLastModified(lastModifiedTimestamp);

                        FileInputStream fileStream = new FileInputStream(cacheFile);
                        try {
                            return IOUtils.toByteArray(fileStream);
                        } finally {
                            fileStream.close();
                        }
                    } else {
                        throw new IOException("Server returned 304 but cache file not found: " + url);
                    }
                } else {
                    throw new IOException("Server returned 304 but no cache entry found for: " + url);
                }
            }

            // Check for error codes
            if (responseCode >= 400) {
                throw new IOException("Server returned HTTP response code: " + responseCode + " for URL: " + url);
            }

            // Download new data (only for 200 OK)
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                throw new IOException("Response entity is null for: " + url);
            }
            byte[] data = EntityUtils.toByteArray(entity);
            System.out.println("[OPFrame] Downloaded " + data.length + " bytes");

            textureCache.saveToCache(url, etag, lastModifiedTimestamp, expireTimestamp, data);
            return data;

        } finally {
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
            try {
                httpClient.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }

    /**
     * Detect image format from byte array
     * 
     * @param input image data
     * @return format name ("gif", "png", "jpg", etc.) or empty string
     */
    private static String detectImageFormat(byte[] input) throws IOException {
        ByteArrayInputStream in = null;
        try {
            in = new ByteArrayInputStream(input);
            return detectImageFormat(in);
        } finally {
            IOUtils.closeQuietly(in);
        }
    }

    /**
     * Detect image format from input stream
     * 
     * @param input image stream
     * @return format name or empty string
     */
    private static String detectImageFormat(InputStream input) throws IOException {
        ImageInputStream stream = ImageIO.createImageInputStream(input);
        Iterator<ImageReader> iter = ImageIO.getImageReaders(stream);

        if (!iter.hasNext()) {
            return "";
        }

        ImageReader reader = iter.next();
        if (reader.getFormatName().equalsIgnoreCase("gif")) {
            return "gif";
        }

        ImageReadParam param = reader.getDefaultReadParam();
        reader.setInput(stream, true, true);

        try {
            reader.read(0, param);
        } catch (IOException e) {
            // Ignore
        } finally {
            reader.dispose();
            IOUtils.closeQuietly(stream);
        }

        input.reset();
        return reader.getFormatName();
    }

    /**
     * Load PictureTexture from completed download thread
     * 
     * @param thread completed download thread
     * @return PictureTexture or null if failed
     */
    public static PictureTexture loadImage(DownloadThread thread) {
        PictureTexture texture = null;

        if (thread.urlString == null) {
            if (Utils.isDebugMode()) {
                System.out.println("[OPFrame] loadImage: urlString is null");
            }
            return null;
        }

        if (Utils.isDebugMode()) {
            System.out.println("[OPFrame] loadImage called for: " + thread.urlString);
            System.out.println(
                    "[OPFrame] hasFailed=" + thread.hasFailed()
                            + ", errorMessage="
                            + thread.errorMessage
                            + ", processedData="
                            + (thread.processedData != null ? "present" : "null"));
        }

        if (!thread.hasFailed()) {
            // Check for video files FIRST (before processedData check)
            if (Utils.isVideoFile(thread.urlString)) {
                if (Utils.isDebugMode()) {
                    System.out.println("[OPFrame] Detected video file, checking VLC...");
                }

                // Video file - check VLC availability
                if (VLCDiscovery.isVLCAvailable()) {
                    if (Utils.isDebugMode()) {
                        System.out.println("[OPFrame] VLC available, creating VideoTexture...");
                    }
                    texture = new VideoTexture(thread.urlString);
                    if (Utils.isDebugMode()) {
                        System.out.println("[OPFrame] Created VideoTexture for: " + thread.urlString);
                    }
                } else {
                    if (Utils.isDebugMode()) {
                        System.out.println("[OPFrame] Couldn't load video file - VLC not available");
                    }
                }
            } else if (thread.processedData != null) {
                // Image files - processedData is required
                if (thread.processedData.isAnimated()) {
                    // Animated GIF
                    texture = new AnimatedPictureTexture(thread.processedData);
                } else {
                    // Static image
                    texture = new OrdinaryTexture(thread.processedData);
                }
            }
        }

        if (texture != null) {
            synchronized (LOCK) {
                loadedImages.put(thread.urlString, texture);
            }
        }

        return texture;
    }

    /**
     * Check if download has finished
     */
    public boolean hasFinished() {
        return this.finished;
    }

    /**
     * Get processed image data
     */
    public ProcessedImageData getProcessedData() {
        return this.processedData;
    }

    /**
     * Check if download failed with error
     */
    public boolean hasFailed() {
        return hasFinished() && processedData == null && errorMessage != null;
    }

    /**
     * Main download thread execution
     */
    @Override
    public void run() {
        System.out.println("[OPFrame] DownloadThread.run() STARTED for: " + this.urlString);
        System.out.println("[OPFrame] Proxy enabled: " + (OPFrame.CONFIG != null && OPFrame.CONFIG.useProxy));

        IOException exception = null;

        try {
            this.isInvalid = true;

            // Handle built-in resources differently
            if (isBuiltinResource(this.urlString)) {
                System.out.println("[OPFrame] Loading builtin resource: " + this.urlString);
                BufferedImage image = loadBuiltinResource(this.urlString);
                if (image != null) {
                    this.isInvalid = false;
                    this.processedData = new ProcessedImageData(image);
                    System.out.println("[OPFrame] Builtin resource loaded successfully");
                }
            } else {
                // Download from HTTP
                System.out.println("[OPFrame] Downloading from URL: " + this.urlString);
                byte[] data = downloadImage(this.urlString);
                String format = detectImageFormat(data);
                System.out.println("[OPFrame] Downloaded " + data.length + " bytes, format: " + format);

                ByteArrayInputStream in = null;
                try {
                    in = new ByteArrayInputStream(data);

                    if (format.equalsIgnoreCase("gif")) {
                        // GIF animation
                        this.isInvalid = false;
                        GifDecoder gif = new GifDecoder();
                        int status = gif.read(in);

                        if (status == GifDecoder.STATUS_OK) {
                            this.processedData = new ProcessedImageData(gif);
                            System.out.println("[OPFrame] GIF loaded, frames: " + gif.getFrameCount());
                        }
                    } else {
                        // Static image
                        this.isInvalid = false;

                        try {
                            BufferedImage image = ImageIO.read(in);
                            if (image != null) {
                                this.processedData = new ProcessedImageData(image);
                                System.out.println(
                                        "[OPFrame] Static image loaded: " + image.getWidth() + "x" + image.getHeight());
                            }
                        } catch (IOException e) {
                            // Ignore - will be handled below
                        }
                    }
                } finally {
                    IOUtils.closeQuietly(in);
                }
            }

        } catch (NotModifiedException e) {
            this.isInvalid = true;
        } catch (IOException e) {
            exception = e;
            System.err.println("[OPFrame] Download error: " + e.getMessage());
            e.printStackTrace();
        }

        // Set error message if download failed
        // For video files, processedData is not needed (handled separately by VideoTexture)
        boolean isVideoFile = Utils.isVideoFile(this.urlString);
        if (!this.isInvalid && this.processedData == null && !isVideoFile) {
            if (exception == null) {
                this.errorMessage = "download.exception.gif";
            } else if (exception.getMessage().startsWith("Server returned HTTP response code: 403")) {
                this.errorMessage = "download.exception.forbidden";
            } else if (exception.getMessage().startsWith("Server returned HTTP response code: 404")) {
                this.errorMessage = "download.exception.notfound";
            } else {
                this.errorMessage = "download.exception.invalid";
            }

            textureCache.removeFromCache(this.urlString);
        }

        // For video files, mark as successful download even without processedData
        if (isVideoFile && exception == null && !this.isInvalid) {
            if (Utils.isDebugMode()) {
                System.out.println("[OPFrame] Video file downloaded successfully, will be handled by VideoTexture");
            }
        }

        // Cleanup
        this.finished = true;
        synchronized (LOCK) {
            loadingImages.remove(this.urlString);
            activeDownloads--;
        }
    }

    /**
     * Get download URL
     */
    public String getUrl() {
        return this.urlString;
    }

    /**
     * Get error message if failed
     */
    public String getError() {
        return this.errorMessage;
    }

    /**
     * Check if download was invalid (304 Not Modified or other non-error)
     */
    public boolean isInvalid() {
        return this.isInvalid;
    }

    // Alias methods for backward compatibility
    public boolean isFinished() {
        return hasFinished();
    }

    public boolean isFailed() {
        return hasFailed();
    }

    public static PictureTexture createTexture(DownloadThread thread) {
        return loadImage(thread);
    }

    /**
     * Exception thrown when cached image is still valid (HTTP 304)
     */
    public static class NotModifiedException extends Exception {
    }
}
