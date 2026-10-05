package br.com.sisa.application.common;

/** Keeps client-supplied paging inside sane bounds. */
public final class PageRequests {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private PageRequests() {
    }

    public static int page(Integer page) {
        return page == null ? 0 : Math.max(page, 0);
    }

    public static int size(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }
}
