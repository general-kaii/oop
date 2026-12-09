package farmtrack.model;

/**
 * ABSTRACTION (interface): anything that can be saved to a text file.
 * The file handler only needs to know this one method.
 */
public interface Storable {
    String toFileLine();
}
