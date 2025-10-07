package vn.iuh.fit.file.utils;

import java.util.concurrent.CompletableFuture;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

public class FutureUtils {
    private FutureUtils() {
    }

    public static <T> CompletableFuture<T> toCompletableFuture(ListenableFuture<T> listenableFuture) {
        CompletableFuture<T> completable = new CompletableFuture<>();
        listenableFuture.addListener(() -> {
            try {
                completable.complete(listenableFuture.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                completable.completeExceptionally(e);
            } catch (Exception e) {
                completable.completeExceptionally(e);
            }
        }, MoreExecutors.directExecutor());
        return completable;
    }
}
