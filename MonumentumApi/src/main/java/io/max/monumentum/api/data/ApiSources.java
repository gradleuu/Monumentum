package io.max.monumentum.api.data;

import java.net.URI;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public interface ApiSources {
  /**
   * Adds a source that is tried <b>before</b> Monumentum's own server.
   *
   * @param file Which file this source provides
   * @param uri The full address of the file. It must register with {@code https://}.
   * @throws IllegalArgumentException if the address is not an {@code https://} address
   * @implNote
   *     <p>If your source gives valid data, MonumentumApi uses only that, for every installed mod.
   *     The lists are not merged, so a shard missing from your file is unknown.
   */
  void prepend(ApF file, URI uri);

  /**
   * Adds a source that is tried <b>after</b> Monumentum's own server.
   *
   * @param file Which file this source provides
   * @param uri The full address of the file. It must register with {@code https://}.
   * @throws IllegalArgumentException if the address is not an {@code https://} address
   * @implNote Use this for backup copies. It is only read if every source before it fails.
   */
  void append(ApF file, URI uri);
}
