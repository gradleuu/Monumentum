package io.max.monumentum.api.data;

import java.util.concurrent.CompletableFuture;

public interface Feed {
	CompletableFuture<String> fetch();
}