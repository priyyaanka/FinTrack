package fintrack.model;

/** Any object that can convert itself into one line of text for file storage. */
public interface Storable {
    String toFileString();
}
