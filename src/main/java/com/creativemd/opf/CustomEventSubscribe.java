package com.creativemd.opf;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.creativemd.opf.CustomEventSubscribe.downloader;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD })
public @interface CustomEventSubscribe {

    CustomEventSubscribe.downloader downloader() default downloader.Normal;

    public static enum downloader {

        Highest("Highest", 0),
        High("High", 1),
        Normal("Normal", 2),
        Low("Low", 3),
        Lowest("Lowest", 4);

        private static final CustomEventSubscribe.downloader[] owner = new CustomEventSubscribe.downloader[] { Highest,
                High, Normal, Low, Lowest };

        private downloader(String var11, int var21) {}

        public static CustomEventSubscribe.downloader downloader(int i) {
            switch (i) {
                case 0:
                    return Highest;
                case 1:
                    return High;
                case 2:
                    return Normal;
                case 3:
                    return Low;
                case 4:
                    return Lowest;
                default:
                    return null;
            }
        }
    }
}
